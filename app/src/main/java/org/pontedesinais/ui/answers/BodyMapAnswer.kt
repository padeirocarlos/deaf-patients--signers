package org.pontedesinais.ui.answers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.pontedesinais.content.Option
import org.pontedesinais.session.Answer
import org.pontedesinais.ui.tapBuzz
import org.pontedesinais.ui.theme.NeutralOption
import org.pontedesinais.ui.theme.OnAnswer

/**
 * The body-map answer area (FR-3): a simple body drawing with tappable parts. The patient
 * taps where the problem is; no reading is needed. Saved as the body-part id.
 *
 * A follow-up (card_14) reuses this to ask where the bleeding is (FR-6).
 */
@Composable
fun BodyMapAnswer(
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
        onAnswer(Answer.Chosen(listOf(id)))
    }

    // Where each part sits, as a fraction of the drawing (x, y of the chip centre).
    val positions = mapOf(
        "cabeca" to Offset(0.5f, 0.10f),
        "peito" to Offset(0.5f, 0.34f),
        "abdomen" to Offset(0.5f, 0.53f),
        "braco" to Offset(0.20f, 0.42f),
        "perna" to Offset(0.5f, 0.82f)
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight
        val silhouette = Color(0xFFDDE6E4)

        // Light body outline behind the taps, as a visual cue.
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val stroke = Stroke(width = size.width * 0.012f)
            // head
            drawCircle(silhouette, radius = size.width * 0.09f, center = Offset(cx, size.height * 0.10f))
            // torso
            drawRoundRect(
                color = silhouette,
                topLeft = Offset(cx - size.width * 0.14f, size.height * 0.22f),
                size = Size(size.width * 0.28f, size.height * 0.42f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(40f, 40f),
                style = stroke
            )
            // arms
            drawLine(silhouette, Offset(cx - size.width * 0.14f, size.height * 0.26f), Offset(cx - size.width * 0.30f, size.height * 0.50f), strokeWidth = size.width * 0.02f)
            drawLine(silhouette, Offset(cx + size.width * 0.14f, size.height * 0.26f), Offset(cx + size.width * 0.30f, size.height * 0.50f), strokeWidth = size.width * 0.02f)
            // legs
            drawLine(silhouette, Offset(cx - size.width * 0.05f, size.height * 0.64f), Offset(cx - size.width * 0.08f, size.height * 0.95f), strokeWidth = size.width * 0.03f)
            drawLine(silhouette, Offset(cx + size.width * 0.05f, size.height * 0.64f), Offset(cx + size.width * 0.08f, size.height * 0.95f), strokeWidth = size.width * 0.03f)
        }

        val chipW = 150.dp
        options.forEach { opt ->
            val p = positions[opt.id] ?: Offset(0.5f, 0.5f)
            Hotspot(
                label = opt.labelPt,
                selected = chosen == opt.id,
                dimmed = chosen != null && chosen != opt.id,
                onClick = { if (chosen == null) chosen = opt.id },
                modifier = Modifier
                    .offset(x = w * p.x - chipW / 2, y = h * p.y - 34.dp)
                    .width(chipW)
            )
        }
    }
}

@Composable
private fun Hotspot(
    label: String,
    selected: Boolean,
    dimmed: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = !dimmed,
        shape = RoundedCornerShape(18.dp),
        color = if (dimmed) NeutralOption.copy(alpha = 0.35f) else NeutralOption,
        modifier = modifier
            .heightIn(min = 68.dp)
            .then(if (selected) Modifier.border(5.dp, Color.White, RoundedCornerShape(18.dp)) else Modifier)
    ) {
        Box(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                color = OnAnswer,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}
