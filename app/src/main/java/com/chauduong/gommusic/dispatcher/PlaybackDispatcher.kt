package com.chauduong.gommusic.dispatcher

import com.chauduong.gommusic.model.PlayState
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaybackDispatcher @Inject constructor() : BaseDataDispatcher<PlayState>() {
}