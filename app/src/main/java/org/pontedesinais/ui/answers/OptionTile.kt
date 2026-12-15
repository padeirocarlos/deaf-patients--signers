package org.pontedesinais.ui.answers

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.pontedesinais.content.Option
import org.pontedesinais.ui.theme.OnAnswer
import org.pontedesinais.ui.theme.fillFor

/**
 * One large picture button: a Material icon, the short Portuguese word, and the option's
 * fixed colour. Used by the choice, scale, time and body-map answers. Always well above
 * the 64 dp touch minimum, and meaning never depends on reading the word.
 */
@Composable
fun OptionTile(
    option: Option,
    selected: Boolean,
    dimmed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 56.dp,
    fill: Color = fillFor(option.color)
) {
    val scale by animateFloatAsState(if (selected) 1.05f else 1f, label = "tileScale")

    Surface(
        onClick = onClick,
        enabled = !dimmed,
        shape = RoundedCornerShape(22.dp),
        color = if (dimmed) fill.copy(alpha = 0.35f) else fill,
        modifier = modifier
            .heightIn(min = 96.dp)
            .scale(scale)
            .then(
                if (selected) Modifier.border(5.dp, Color.White, RoundedCornerShape(22.dp))
                else Modifier
            )
    ) {
        Box(Modifier.fillMaxSize().padding(12.dp)) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = iconFor(option.icon),
                    contentDescription = null,
                    tint = OnAnswer,
                    modifier = Modifier.size(iconSize)
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = option.labelPt,
                    color = OnAnswer,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center
                )
            }
            if (selected) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.TopEnd).size(32.dp)
                )
            }
        }
    }
}
