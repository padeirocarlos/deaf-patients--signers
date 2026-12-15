package org.pontedesinais.content

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

/**
 * Kotlin model of content/cards.json. Cards are data, not code (constitution rule 7):
 * adding or changing a question means editing cards.json, never this file.
 *
 * The field names mirror the schema in content/card.schema.json.
 */

@Serializable
enum class OptionColor {
    @SerialName("green") GREEN,   // Sim — always on the left
    @SerialName("red") RED,       // Não — in the middle
    @SerialName("gray") GRAY,     // Não sei — on the right
    @SerialName("neutral") NEUTRAL
}

@Serializable
enum class CardType {
    @SerialName("yes_no") YES_NO,
    @SerialName("choice") CHOICE,
    @SerialName("time") TIME,
    @SerialName("scale") SCALE,
    @SerialName("body_map") BODY_MAP,
    @SerialName("number") NUMBER,
    @SerialName("photo") PHOTO,
    @SerialName("instruction") INSTRUCTION
}

@Serializable
data class Option(
    val id: String,
    @SerialName("label_pt") val labelPt: String,
    val icon: String? = null,
    val color: OptionColor
)

@Serializable
enum class FlagLevel {
    @SerialName("warning") WARNING,
    @SerialName("urgent") URGENT
}

@Serializable
data class FollowUp(
    @SerialName("when") val whenAnswers: List<String>,
    val type: CardType,
    val options: JsonElement? = null,
    @SerialName("summary_label_pt") val summaryLabelPt: String
)

@Serializable
data class Action(
    @SerialName("when") val whenAnswers: List<String>,
    @SerialName("do") val action: String
)

@Serializable
data class ShowIf(
    val card: String,
    @SerialName("answer_in") val answerIn: List<String>
)

@Serializable
data class NurseInput(
    val id: String,
    @SerialName("label_pt") val labelPt: String
)

@Serializable
data class Card(
    val id: String,
    val order: Int,
    val group: String,
    val type: CardType,
    val multiple: Boolean = false,
    @SerialName("text_pt") val textPt: String,
    @SerialName("text_en") val textEn: String,
    @SerialName("summary_label_pt") val summaryLabelPt: String? = null,
    val video: String,
    /** A String (name of an option_set) or an inline array of options. Resolved by CardRepository. */
    val options: JsonElement? = null,
    @SerialName("follow_up") val followUp: FollowUp? = null,
    val action: Action? = null,
    val flags: List<FlagJson> = emptyList(),
    @SerialName("show_if") val showIf: ShowIf? = null,
    @SerialName("nurse_inputs") val nurseInputs: List<NurseInput> = emptyList(),
    val status: String
)

/** A flag as written in cards.json, where the trigger field is spelled "when". */
@Serializable
data class FlagJson(
    @SerialName("when") val whenAnswers: List<String>,
    val level: FlagLevel,
    @SerialName("text_pt") val textPt: String
)

@Serializable
data class CardFile(
    val version: String,
    val note: String? = null,
    @SerialName("option_sets") val optionSets: Map<String, List<Option>>,
    val cards: List<Card>
)
