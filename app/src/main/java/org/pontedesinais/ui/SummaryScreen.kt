package org.pontedesinais.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.pontedesinais.R
import org.pontedesinais.content.FlagLevel
import org.pontedesinais.rules.RaisedFlag
import org.pontedesinais.rules.SummaryRow
import org.pontedesinais.ui.theme.BrandTeal
import org.pontedesinais.ui.theme.Ink
import org.pontedesinais.ui.theme.InkSoft
import org.pontedesinais.ui.theme.UrgentRed
import org.pontedesinais.ui.theme.WarningAmber

/**
 * The nurse's summary (US-5, AC-5, FR-8, FR-9). It shows every answer as a short
 * Portuguese label, in card order, on one screen, with flags above: urgent flags in red
 * at the very top (AC-7), warnings in yellow (AC-6).
 *
 * This is a nurse screen, so it uses plain Portuguese and may scroll.
 */
@Composable
fun SummaryScreen(
    rows: List<SummaryRow>,
    flags: List<RaisedFlag>,
    onEnd: () -> Unit,
    onInterpreter: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().padding(24.dp)) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                stringResource(R.string.summary_title),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = BrandTeal
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onInterpreter, modifier = Modifier.heightIn(min = 64.dp)) {
                    Icon(Icons.Rounded.VideoCall, contentDescription = null)
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(R.string.interpreter), style = MaterialTheme.typography.labelLarge)
                }
                Button(
                    onClick = onEnd,
                    colors = ButtonDefaults.buttonColors(containerColor = BrandTeal, contentColor = Color.White),
                    modifier = Modifier.heightIn(min = 64.dp)
                ) {
                    Text(stringResource(R.string.end_session), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        Spacer(Modifier.size(16.dp))

        // Flags first: urgent (red) at the very top, then warnings (yellow).
        flags.forEach { flag ->
            FlagBanner(flag)
            Spacer(Modifier.size(10.dp))
        }

        if (flags.isNotEmpty()) {
            Spacer(Modifier.size(6.dp))
            HorizontalDivider()
            Spacer(Modifier.size(10.dp))
        }

        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(rows) { row ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Text(
                        text = row.label,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Ink,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = row.value,
                        style = MaterialTheme.typography.bodyLarge,
                        color = InkSoft,
                        modifier = Modifier.weight(1f)
                    )
                }
                HorizontalDivider(color = Color(0x11000000))
            }
        }
    }
}

@Composable
private fun FlagBanner(flag: RaisedFlag) {
    val urgent = flag.level == FlagLevel.URGENT
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (urgent) UrgentRed else WarningAmber,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (urgent) Icons.Rounded.PriorityHigh else Icons.Rounded.Warning,
                contentDescription = null,
                tint = if (urgent) Color.White else Ink,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.size(14.dp))
            Text(
                text = flag.textPt,
                style = MaterialTheme.typography.titleLarge,
                color = if (urgent) Color.White else Ink
            )
        }
    }
}
