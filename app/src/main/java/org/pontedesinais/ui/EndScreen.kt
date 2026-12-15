package org.pontedesinais.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.pontedesinais.R
import org.pontedesinais.ui.theme.InkSoft
import org.pontedesinais.ui.theme.SimGreen

/**
 * Shown after "Terminar e apagar". The full nurse summary (US-5) arrives in Phase 4;
 * this confirms that the session is over and every answer has been wiped from memory
 * (constitution rule 5, FR-11).
 */
@Composable
fun EndScreen(onReturnHome: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = SimGreen,
            modifier = Modifier.size(96.dp)
        )
        Spacer(Modifier.size(20.dp))
        Text(
            stringResource(R.string.end_done),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(8.dp))
        Text(
            stringResource(R.string.end_cleared),
            style = MaterialTheme.typography.bodyLarge,
            color = InkSoft,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(36.dp))
        Button(
            onClick = onReturnHome,
            modifier = Modifier.heightIn(min = 80.dp).widthIn(min = 260.dp)
        ) {
            Text(stringResource(R.string.home_return), style = MaterialTheme.typography.titleLarge)
        }
    }
}
