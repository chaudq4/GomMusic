package com.chauduong.gommusic.ext

import android.content.Context
import android.content.Intent
import com.chauduong.gommusic.MusicService


fun Context.startMusicService() {
    startService(
        Intent(this, MusicService::class.java)
    )
}