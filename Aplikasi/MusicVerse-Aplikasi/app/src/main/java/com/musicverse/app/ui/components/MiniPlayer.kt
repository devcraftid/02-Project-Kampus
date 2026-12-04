package com.musicverse.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.musicverse.app.presentation.player.AudioPlayerManager

@Composable
fun MiniPlayer(
    audioPlayerManager: AudioPlayerManager,
    onNavigateToPlayer: () -> Unit
) {
    val currentSong by audioPlayerManager.currentSong.collectAsState()
    val isPlaying by audioPlayerManager.isPlaying.collectAsState()
    val progress by audioPlayerManager.progress.collectAsState()
    val duration by audioPlayerManager.duration.collectAsState()

    if (currentSong == null) return

    val BgCard2 = Color(0xFF1A1A22)
    val SpotifyGreen = Color(0xFF1DB954)
    val TextPrim = Color(0xFFFFFFFF)
    val TextSec = Color(0xFF8A8A9A)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(BgCard2)
            .clickable { onNavigateToPlayer() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = currentSong?.cover_url,
                contentDescription = "Cover",
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(4.dp)),
                contentScale = ContentScale.Crop
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = currentSong?.title ?: "Unknown",
                    color = TextPrim,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Unknown Artist",
                    color = TextSec,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            IconButton(onClick = { 
                if (isPlaying) audioPlayerManager.pause() else audioPlayerManager.resume() 
            }) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = "Play/Pause",
                    tint = TextPrim
                )
            }
            
            IconButton(onClick = { audioPlayerManager.skipNext() }) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Next",
                    tint = TextPrim
                )
            }
        }

        // Progress bar at the bottom of the MiniPlayer
        val progressFraction = if (duration > 0f) progress / duration else 0f
        LinearProgressIndicator(
            progress = { progressFraction },
            modifier = Modifier.fillMaxWidth().height(2.dp),
            color = SpotifyGreen,
            trackColor = Color.Transparent,
        )
    }
}
