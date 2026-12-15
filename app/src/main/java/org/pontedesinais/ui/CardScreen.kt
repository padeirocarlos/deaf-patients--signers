package org.pontedesinais.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.pontedesinais.R
import org.pontedesinais.content.Card
import org.pontedesinais.content.CardType
import org.pontedesinais.content.Option
import org.pontedesinais.session.Answer
import org.pontedesinais.ui.answers.BodyMapAnswer
import org.pontedesinais.ui.answers.ChoiceAnswer
import org.pontedesinais.ui.answers.InstructionAnswer
import org.pontedesinais.ui.answers.NumberPad
import org.pontedesinais.ui.answers.PhotoAnswer
import org.pontedesinais.ui.answers.ScaleAnswer
import org.pontedesinais.ui.answers.TimeAnswer
import org.pontedesinais.ui.answers.YesNoAnswer
import org.pontedesinais.ui.theme.BrandTeal

/** What the answer area should draw: the type to show, its options, and multi-select. */
data class AnswerSpec(
    val type: CardType,
    val options: List<Option>,
    val multiple: Boolean
)

/**
 * One question on one full screen (constitution section 3): no scrolling, no time limit.
 * The sign-language video plays by itself with the Portuguese subtitle under it (AC-2),
 * and the Replay button is always in the same place (FR-4, AC-4).
 *
 * The answer area is drawn from [spec], which is the card's own question or, during a
 * follow-up, the follow-up's question (FR-6).
 */
@Composable
fun CardScreen(
    card: Card,
    spec: AnswerSpec,
    subtitle: String,
    canGoBack: Boolean,
    onAnswer: (Answer) -> Unit,
    onAdvance: () -> Unit,
    onBack: () -> Unit,
    onInterpreter: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Changing this number replays the video from the start (see SignVideo).
    var replayKey by remember(card.id, spec.type) { mutableIntStateOf(0) }

    Column(modifier = modifier.fillMaxSize().padding(20.dp)) {

        NurseBar(canGoBack = canGoBack, onBack = onBack, onInterpreter = onInterpreter, onFinish = onFinish)

        Spacer(Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Left: the sign-language video, its subtitle, and the fixed Replay button.
            Column(
                modifier = Modifier.weight(1f).fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                SignVideo(
                    videoAssetPath = card.video,
                    replayKey = replayKey,
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                if (subtitle.isNotBlank()) {
                    // A subtitle only; the screen works without reading it.
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                }
                ReplayButton(onClick = { replayKey++ })
            }

            // Right: the answer area, drawn from the card's (or follow-up's) type.
            Box(
                modifier = Modifier.weight(1f).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                AnswerArea(card = card, spec = spec, onAnswer = onAnswer, onAdvance = onAdvance)
            }
        }
    }
}

@Composable
private fun AnswerArea(
    card: Card,
    spec: AnswerSpec,
    onAnswer: (Answer) -> Unit,
    onAdvance: () -> Unit
) {
    when (spec.type) {
        CardType.YES_NO -> YesNoAnswer(spec.options, onAnswer, Modifier.fillMaxWidth())
        CardType.CHOICE -> ChoiceAnswer(spec.options, spec.multiple, onAnswer, Modifier.fillMaxWidth())
        CardType.SCALE -> ScaleAnswer(spec.options, onAnswer, Modifier.fillMaxWidth())
        CardType.BODY_MAP -> BodyMapAnswer(spec.options, onAnswer, Modifier.fillMaxSize())
        CardType.TIME -> TimeAnswer(spec.options, onAnswer, Modifier.fillMaxWidth())
        CardType.NUMBER -> NumberPad(onConfirm = { onAnswer(Answer.Numeric(it)) })
        CardType.PHOTO -> PhotoAnswer(onAnswer, Modifier.fillMaxWidth())
        CardType.INSTRUCTION -> InstructionAnswer(card, onAdvance, Modifier.fillMaxWidth())
    }
}

@Composable
private fun ReplayButton(onClick: () -> Unit) {
    // Big, in a fixed place under the video. The patient can always watch again (AC-4).
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.heightIn(min = 72.dp).widthIn(min = 240.dp)
    ) {
        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(32.dp))
        Spacer(Modifier.size(10.dp))
        Text(stringResource(R.string.replay), style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun NurseBar(
    canGoBack: Boolean,
    onBack: () -> Unit,
    onInterpreter: () -> Unit,
    onFinish: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TextButton(onClick = onBack, enabled = canGoBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.back), style = MaterialTheme.typography.labelLarge)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onInterpreter) {
                Icon(Icons.Rounded.VideoCall, contentDescription = null)
                Spacer(Modifier.size(8.dp))
                Text(stringResource(R.string.interpreter), style = MaterialTheme.typography.labelLarge)
            }
            Button(
                onClick = onFinish,
                colors = ButtonDefaults.buttonColors(containerColor = BrandTeal, contentColor = Color.White)
            ) {
                Text(stringResource(R.string.finish), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
