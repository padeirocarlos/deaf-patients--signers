package org.pontedesinais.ui.answers

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.pontedesinais.content.Option
import org.pontedesinais.content.OptionColor
import org.pontedesinais.session.Answer
import org.pontedesinais.ui.tapBuzz
import org.pontedesinais.ui.theme.OnAnswer
import org.pontedesinais.ui.theme.fillFor

/**
 * The yes/no answer area (FR-3). It satisfies AC-3: a tap highlights the choice, the
 * tablet vibrates briefly, and then the next card opens.
 *
 * The three colours sit in FIXED places so patients learn the pattern once
 * (constitution section 3): green Sim on the left, red Não in the middle, gray Não sei
 * on the right. A set with only Sim/Não leaves the right slot empty on purpose, so Sim
 * never moves. Every button is far larger than the 64 dp minimum and shows a picture,
 * a colour and a short word, so meaning never depends on reading.
 */
@Composable
fun YesNoAnswer(
    options: List<Option>,
    onAnswer: (Answer) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var chosen by remember(options) { mutableStateOf<String?>(null) }

    // After a choice: keep the highlight on screen a moment, buzz, then advance (AC-3).
    LaunchedEffect(chosen) {
        val id = chosen ?: return@LaunchedEffect
        tapBuzz(context)
        delay(260)
        onAnswer(Answer.Chosen(listOf(id)))
    }

    // Place each option in its fixed slot by colour.
    val slots = arrayOfNulls<Option>(3)
    options.forEach { opt ->
        val slot = when (opt.color) {
            OptionColor.GREEN -> 0
            OptionColor.RED -> 1
            OptionColor.GRAY, OptionColor.NEUTRAL -> 2
        }
        slots[slot] = opt
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        slots.forEach { opt ->
            if (opt == null) {
                Spacer(Modifier.weight(1f))
            } else {
                AnswerButton(
                    option = opt,
                    isChosen = chosen == opt.id,
                    anyChosen = chosen != null,
                    onClick = { if (chosen == null) chosen = opt.id },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AnswerButton(
    option: Option,
    isChosen: Boolean,
    anyChosen: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(if (isChosen) 1.04f else 1f, label = "scale")
    val dim = anyChosen && !isChosen

    Surface(
        onClick = onClick,
        enabled = !anyChosen,
        shape = RoundedCornerShape(24.dp),
        color = fillFor(option.color).let { if (dim) it.copy(alpha = 0.35f) else it },
        modifier = modifier
            .fillMaxHeight()
            .heightIn(min = 140.dp)
            .scale(scale)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(84.dp)) {
                Icon(
                    imageVector = iconFor(option.icon),
                    contentDescription = null,
                    tint = OnAnswer,
                    modifier = Modifier.size(if (isChosen) 84.dp else 72.dp)
                )
            }
            Spacer(Modifier.size(12.dp))
            Text(
                text = option.labelPt,
                color = OnAnswer,
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 30.sp),
                textAlign = TextAlign.Center
            )
        }
    }
}
