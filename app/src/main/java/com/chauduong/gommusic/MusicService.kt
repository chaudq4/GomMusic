package com.chauduong.gommusic

import android.app.PendingIntent
import android.app.Service
import android.content.ComponentName
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.util.Log
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaController
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import androidx.media3.session.SessionToken
import com.chauduong.gommusic.data.DataRepository
import com.chauduong.gommusic.dispatcher.PlaybackDispatcher
import com.chauduong.gommusic.effect.ControllerEffect
import com.chauduong.gommusic.model.PlayState
import com.chauduong.gommusic.usecase.PlayControlUseCase
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject


@AndroidEntryPoint()
class MusicService : Service() {

    @Inject
    lateinit var dataRepository: DataRepository

    @Inject
    lateinit var exoPlayer: ExoPlayer

    @Inject
    lateinit var controllerEffect: ControllerEffect

    @Inject
    lateinit var playbackDispatcher: PlaybackDispatcher


    var controller: ListenableFuture<MediaController>? = null

    private lateinit var mediaSession: MediaSession
    val scope = CoroutineScope(Job())

    val playerListener = object : Player.Listener {
        override fun onPositionDiscontinuity(
            oldPosition: Player.PositionInfo,
            newPosition: Player.PositionInfo,
            reason: Int
        ) {
            scope.launch(Dispatchers.Main) {
                playbackDispatcher.updateData {
                    it?.copy(
                        position = newPosition.positionMs,
                    ) ?: PlayState(
                        isPlaying = false,
                        title = "",
                        duration = 0L,
                        position = 0L,
                        artist = ""
                    )
                }
            }
            super.onPositionDiscontinuity(oldPosition, newPosition, reason)

        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_IDLE -> {
                    // Chưa load
                }

                Player.STATE_BUFFERING -> {
                    // Đang buffer
                }

                Player.STATE_READY -> {
                    // Sẵn sàng play
                }

                Player.STATE_ENDED -> {
                    // Hết bài
                }
            }
            Log.i("chauanh", "onPlaybackStateChanged: $playbackState")
            super.onPlaybackStateChanged(playbackState)
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            scope.launch(Dispatchers.Main) {
                playbackDispatcher.updateData {
                    it?.copy(isPlaying = isPlaying)
                        ?: PlayState(
                            isPlaying = false,
                            title = "",
                            duration = 0L,
                            position = 0L,
                            artist = ""
                        )
                }
            }
            super.onIsPlayingChanged(isPlaying)
        }

        override fun onPlayerError(error: PlaybackException) {
            Log.e("chauanh", "Error: ${error.message}", error)
        }

        @OptIn(UnstableApi::class)
        override fun onMediaMetadataChanged(mediaMetadata: MediaMetadata) {
            scope.launch(Dispatchers.Main) {
                playbackDispatcher.updateData {
                    it?.copy(
                        image = mediaMetadata.getArtworkBitmap(),
                        title = mediaMetadata.title.toString(),
                        artist = mediaMetadata.artist.toString(),
                        duration = mediaMetadata.durationMs ?: it.duration,
                    )
                        ?: PlayState(
                            isPlaying = false,
                            title = "",
                            duration = 0L,
                            position = 0L,
                            artist = ""
                        )
                }
            }
            Log.i("chauanh", "onMediaMetadataChanged: $mediaMetadata")
            super.onMediaMetadataChanged(mediaMetadata)
        }
    }
    fun MediaMetadata.getArtworkBitmap(): Bitmap? {
        return when {
            artworkData != null -> BitmapFactory.decodeByteArray(
                artworkData!!,
                0,
                artworkData!!.size
            )
            else -> null
        }
    }
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        observerAction()
        controller = MediaController.Builder(
            this,
            SessionToken(this, ComponentName(this, MusicService::class.java))
        ).buildAsync()
        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setSessionActivity(
                PendingIntent.getActivity(
                    this,
                    0,
                    Intent(this, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )
            .build()
        exoPlayer.addListener(playerListener)
        observerPosition()

    }

    private fun observerPosition() {
        scope.launch {
            while (true) {
                delay(500)
                withContext(Dispatchers.Main) {
                    playbackDispatcher.updateData {
                        it?.copy(
                            position = exoPlayer.currentPosition,
                        ) ?: PlayState(
                            isPlaying = false,
                            title = "",
                            duration = 0L,
                            position = 0L,
                            artist = ""
                        )
                    }
                }
            }
        }
    }

    @OptIn(UnstableApi::class)
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun observerAction() {
        scope.launch {
            controllerEffect.effectFlow.collectLatest {
                it?.let {
                    when (it) {
                        is PlayControlUseCase.ActionPlayControl.Play -> {
                            val audioFile = it.audioFile
                            audioFile.let {
                                val metaData =
                                    MediaMetadata.Builder().setDurationMs(audioFile.duration)
                                        .setTitle(audioFile.name).setArtist(audioFile.artist)
                                        .build()

                                withContext(Dispatchers.Main) {
                                    val mediaItem = MediaItem.Builder().setUri(audioFile.uri)
                                        .setMediaMetadata(metaData).build()
                                    exoPlayer.stop()
                                    exoPlayer.setMediaItem(mediaItem)
                                    exoPlayer.prepare()
                                    exoPlayer.play()
                                }

                            }
                        }

                        is PlayControlUseCase.ActionPlayControl.Seek -> {
                            withContext(Dispatchers.Main) {
                                exoPlayer.seekTo(it.position)
                            }
                        }

                        is PlayControlUseCase.ActionPlayControl.Resume -> {
                            withContext(Dispatchers.Main) {
                                if (exoPlayer.isPlaying) {
                                    exoPlayer.pause()
                                } else {
                                    exoPlayer.play()
                                }
                            }
                        }

                        is PlayControlUseCase.ActionPlayControl.Previous -> {
                            withContext(Dispatchers.Main) {
                                exoPlayer.seekToPreviousMediaItem()
                            }
                        }

                        is PlayControlUseCase.ActionPlayControl.Next -> {
                            withContext(Dispatchers.Main) {
                                exoPlayer.seekToNextMediaItem()
                            }
                        }

                        else -> {}
                    }
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        mediaSession.release()
        exoPlayer.release()
        super.onDestroy()
    }
}