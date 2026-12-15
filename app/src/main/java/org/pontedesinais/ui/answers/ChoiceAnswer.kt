package org.pontedesinais.ui.answers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.pontedesinais.R
import org.pontedesinais.content.Option
import org.pontedesinais.session.Answer
import org.pontedesinais.ui.tapBuzz
import org.pontedesinais.ui.theme.SimGreen

/**
 * The choice answer area (FR-3): 2 to 6 picture buttons. One per screen, no scrolling.
 * When `multiple` is true the patient may pick several and then tap the green "Pronto"
 * button; otherwise a single tap chooses and moves on.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChoiceAnswer(
    options: List<Option>,
    multiple: Boolean,
    onAnswer: (Answer) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    if (!multiple) {
        var chosen by remember(options) { mutableStateOf<String?>(null) }
        LaunchedEffect(chosen) {
            val id = chosen ?: return@LaunchedEffect
            tapBuzz(context)
            delay(260)
            onAnswer(Answer.Chosen(listOf(id)))
        }
        FlowRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            maxItemsInEachRow = 3
        ) {
            options.forEach { opt ->
                OptionTile(
                    option = opt,
                    selected = chosen == opt.id,
                    dimmed = chosen != null && chosen != opt.id,
                    onClick = { if (chosen == null) chosen = opt.id },
                    modifier = Modifier.weight(1f).height(170.dp)
                )
            }
        }
        return
    }

    // Multiple choice: toggle, then confirm.
    val selected = remember(options) { mutableStateListOf<String>() }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            maxItemsInEachRow = 3
        ) {
            options.forEach { opt ->
                OptionTile(
                    option = opt,
                    selected = opt.id in selected,
                    dimmed = false,
                    onClick = {
                        tapBuzz(context)
                        if (opt.id in selected) selected.remove(opt.id) else selected.add(opt.id)
                    },
                    modifier = Modifier.weight(1f).height(150.dp)
                )
            }
        }
        Button(
            onClick = {
                tapBuzz(context)
                onAnswer(Answer.Chosen(selected.toList()))
            },
            enabled = selected.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = SimGreen),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .heightIn(min = 72.dp)
                .widthIn(min = 240.dp)
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(10.dp))
            Text(stringResource(R.string.confirm), style = MaterialTheme.typography.titleLarge)
        }
    }
}
