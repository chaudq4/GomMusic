package com.chauduong.gommusic.dispatcher

import com.chauduong.gommusic.model.AudioFile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioDispatcherBase @Inject constructor() : BaseDataDispatcher<Pair<Long, List<AudioFile>>>()