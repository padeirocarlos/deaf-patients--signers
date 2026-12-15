package org.pontedesinais.ui.answers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.pontedesinais.content.Option
import org.pontedesinais.session.Answer
import org.pontedesinais.ui.tapBuzz
import org.pontedesinais.ui.theme.NaoRed
import org.pontedesinais.ui.theme.SimGreen

/**
 * The pain-scale answer area (FR-3): six faces for 0, 2, 4, 6, 8 and 10. The faces run
 * from green (no pain) to red (worst), so the meaning is clear without reading. A tap
 * buzzes and moves on, saving the number.
 */
@Composable
fun ScaleAnswer(
    options: List<Option>,
    onAnswer: (Answer) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var chosen by remember(options) { mutableStateOf<String?>(null) }

    LaunchedEffect(chosen) {
        val id = chosen ?: return@LaunchedEffect
        tapBuzz(context)
        delay(260)
        onAnswer(Answer.Numeric(id.toIntOrNull() ?: 0))
    }

    val last = (options.size - 1).coerceAtLeast(1)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEachIndexed { i, opt ->
            OptionTile(
                option = opt,
                selected = chosen == opt.id,
                dimmed = chosen != null && chosen != opt.id,
                onClick = { if (chosen == null) chosen = opt.id },
                modifier = Modifier.weight(1f).height(190.dp),
                iconSize = 52.dp,
                fill = lerp(SimGreen, NaoRed, i.toFloat() / last)
            )
        }
    }
}
