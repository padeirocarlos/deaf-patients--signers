package org.pontedesinais.rules

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.pontedesinais.content.CardRepository
import org.pontedesinais.content.FlagLevel
import org.pontedesinais.content.TestContent
import org.pontedesinais.session.Answer
import java.io.FileInputStream

/**
 * T014 / FR-9: flags are raised from the real cards, urgent first. Covers AC-6 (allergy)
 * and AC-7 (breathing difficulty).
 */
class FlagRulesTest {

    private val cards = CardRepository { FileInputStream(TestContent.cardsFile) }.load().cards

    @Test
    fun `breathing difficulty sim raises a red urgent flag at the top (AC-7)`() {
        val flags = FlagRules.evaluate(
            cards,
            mapOf("card_13" to Answer.Chosen(listOf("sim")))
        )
        assertEquals(1, flags.size)
        assertEquals(FlagLevel.URGENT, flags.first().level)
        assertTrue(flags.first().textPt.contains("respirar"))
    }

    @Test
    fun `allergy sim and nao_sei both raise a warning (AC-6)`() {
        val sim = FlagRules.evaluate(cards, mapOf("card_18" to Answer.Chosen(listOf("sim"))))
        assertEquals(FlagLevel.WARNING, sim.single().level)
        assertTrue(sim.single().textPt.contains("Alergia"))

        val unknown = FlagRules.evaluate(cards, mapOf("card_18" to Answer.Chosen(listOf("nao_sei"))))
        assertEquals(FlagLevel.WARNING, unknown.single().level)
    }

    @Test
    fun `urgent flags sort above warnings`() {
        val flags = FlagRules.evaluate(
            cards,
            mapOf(
                "card_18" to Answer.Chosen(listOf("sim")),   // warning
                "card_13" to Answer.Chosen(listOf("sim"))    // urgent
            )
        )
        assertEquals(FlagLevel.URGENT, flags.first().level)
        assertEquals(FlagLevel.WARNING, flags.last().level)
    }

    @Test
    fun `a scale answer of 8 raises the strong-pain warning`() {
        val flags = FlagRules.evaluate(cards, mapOf("card_06" to Answer.Numeric(8)))
        assertEquals(FlagLevel.WARNING, flags.single().level)
        assertTrue(flags.single().textPt.contains("Dor forte"))
    }

    @Test
    fun `no answers means no flags`() {
        assertTrue(FlagRules.evaluate(cards, emptyMap()).isEmpty())
    }
}
