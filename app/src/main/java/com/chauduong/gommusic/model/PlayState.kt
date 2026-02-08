package com.chauduong.gommusic.model

import android.graphics.Bitmap
import kotlin.time.Duration

data class PlayState(
    val image : Bitmap? = null,
    val isPlaying: Boolean=false,
    val duration: Long = 0L,
    val position: Long =0L,
    val title: String="",
    val artist: String=""
)