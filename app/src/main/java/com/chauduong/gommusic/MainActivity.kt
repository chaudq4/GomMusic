package com.chauduong.gommusic

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.coroutineScope
import com.chauduong.gommusic.dispatcher.PlaybackDispatcher
import com.chauduong.gommusic.ext.startMusicService
import com.chauduong.gommusic.screen.MusicAppScreen
import com.chauduong.gommusic.screen.PlaybackScreen
import com.chauduong.gommusic.ui.theme.GomMusicTheme
import com.chauduong.gommusic.viewmodel.PlaybackViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    val TAG = "chauanh"

    @Inject
    lateinit var playbackDispatcher: PlaybackDispatcher
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContent {
            GomMusicTheme {
                MusicAppScreen()
            }
        }
        startMusicService()
    }
}
