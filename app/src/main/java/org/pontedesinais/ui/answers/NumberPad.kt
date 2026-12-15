package org.pontedesinais.ui.answers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.pontedesinais.ui.tapBuzz
import org.pontedesinais.ui.theme.Ink
import org.pontedesinais.ui.theme.NeutralOption
import org.pontedesinais.ui.theme.NumberText
import org.pontedesinais.ui.theme.OnAnswer
import org.pontedesinais.ui.theme.SimGreen

/**
 * A big number keypad (FR-3). The patient never types letters (constitution rule 1):
 * numbers are entered here, or by the nurse. Digits show at least 48 sp.
 */
@Composable
fun NumberPad(
    onConfirm: (Int) -> Unit,
    modifier: Modifier = Modifier,
    maxDigits: Int = 3
) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }

    fun press(d: String) {
        tapBuzz(context)
        if (text.length < maxDigits) text += d
    }

    Column(
        modifier = modifier.widthIn(max = 460.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Current number, large.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 96.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.ifEmpty { "0" },
                style = NumberText,
                color = Ink,
                textAlign = TextAlign.Center
            )
        }

        listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9")).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { d -> Key(label = d, onClick = { press(d) }) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Key(
                icon = Icons.AutoMirrored.Rounded.Backspace,
                fill = NeutralOption,
                onClick = {
                    tapBuzz(context)
                    if (text.isNotEmpty()) text = text.dropLast(1)
                }
            )
            Key(label = "0", onClick = { press("0") })
            Key(
                icon = Icons.Rounded.Check,
                fill = SimGreen,
                enabled = text.isNotEmpty(),
                onClick = {
                    tapBuzz(context)
                    onConfirm(text.toIntOrNull() ?: 0)
                }
            )
        }
    }
}

@Composable
private fun Key(
    label: String? = null,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    fill: Color = Color(0xFFFFFFFF),
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val onColor = if (fill == Color(0xFFFFFFFF)) Ink else OnAnswer
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(18.dp),
        color = if (enabled) fill else fill.copy(alpha = 0.4f),
        modifier = Modifier.size(96.dp)
    ) {
        Box(Modifier.padding(8.dp), contentAlignment = Alignment.Center) {
            when {
                icon != null -> Icon(icon, contentDescription = null, tint = onColor, modifier = Modifier.size(40.dp))
                label != null -> Text(label, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = onColor)
            }
        }
    }
}
