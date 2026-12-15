package org.pontedesinais.rules

import org.pontedesinais.content.Card
import org.pontedesinais.content.FlagLevel
import org.pontedesinais.session.Answer

/**
 * A warning the nurse should see, raised by a patient's answer. The flag text and its
 * level are written by clinicians in cards.json (constitution rule 6); this code only
 * decides which ones to show, and in what order.
 */
data class RaisedFlag(
    val level: FlagLevel,
    val textPt: String,
    val cardId: String,
    val order: Int
)

/**
 * FR-9: turn the session's answers into flags for the summary, urgent first.
 *
 * Pure Kotlin so it is unit-tested on the JVM (FlagRulesTest covers AC-6 and AC-7).
 */
object FlagRules {

    fun evaluate(cards: List<Card>, answers: Map<String, Answer>): List<RaisedFlag> {
        val raised = mutableListOf<RaisedFlag>()
        for (card in cards) {
            val keys = answers[card.id]?.keys() ?: continue
            for (flag in card.flags) {
                if (keys.any { it in flag.whenAnswers }) {
                    raised += RaisedFlag(flag.level, flag.textPt, card.id, card.order)
                }
            }
        }
        // Urgent flags first, then warnings; within a level, in card order.
        return raised.sortedWith(
            compareBy({ if (it.level == FlagLevel.URGENT) 0 else 1 }, { it.order })
        )
    }
}
