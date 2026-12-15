package org.pontedesinais.content

import com.fasterxml.jackson.databind.ObjectMapper
import com.networknt.schema.JsonSchemaFactory
import com.networknt.schema.SpecVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * T002 / FR-1: the build fails if cards.json breaks the schema (or, once videos are
 * recorded, if a video file is missing). This test runs on the JVM during `./gradlew test`,
 * so bad content can never reach a tablet.
 */
class CardSchemaTest {

    private val mapper = ObjectMapper()

    @Test
    fun `cards json matches the schema`() {
        val schemaNode = mapper.readTree(TestContent.schemaFile)
        val cardsNode = mapper.readTree(TestContent.cardsFile)

        val factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012)
        val schema = factory.getSchema(schemaNode)
        val errors = schema.validate(cardsNode)

        assertTrue(
            "cards.json breaks the schema:\n" + errors.joinToString("\n") { " - $it" },
            errors.isEmpty()
        )
    }

    @Test
    fun `ids and orders are unique`() {
        val cards = mapper.readTree(TestContent.cardsFile).get("cards")
        val ids = cards.map { it.get("id").asText() }
        val orders = cards.map { it.get("order").asInt() }
        assertEquals("duplicate card ids", ids.size, ids.toSet().size)
        assertEquals("duplicate card orders", orders.size, orders.toSet().size)
    }

    @Test
    fun `every recorded video file exists`() {
        // Videos are recorded card by card (content/recording-guide.md). While the folder
        // is absent we skip; once it exists, a card naming a missing file fails the build.
        val dir = TestContent.videosDir
        if (!dir.exists()) return
        val cards = mapper.readTree(TestContent.cardsFile).get("cards")
        val missing = cards
            .map { it.get("video").asText() }           // e.g. "videos/card_01.mp4"
            .map { it.removePrefix("videos/") }
            .filterNot { java.io.File(dir, it).exists() }
        assertTrue("missing video files: $missing", missing.isEmpty())
    }
}
