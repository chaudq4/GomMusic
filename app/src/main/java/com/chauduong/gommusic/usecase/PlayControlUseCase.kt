package com.chauduong.gommusic.usecase

import android.content.Context
import android.content.Intent
import com.chauduong.gommusic.effect.ControllerEffect
import com.chauduong.gommusic.model.AudioFile
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class PlayControlUseCase @Inject constructor(@ApplicationContext val context: Context) {

    @Inject
    lateinit var controllerEffect: ControllerEffect

    companion object {
        const val ACTION_PLAY = "ACTION_PLAY"
        const val ACTION_NEXT = "ACTION_NEXT"
        const val ACTION_PREVIOUS = "ACTION_PREVIOUS"
        const val COMPONENT_AUDIO_FILE = "COMPONENT_AUDIO_FILE"
    }

    suspend fun playAudioFile(audioFile: AudioFile) {
        controllerEffect.emitEffect(ActionPlayControl.Play(audioFile))
    }

    suspend fun sendAction(action: ActionPlayControl) {
        controllerEffect.emitEffect(action)
    }


    sealed class ActionPlayControl() {
        class Play(val audioFile: AudioFile) : ActionPlayControl()
        class Pause : ActionPlayControl()
        class Next : ActionPlayControl()
        class Previous : ActionPlayControl()
        class Resume: ActionPlayControl()
        class Seek(val position: Long): ActionPlayControl()
    }

}