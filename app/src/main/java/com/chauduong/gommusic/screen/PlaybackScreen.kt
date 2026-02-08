package com.chauduong.gommusic.screen

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.chauduong.gommusic.model.AudioFile
import com.chauduong.gommusic.model.PlayState
import com.chauduong.gommusic.viewmodel.PlaybackViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PlaybackScreen() {
    val playbackViewModel = hiltViewModel<PlaybackViewModel>()
    val listAudio = remember {
        mutableStateListOf<AudioFile>()
    }

    LaunchedEffect(Unit) {

        playbackViewModel.scanData()
        playbackViewModel.audioDispatcher.stateFlow.collectLatest { it ->
            listAudio.clear()
            it?.second?.let { elements -> listAudio.addAll(elements) }
        }
    }

    Box(Modifier.fillMaxSize()) {

        LazyColumn(Modifier
            .padding(bottom = 100.dp)
            .fillMaxSize()) {
            items(listAudio) {
                Row(
                    Modifier
                        .padding(20.dp)
                        .clickable {
                            playbackViewModel.playAudioFile(it)
                        }) {
                    Text(text = it.name)
                }
            }
        }
    }


}