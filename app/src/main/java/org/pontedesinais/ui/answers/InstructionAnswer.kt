package org.pontedesinais.ui.answers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.pontedesinais.R
import org.pontedesinais.content.Card
import org.pontedesinais.ui.theme.BrandTeal
import org.pontedesinais.ui.theme.OnAnswer

/**
 * The instruction answer area (FR-10, AC-8). The nurse fills in any numbers the card
 * needs (times per day, days, a call number); the patient then sees them in large type
 * next to the LSM video. No patient answer is recorded.
 */
@Composable
fun InstructionAnswer(
    card: Card,
    onAdvance: () -> Unit,
    modifier: Modifier = Modifier
) {
    val values = remember(card.id) { mutableStateMapOf<String, Int>() }
    val blanks = Regex("__").findAll(card.textPt).count()
    val inlineInputs = card.nurseInputs.take(blanks)
    val standaloneInputs = card.nurseInputs.drop(blanks)

    // Fill one number at a time, in order, on the keypad.
    val pending = card.nurseInputs.firstOrNull { it.id !in values }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        if (pending != null) {
            Text(pending.labelPt, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            NumberPad(onConfirm = { values[pending.id] = it }, maxDigits = 3)
        } else {
            if (blanks > 0) {
                Text(
                    text = buildInstruction(card.textPt, inlineInputs.map { values[it.id] }),
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
            }
            standaloneInputs.forEach { input ->
                BigNumber(label = input.labelPt, value = values[input.id])
            }
            Button(
                onClick = onAdvance,
                modifier = Modifier.heightIn(min = 72.dp).widthIn(min = 220.dp)
            ) {
                Text(stringResource(R.string.next), style = MaterialTheme.typography.titleLarge)
            }
        }
    }
}

/** The instruction sentence with each blank replaced by its number, shown large. */
private fun buildInstruction(textPt: String, numbers: List<Int?>) = buildAnnotatedString {
    val parts = textPt.split("__")
    parts.forEachIndexed { i, part ->
        append(part)
        if (i < parts.size - 1) {
            withStyle(SpanStyle(fontSize = 48.sp, fontWeight = FontWeight.Bold, color = BrandTeal)) {
                append(numbers.getOrNull(i)?.toString() ?: "__")
            }
        }
    }
}

@Composable
private fun BigNumber(label: String, value: Int?) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = BrandTeal,
        modifier = Modifier.widthIn(min = 220.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = OnAnswer.copy(alpha = 0.85f), style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.padding(top = 4.dp))
            Text(
                text = value?.toString() ?: "—",
                color = OnAnswer,
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
