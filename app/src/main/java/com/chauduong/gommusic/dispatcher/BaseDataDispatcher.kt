package com.chauduong.gommusic.dispatcher

import android.provider.SyncStateContract.Helpers.update
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

open class BaseDataDispatcher<E> @Inject constructor() {
    private val _stateFlow: MutableStateFlow<E?> = MutableStateFlow(null)
    val stateFlow: StateFlow<E?>
        get() = _stateFlow

    suspend fun dispatchDataList(list: E) {
        _stateFlow.emit(list)
    }

    suspend fun updateData(update: (E?) -> E) {
        _stateFlow.emit(value = update(_stateFlow.value))
    }
}