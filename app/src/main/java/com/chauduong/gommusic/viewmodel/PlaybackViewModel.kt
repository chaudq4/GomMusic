package com.chauduong.gommusic.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chauduong.gommusic.dispatcher.AudioDispatcherBase
import com.chauduong.gommusic.dispatcher.PlaybackDispatcher
import com.chauduong.gommusic.model.AudioFile
import com.chauduong.gommusic.usecase.PlayControlUseCase
import com.chauduong.gommusic.usecase.ScanUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaybackViewModel @Inject constructor() : ViewModel() {
    @Inject
    lateinit var audioDispatcher: AudioDispatcherBase
    @Inject
    lateinit var playbackDispatcher: PlaybackDispatcher

    @Inject
    lateinit var scanUseCase: ScanUseCase

    @Inject
    lateinit var playControlUseCase: PlayControlUseCase

    var listData: StateFlow<List<AudioFile>?> = MutableStateFlow(emptyList())
    fun scanData() {
        scanUseCase.invoke()
    }

    fun playAudioFile(audioFile: AudioFile) {
        viewModelScope.launch {
            playControlUseCase.playAudioFile(audioFile)
        }
    }
    fun seekPosition(position:Long){
        viewModelScope.launch {
            playControlUseCase.sendAction(PlayControlUseCase.ActionPlayControl.Seek(position))
        }
    }
    fun resume(){
        viewModelScope.launch {
            playControlUseCase.sendAction(PlayControlUseCase.ActionPlayControl.Resume())
        }
    }

    fun next() {

    }

    fun previous() {
    }


}