package com.chauduong.gommusic

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import com.chauduong.gommusic.dispatcher.PlaybackDispatcher
import com.chauduong.gommusic.ext.startMusicService
import com.chauduong.gommusic.screen.MusicAppScreen
import com.chauduong.gommusic.ui.theme.ColorTheme
import com.chauduong.gommusic.ui.theme.DataConfig
import com.chauduong.gommusic.ui.theme.GomMusicTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    val TAG = "chauanh"

    companion object {
        @SuppressLint("CompositionLocalNaming")
        val LocalColorThemeConfig = compositionLocalOf {
            ColorTheme()
        }
        val LocalDataConfig = compositionLocalOf {
            DataConfig()
        }
    }

    @Inject
    lateinit var playbackDispatcher: PlaybackDispatcher
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            CompositionLocalProvider(LocalColorThemeConfig provides ColorTheme()) {
                CompositionLocalProvider(LocalDataConfig provides DataConfig()) {
                    GomMusicTheme {
                        MusicAppScreen()
                    }
                }
            }
        }
        startMusicService()
    }
}
