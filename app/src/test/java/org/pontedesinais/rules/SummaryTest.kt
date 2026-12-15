package org.pontedesinais.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.pontedesinais.content.CardRepository
import org.pontedesinais.content.TestContent
import org.pontedesinais.session.Answer
import org.pontedesinais.session.followUpKey
import java.io.FileInputStream

/**
 * T015 / FR-8, AC-5: the summary lists answers as short Portuguese labels, in card order,
 * including follow-ups, with the right value for each answer type.
 */
class SummaryTest {

    private val loaded = CardRepository { FileInputStream(TestContent.cardsFile) }.load()

    @Test
    fun `builds labelled rows in card order with the right values`() {
        val answers = mapOf(
            "card_01" to Answer.Chosen(listOf("sim")),      // yes/no
            "card_04" to Answer.Chosen(listOf("peito")),    // body map
            "card_05" to Answer.Timed(3, "dias"),           // time
            "card_06" to Answer.Numeric(8)                  // scale
        )
        val rows = buildSummary(loaded.cards, answers, loaded.optionSets)

        // In card order.
        assertEquals(listOf("card_01", "card_04", "card_05", "card_06").size, rows.size)
        assertEquals("Aceita usar o tablet", rows[0].label)
        assertEquals("Sim", rows[0].value)
        assertEquals("Local da dor", rows[1].label)
        assertEquals("Peito", rows[1].value)
        assertEquals("3 Dias", rows[2].value)
        assertEquals("8", rows[3].value)
    }

    @Test
    fun `includes a follow-up answer after its card`() {
        val answers = mapOf(
            "card_14" to Answer.Chosen(listOf("sim")),
            followUpKey("card_14") to Answer.Chosen(listOf("abdomen"))
        )
        val rows = buildSummary(loaded.cards, answers, loaded.optionSets)
        assertEquals("Sangramento", rows[0].label)
        assertEquals("Sim", rows[0].value)
        assertEquals("Local do sangramento", rows[1].label)
        assertEquals("Abdómen", rows[1].value)
    }

    @Test
    fun `multiple choice joins the labels`() {
        val answers = mapOf("card_19" to Answer.Chosen(listOf("diabetes", "asma")))
        val rows = buildSummary(loaded.cards, answers, loaded.optionSets)
        assertEquals("Doenças crónicas", rows.single().label)
        assertTrue(rows.single().value.contains("Diabetes"))
        assertTrue(rows.single().value.contains("Asma"))
    }
}
