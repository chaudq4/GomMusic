package com.chauduong.gommusic.effect

import com.chauduong.gommusic.usecase.PlayControlUseCase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ControllerEffect @Inject constructor() : BaseEffect<PlayControlUseCase.ActionPlayControl>()