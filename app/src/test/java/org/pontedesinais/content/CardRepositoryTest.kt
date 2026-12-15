package org.pontedesinais.content

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.FileInputStream

/**
 * T003 / FR-1, FR-2: CardRepository loads every card in the right order.
 */
class CardRepositoryTest {

    private fun repo() = CardRepository { FileInputStream(TestContent.cardsFile) }

    @Test
    fun `loads all 30 cards in order`() {
        val loaded = repo().load()
        assertEquals("expected 30 cards", 30, loaded.cards.size)

        val orders = loaded.cards.map { it.order }
        assertEquals("cards must be sorted by order", orders.sorted(), orders)
        assertEquals(1, loaded.cards.first().order)
        assertEquals("card_01", loaded.cards.first().id)
    }

    @Test
    fun `resolves named option sets to real options`() {
        val loaded = repo().load()
        val firstYesNo = loaded.cards.first { it.type == CardType.YES_NO }
        val options = resolveCardOptions(firstYesNo, loaded.optionSets)
        assertTrue("a yes/no card has a green Sim option", options.any { it.color == OptionColor.GREEN })
        assertTrue("a yes/no card has a red Não option", options.any { it.color == OptionColor.RED })
    }

    @Test
    fun `a bad option set name is rejected`() {
        val broken = """
            {"version":"x","option_sets":{},"cards":[
              {"id":"card_01","order":1,"group":"start","type":"yes_no",
               "text_pt":"a","text_en":"a","summary_label_pt":"a",
               "video":"videos/card_01.mp4","options":"does_not_exist","status":"script_draft"}
            ]}
        """.trimIndent()
        val repo = CardRepository { broken.byteInputStream() }
        var threw = false
        try {
            repo.load()
        } catch (e: CardContentException) {
            threw = true
        }
        assertTrue("a missing option set must be rejected at load", threw)
    }
}
