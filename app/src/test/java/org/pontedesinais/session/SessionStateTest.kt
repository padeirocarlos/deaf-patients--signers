package org.pontedesinais.session

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.pontedesinais.content.Action
import org.pontedesinais.content.Card
import org.pontedesinais.content.CardType
import org.pontedesinais.content.FollowUp
import org.pontedesinais.content.ShowIf

/**
 * T006 / FR-2, FR-5, FR-11 and T013 / FR-6, FR-7: the session moves forward and back,
 * skips hidden cards, opens follow-ups, arms actions, and clears fully.
 */
class SessionStateTest {

    private fun card(
        n: Int,
        showIf: ShowIf? = null,
        followUp: FollowUp? = null,
        action: Action? = null
    ) = Card(
        id = "card_%02d".format(n),
        order = n,
        group = "main_complaint",
        type = CardType.YES_NO,
        textPt = "pergunta $n",
        textEn = "question $n",
        summaryLabelPt = "resposta $n",
        video = "videos/card_%02d.mp4".format(n),
        showIf = showIf,
        followUp = followUp,
        action = action,
        status = "script_draft"
    )

    @Test
    fun `walks five cards forward and two back`() {
        val session = SessionState((1..10).map { card(it) })

        repeat(5) { session.next() }
        assertEquals(5, session.index)
        assertEquals("card_06", session.current?.id)

        session.back()
        session.back()
        assertEquals(3, session.index)
        assertEquals("card_04", session.current?.id)
        assertFalse(session.isFirst)
    }

    @Test
    fun `skips a card whose show_if is not met, and shows it when it is`() {
        val cards = listOf(
            card(1),
            card(2),
            card(3, showIf = ShowIf(card = "card_01", answerIn = listOf("sim")))
        )

        val a = SessionState(cards)
        a.submitAnswer(Answer.Chosen(listOf("nao")))   // card_01 -> card_02
        a.next()                                        // card_03 hidden -> finished
        assertTrue(a.isFinished)

        val b = SessionState(cards)
        b.submitAnswer(Answer.Chosen(listOf("sim")))    // card_01 -> card_02
        b.next()                                        // card_02 -> card_03 (now visible)
        assertEquals("card_03", b.current?.id)
    }

    @Test
    fun `a sim answer opens the follow-up, then the follow-up answer advances (FR-6)`() {
        val fu = FollowUp(
            whenAnswers = listOf("sim"),
            type = CardType.BODY_MAP,
            options = null,
            summaryLabelPt = "Local do sangramento"
        )
        val session = SessionState(listOf(card(1, followUp = fu), card(2)))

        session.submitAnswer(Answer.Chosen(listOf("sim")))
        assertEquals(SessionState.Mode.FOLLOW_UP, session.mode)
        assertEquals("card_01", session.current?.id)   // still on the same card

        session.submitAnswer(Answer.Chosen(listOf("peito")))
        assertEquals(SessionState.Mode.QUESTION, session.mode)
        assertEquals("card_02", session.current?.id)
        assertEquals(
            Answer.Chosen(listOf("peito")),
            session.answerFor(followUpKey("card_01"))
        )
    }

    @Test
    fun `a nao answer does not open the follow-up`() {
        val fu = FollowUp(listOf("sim"), CardType.PHOTO, null, "Foto")
        val session = SessionState(listOf(card(1, followUp = fu), card(2)))
        session.submitAnswer(Answer.Chosen(listOf("nao")))
        assertEquals(SessionState.Mode.QUESTION, session.mode)
        assertEquals("card_02", session.current?.id)
    }

    @Test
    fun `a triggering answer arms the action once (FR-7)`() {
        val action = Action(whenAnswers = listOf("sim"), action = "start_live_call")
        val session = SessionState(listOf(card(1, action = action), card(2)))

        session.submitAnswer(Answer.Chosen(listOf("sim")))
        assertNotNull(session.pendingAction)
        assertEquals("start_live_call", session.pendingAction?.action)

        val consumed = session.consumeAction()
        assertEquals("start_live_call", consumed?.action)
        assertNull(session.pendingAction)   // fired only once
    }

    @Test
    fun `clear wipes every answer and resets to the start (FR-11)`() {
        val session = SessionState((1..5).map { card(it) })
        session.submitAnswer(Answer.Chosen(listOf("sim")))
        session.submitAnswer(Answer.Chosen(listOf("nao")))
        assertEquals(2, session.answersSnapshot().size)

        session.clear()
        assertEquals(0, session.index)
        assertEquals(SessionState.Mode.QUESTION, session.mode)
        assertTrue(session.answersSnapshot().isEmpty())
        assertNull(session.answerFor("card_01"))
    }
}
