package org.pontedesinais.rules

import org.pontedesinais.content.Card
import org.pontedesinais.content.Option
import org.pontedesinais.content.resolveCardOptions
import org.pontedesinais.content.resolveFollowUpOptions
import org.pontedesinais.session.Answer
import org.pontedesinais.session.followUpKey

/** One line of the nurse's summary: a short Portuguese label and the patient's answer. */
data class SummaryRow(val label: String, val value: String)

/**
 * FR-8: build the summary from each card's `summary_label_pt` and the chosen answers,
 * in card order, including any follow-up answers. Pure Kotlin, so it is unit-tested.
 */
fun buildSummary(
    cards: List<Card>,
    answers: Map<String, Answer>,
    sets: Map<String, List<Option>>
): List<SummaryRow> {
    val rows = mutableListOf<SummaryRow>()
    for (card in cards) {
        val ans = answers[card.id]
        if (ans != null && card.summaryLabelPt != null) {
            rows += SummaryRow(card.summaryLabelPt, renderValue(ans, resolveCardOptions(card, sets)))
        }
        val followUp = card.followUp
        val followAns = answers[followUpKey(card.id)]
        if (followUp != null && followAns != null) {
            rows += SummaryRow(followUp.summaryLabelPt, renderValue(followAns, resolveFollowUpOptions(card, sets)))
        }
    }
    return rows
}

/** The patient's answer as a short Portuguese string. */
fun renderValue(answer: Answer, options: List<Option>): String = when (answer) {
    is Answer.Chosen ->
        answer.ids.joinToString(", ") { id -> options.firstOrNull { it.id == id }?.labelPt ?: id }
    is Answer.Numeric -> answer.value.toString()
    is Answer.Timed -> {
        val unit = options.firstOrNull { it.id == answer.unitId }?.labelPt ?: answer.unitId
        "${answer.value} $unit"
    }
    is Answer.Photo -> "Foto"
}
