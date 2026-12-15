package org.pontedesinais.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SignLanguage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import org.pontedesinais.R
import org.pontedesinais.ui.theme.BrandTeal

/**
 * Plays one card's sign-language video, filling its box, and starts by itself (FR-4, AC-2).
 * [replayKey] restarts playback from the start whenever it changes — that is how the fixed
 * Replay button works (AC-4), without this composable needing to know about the button.
 *
 * Until a Deaf signer's video has been recorded for a card (see content/recording-guide.md),
 * the file is absent and we show a calm placeholder. We never substitute an avatar or any
 * AI-generated signing (constitution rule 2).
 */
@Composable
fun SignVideo(
    videoAssetPath: String,  // e.g. "videos/card_01.mp4"
    replayKey: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exists = remember(videoAssetPath) { assetExists(context, videoAssetPath) }

    if (!exists) {
        VideoPlaceholder(modifier)
        return
    }

    val player = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri("asset:///$videoAssetPath"))
            repeatMode = Player.REPEAT_MODE_OFF
            playWhenReady = true
            prepare()
        }
    }

    // Replay: restart from the beginning whenever the key changes.
    LaunchedEffect(replayKey) {
        player.seekTo(0)
        player.playWhenReady = true
    }

    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    AndroidView(
        modifier = modifier.clip(RoundedCornerShape(20.dp)),
        factory = { ctx ->
            PlayerView(ctx).apply {
                useController = false          // the patient uses our big Replay button only
                setPlayer(player)
                setKeepContentOnPlayerReset(true)
            }
        }
    )
}

@Composable
private fun VideoPlaceholder(modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(BrandTeal),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.SignLanguage,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(96.dp)
            )
            Text(
                text = stringResource(R.string.video_placeholder),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Text(
                text = stringResource(R.string.video_pending),
                color = Color.White.copy(alpha = 0.8f),
                style = MaterialTheme.typography.labelLarge,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** True if a video file is bundled in assets for this card. */
private fun assetExists(context: android.content.Context, assetPath: String): Boolean {
    val slash = assetPath.lastIndexOf('/')
    val dir = if (slash >= 0) assetPath.substring(0, slash) else ""
    val name = if (slash >= 0) assetPath.substring(slash + 1) else assetPath
    return try {
        context.assets.list(dir)?.contains(name) == true
    } catch (e: Exception) {
        false
    }
}
