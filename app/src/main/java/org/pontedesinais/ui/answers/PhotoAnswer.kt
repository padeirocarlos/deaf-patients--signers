package org.pontedesinais.ui.answers

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import org.pontedesinais.R
import org.pontedesinais.session.Answer
import org.pontedesinais.ui.tapBuzz
import org.pontedesinais.ui.theme.SimGreen

/**
 * The photo answer area (FR-3, FR-11): the patient (or nurse) takes a picture, for example
 * of a medicine box. The image is a camera-app thumbnail held in memory only — never saved
 * to disk and dropped when the session ends (constitution rule 5).
 *
 * Reached as a follow-up on card_17 ("are you taking any medicine?" → "sim").
 */
@Composable
fun PhotoAnswer(
    onAnswer: (Answer) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { result -> if (result != null) bitmap = result }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        val current = bitmap
        if (current == null) {
            Button(
                onClick = {
                    tapBuzz(context)
                    launcher.launch(null)
                },
                colors = ButtonDefaults.buttonColors(containerColor = SimGreen),
                modifier = Modifier.heightIn(min = 120.dp).widthIn(min = 320.dp)
            ) {
                Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(48.dp))
                Spacer(Modifier.width(16.dp))
                Text(stringResource(R.string.take_photo), style = MaterialTheme.typography.titleLarge)
            }
        } else {
            Image(
                bitmap = current.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .heightIn(min = 180.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedButton(
                    onClick = {
                        tapBuzz(context)
                        launcher.launch(null)
                    },
                    modifier = Modifier.heightIn(min = 72.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.retake_photo), style = MaterialTheme.typography.titleLarge)
                }
                Button(
                    onClick = {
                        tapBuzz(context)
                        onAnswer(Answer.Photo(current))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SimGreen),
                    modifier = Modifier.heightIn(min = 72.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(32.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.confirm), style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
