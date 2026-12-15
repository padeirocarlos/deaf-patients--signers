package org.pontedesinais.ui.answers

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.pontedesinais.R
import org.pontedesinais.content.Option
import org.pontedesinais.session.Answer
import org.pontedesinais.ui.tapBuzz

/**
 * The time answer area (FR-3): first pick a unit (hours, days, weeks, months) by picture,
 * then enter a number on the keypad. Saved as a number and a unit.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TimeAnswer(
    units: List<Option>,
    onAnswer: (Answer) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var unitId by remember(units) { mutableStateOf<String?>(null) }

    if (unitId == null) {
        FlowRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            maxItemsInEachRow = 2
        ) {
            units.forEach { opt ->
                OptionTile(
                    option = opt,
                    selected = false,
                    dimmed = false,
                    onClick = {
                        tapBuzz(context)
                        unitId = opt.id
                    },
                    modifier = Modifier.weight(1f).height(150.dp)
                )
            }
        }
    } else {
        val unit = units.first { it.id == unitId }
        Column(
            modifier = modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(unit.labelPt, style = MaterialTheme.typography.headlineMedium)
            NumberPad(
                onConfirm = { onAnswer(Answer.Timed(it, unitId!!)) },
                maxDigits = 3
            )
            TextButton(onClick = { unitId = null }, modifier = Modifier.heightIn(min = 56.dp)) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null)
                Text(
                    "  " + stringResource(R.string.change_unit),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}
