package org.pontedesinais.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.VideoCall
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.pontedesinais.R
import org.pontedesinais.ui.theme.BrandTeal

/**
 * The start screen the nurse sees (US-1). One big tap starts a video session.
 * A second button opens the live interpreter (spec 002), which is a separate feature.
 *
 * Staff leave kiosk mode here, by long-pressing the title and confirming — a quiet gesture
 * a patient would not find, so the tablet stays locked to the app (NFR-5).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onStartCards: () -> Unit,
    onStartInterpreter: () -> Unit,
    onExitKiosk: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showExit by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxSize().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.home_tagline),
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            color = BrandTeal,
            modifier = Modifier.combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onLongClick = { showExit = true },
                onClick = {}
            )
        )
        Spacer(Modifier.size(48.dp))

        Button(
            onClick = onStartCards,
            colors = ButtonDefaults.buttonColors(containerColor = BrandTeal, contentColor = Color.White),
            modifier = Modifier.heightIn(min = 120.dp).widthIn(min = 460.dp)
        ) {
            Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(48.dp))
            Spacer(Modifier.size(16.dp))
            Text(
                stringResource(R.string.home_start_cards),
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.size(24.dp))

        Row {
            OutlinedButton(
                onClick = onStartInterpreter,
                modifier = Modifier.heightIn(min = 80.dp).widthIn(min = 300.dp)
            ) {
                Icon(Icons.Rounded.VideoCall, contentDescription = null, modifier = Modifier.size(32.dp))
                Spacer(Modifier.size(12.dp))
                Text(
                    stringResource(R.string.home_start_interpreter),
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }
    }

    if (showExit) {
        AlertDialog(
            onDismissRequest = { showExit = false },
            title = { Text(stringResource(R.string.kiosk_exit_title)) },
            text = { Text(stringResource(R.string.kiosk_exit_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showExit = false
                    onExitKiosk()
                }) {
                    Text(stringResource(R.string.kiosk_exit_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExit = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
