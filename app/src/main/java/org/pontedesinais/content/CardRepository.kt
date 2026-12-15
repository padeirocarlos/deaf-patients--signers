package org.pontedesinais.content

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import java.io.InputStream

/**
 * Reads the question cards from cards.json and gives them to the app in order (FR-1, FR-2).
 *
 * The Android layer passes a function that opens the bundled asset. Keeping the
 * source behind a lambda means the parsing and ordering logic can be unit-tested
 * on the plain JVM, with no device (see CardRepositoryTest).
 *
 * FR-1 also says the app must refuse to start if the file is broken. The schema is
 * checked at build time (CardSchemaTest / T002); here we fail loudly on any parse or
 * reference error so a bad file can never reach a patient silently.
 */
class CardRepository(private val open: () -> InputStream) {

    private val json = Json {
        ignoreUnknownKeys = false
        explicitNulls = false
    }

    /** Parse and validate the whole file. Throws CardContentException if anything is wrong. */
    fun load(): LoadedCards {
        val file: CardFile = try {
            val text = open().use { it.readBytes().toString(Charsets.UTF_8) }
            json.decodeFromString(CardFile.serializer(), text)
        } catch (e: Exception) {
            throw CardContentException("cards.json could not be read: ${e.message}", e)
        }

        val ids = file.cards.map { it.id }
        if (ids.size != ids.toSet().size) {
            throw CardContentException("Two cards share the same id.")
        }
        val orders = file.cards.map { it.order }
        if (orders.size != orders.toSet().size) {
            throw CardContentException("Two cards share the same order.")
        }

        val ordered = file.cards.sortedBy { it.order }

        // Resolve every card's options now, so a bad option-set name fails at start,
        // not in front of a patient.
        ordered.forEach { card -> resolveCardOptions(card, file.optionSets) }

        return LoadedCards(ordered, file.optionSets)
    }
}

private val optionJson = Json { ignoreUnknownKeys = false }

/**
 * Resolve an `options` value: either a named option_set, an inline list, or nothing.
 * Used for both a card's options and a follow-up's options. The UI already holds the
 * loaded option sets, so it needs no repository instance.
 */
fun resolveOptions(
    raw: JsonElement?,
    sets: Map<String, List<Option>>,
    where: String
): List<Option> = when (raw) {
    null -> emptyList()
    is JsonArray -> optionJson.decodeFromJsonElement<List<Option>>(raw)
    is JsonPrimitive -> sets[raw.content]
        ?: throw CardContentException("$where: option set '${raw.content}' does not exist.")
    else -> throw CardContentException("$where: 'options' must be a name or a list.")
}

/** The options a card shows the patient, in the order cards.json lists them. */
fun resolveCardOptions(card: Card, sets: Map<String, List<Option>>): List<Option> =
    resolveOptions(card.options, sets, card.id)

/** The options a card's follow-up shows the patient (e.g. the bleeding body map). */
fun resolveFollowUpOptions(card: Card, sets: Map<String, List<Option>>): List<Option> =
    resolveOptions(card.followUp?.options, sets, "${card.id} follow-up")

/** The result of loading: cards already sorted by [Card.order], plus the shared option sets. */
data class LoadedCards(
    val cards: List<Card>,
    val optionSets: Map<String, List<Option>>
)

class CardContentException(message: String, cause: Throwable? = null) : Exception(message, cause)
