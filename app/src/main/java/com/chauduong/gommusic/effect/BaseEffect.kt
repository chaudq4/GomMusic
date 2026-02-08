package com.chauduong.gommusic.effect

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject

open class BaseEffect<E> @Inject constructor() {
    private val _effectFlow: MutableSharedFlow<E?> = MutableSharedFlow()
    val effectFlow: SharedFlow<E?>
        get() = _effectFlow

    suspend fun emitEffect(list: E) {
        _effectFlow.emit(list)
    }
}