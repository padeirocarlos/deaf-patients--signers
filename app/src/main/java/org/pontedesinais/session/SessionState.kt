package org.pontedesinais.session

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.pontedesinais.content.Action
import org.pontedesinais.content.Card

/**
 * What a patient answered to one card.
 *
 * `keys()` returns the comparable strings an answer produces, so flags (FR-9) and
 * `show_if` (FR-2) can be matched the same way for every answer type: an option id,
 * a number, or a time unit.
 */
sealed interface Answer {
    fun keys(): List<String>

    /** yes/no, choice and body map: the chosen option id(s). */
    data class Chosen(val ids: List<String>) : Answer {
        override fun keys() = ids
    }

    /** number and scale: a single number. */
    data class Numeric(val value: Int) : Answer {
        override fun keys() = listOf(value.toString())
    }

    /** time: a number and a unit (hours, days, weeks, months). */
    data class Timed(val value: Int, val unitId: String) : Answer {
        override fun keys() = listOf(unitId)
    }

    /** photo: an image held in memory only (never written to disk — FR-11). */
    data class Photo(val bitmap: android.graphics.Bitmap?) : Answer {
        override fun keys() = emptyList<String>()
    }
}

/** The key a card's follow-up answer is stored under (e.g. the bleeding body map). */
fun followUpKey(cardId: String): String = "${cardId}__followup"

/**
 * Holds one patient session: where we are in the cards, whether we are on a card's
 * follow-up question, what was answered, and any action waiting to fire.
 *
 * Privacy by default (constitution rule 5, FR-11): answers live ONLY here, in memory.
 * [clear] wipes everything and is called when the session ends and when the app closes.
 *
 * Compose snapshot state drives recomposition, but there is no Android dependency, so
 * the navigation logic is unit-tested on the plain JVM.
 */
class SessionState(val cards: List<Card>) {

    enum class Mode { QUESTION, FOLLOW_UP }

    private var indexState by mutableIntStateOf(0)
    private var modeState by mutableStateOf(Mode.QUESTION)
    private var pendingActionState by mutableStateOf<Action?>(null)
    private val answers = mutableStateMapOf<String, Answer>()

    val index: Int get() = indexState
    val mode: Mode get() = modeState
    val current: Card? get() = cards.getOrNull(indexState)

    val isFirst: Boolean get() = indexState == 0 && modeState == Mode.QUESTION
    val isFinished: Boolean get() = indexState >= cards.size
    val cardsShown: Int get() = minOf(indexState + 1, cards.size)

    /** An action (e.g. start a live call) that the current answer triggered, if any. */
    val pendingAction: Action? get() = pendingActionState

    /**
     * Record the patient's answer. On the main question this may (FR-6) open the card's
     * follow-up, (FR-7) arm an action, or simply move to the next card. On a follow-up it
     * records the follow-up answer and moves on.
     */
    fun submitAnswer(answer: Answer) {
        val card = current ?: return
        when (modeState) {
            Mode.QUESTION -> {
                answers[card.id] = answer
                card.action?.let { act ->
                    if (answer.keys().any { it in act.whenAnswers }) pendingActionState = act
                }
                val followUp = card.followUp
                val opensFollowUp = followUp != null && answer.keys().any { it in followUp.whenAnswers }
                if (opensFollowUp) modeState = Mode.FOLLOW_UP else next()
            }
            Mode.FOLLOW_UP -> {
                answers[followUpKey(card.id)] = answer
                next()
            }
        }
    }

    /** Read and clear a pending action, so the UI fires it exactly once. */
    fun consumeAction(): Action? {
        val a = pendingActionState
        pendingActionState = null
        return a
    }

    /** Move forward to the next visible card, leaving any follow-up. */
    fun next() {
        modeState = Mode.QUESTION
        var i = indexState + 1
        while (i < cards.size && !isVisible(cards[i])) i++
        indexState = i
    }

    /**
     * Go back (FR-5). From a follow-up, back returns to that card's main question;
     * otherwise it steps to the previous visible card.
     */
    fun back() {
        if (modeState == Mode.FOLLOW_UP) {
            modeState = Mode.QUESTION
            return
        }
        var i = indexState - 1
        while (i > 0 && !isVisible(cards[i])) i--
        if (i >= 0) indexState = i
    }

    /**
     * FR-2: a card with a `show_if` appears only when an earlier card got one of the
     * named answers. A card with no `show_if` is always visible.
     */
    fun isVisible(card: Card): Boolean {
        val rule = card.showIf ?: return true
        val given = answers[rule.card]?.keys() ?: return false
        return given.any { it in rule.answerIn }
    }

    fun answerFor(cardId: String): Answer? = answers[cardId]

    /** Wipe every answer and reset (constitution rule 5, FR-11). */
    fun clear() {
        answers.clear()
        indexState = 0
        modeState = Mode.QUESTION
        pendingActionState = null
    }

    /** Only for tests and the summary: a read-only copy of the answers so far. */
    fun answersSnapshot(): Map<String, Answer> = answers.toMap()
}
