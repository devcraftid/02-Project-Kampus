package com.musicverse.app.presentation.player

import android.content.ComponentName
import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.musicverse.app.domain.repository.SongDto
import com.musicverse.app.presentation.player.service.MusicService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioPlayerManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private var mediaController: MediaController? = null

    private val _currentSong = MutableStateFlow<SongDto?>(null)
    val currentSong: StateFlow<SongDto?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _progress = MutableStateFlow(0f)
    val progress: StateFlow<Float> = _progress.asStateFlow()

    private val _duration = MutableStateFlow(0f)
    val duration: StateFlow<Float> = _duration.asStateFlow()

    // Playlist Queue
    private var playlist: List<SongDto> = emptyList()
    private var currentPlaylistIndex: Int = -1

    private var progressJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    init {
        initializeController()
    }

    private fun initializeController() {
        val sessionToken = SessionToken(context, ComponentName(context, MusicService::class.java))
        val controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()
        
        controllerFuture.addListener(
            {
                mediaController = controllerFuture.get()
                mediaController?.addListener(object : Player.Listener {
                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        _isPlaying.value = isPlaying
                        if (isPlaying) {
                            startProgressUpdate()
                        } else {
                            stopProgressUpdate()
                        }
                    }

                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                        super.onMediaItemTransition(mediaItem, reason)
                        // If ExoPlayer transitions to next item automatically
                        val index = mediaController?.currentMediaItemIndex ?: -1
                        if (index in playlist.indices && index != currentPlaylistIndex) {
                            currentPlaylistIndex = index
                            _currentSong.value = playlist[index]
                        }
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_READY) {
                            _duration.value = mediaController?.duration?.toFloat()?.coerceAtLeast(0f) ?: 0f
                        }
                    }
                })
            },
            MoreExecutors.directExecutor()
        )
    }

    fun playPlaylist(songs: List<SongDto>, startIndex: Int = 0) {
        if (songs.isEmpty() || startIndex !in songs.indices) return
        
        playlist = songs
        currentPlaylistIndex = startIndex
        _currentSong.value = songs[startIndex]

        val mediaItems = songs.map { song ->
            MediaItem.Builder()
                .setMediaId(song.id)
                .setUri(song.audio_url)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(song.title)
                        .setArtist("Unknown Artist") // Should map real artist
                        .setArtworkUri(android.net.Uri.parse(song.cover_url ?: ""))
                        .build()
                )
                .build()
        }

        mediaController?.let {
            it.setMediaItems(mediaItems, startIndex, 0)
            it.prepare()
            it.play()
        }
    }

    fun playSong(song: SongDto) {
        // If we want to just play one song, we make a single item playlist
        playPlaylist(listOf(song), 0)
    }

    fun pause() {
        mediaController?.pause()
    }

    fun resume() {
        mediaController?.play()
    }

    fun skipNext() {
        if (playlist.isNotEmpty() && mediaController?.hasNextMediaItem() == true) {
            mediaController?.seekToNextMediaItem()
        } else if (playlist.isNotEmpty()) {
            // Loop back to start if at end
            mediaController?.seekTo(0, 0)
        }
    }

    fun skipPrevious() {
        if (playlist.isNotEmpty() && mediaController?.hasPreviousMediaItem() == true) {
            mediaController?.seekToPreviousMediaItem()
        }
    }

    fun seekTo(position: Int) {
        mediaController?.seekTo(position.toLong())
        _progress.value = position.toFloat()
    }

    private fun startProgressUpdate() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                mediaController?.let {
                    if (it.isPlaying) {
                        _progress.value = it.currentPosition.toFloat().coerceAtLeast(0f)
                    }
                }
                delay(500)
            }
        }
    }

    private fun stopProgressUpdate() {
        progressJob?.cancel()
    }

    fun release() {
        mediaController?.release()
        stopProgressUpdate()
    }
}
