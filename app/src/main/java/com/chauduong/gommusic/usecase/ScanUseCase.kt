package com.chauduong.gommusic.usecase

import com.chauduong.gommusic.data.DataRepository
import javax.inject.Inject


class ScanUseCase @Inject constructor(
    private val dataRepository: DataRepository
) {
    operator fun invoke() {
        dataRepository.queryDatabase()
    }
}