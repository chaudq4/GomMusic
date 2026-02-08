package com.chauduong.gommusic.data

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.chauduong.gommusic.dispatcher.AudioDispatcherBase
import com.chauduong.gommusic.model.AudioFile
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject


class DataRepository @Inject constructor(@ApplicationContext val context: Context) {

    @Inject
    lateinit var audioDispatcher: AudioDispatcherBase
    var job: Job? = null
    val scope = CoroutineScope(Dispatchers.IO)

    fun queryDatabase() {
        job?.cancel()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.IS_MUSIC,
            MediaStore.Audio.Media.DATA // deprecated but still usable pre-Q
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} == 1"

        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val audioList = mutableListOf<AudioFile>()

            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val isMusicCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.IS_MUSIC)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val uri = ContentUris.withAppendedId(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    id
                )

                val item = AudioFile(
                    id = id,
                    uri = uri,
                    name = cursor.getString(nameCol),
                    artist = cursor.getString(artistCol),
                    album = cursor.getString(albumCol),
                    duration = cursor.getLong(durationCol),
                    isMusic = cursor.getInt(isMusicCol)
                )
                audioList.add(item)
            }
            job = scope.launch {
                val result = Pair(System.currentTimeMillis(), audioList)
                audioDispatcher.dispatchDataList(result)
            }
        }

    }
}