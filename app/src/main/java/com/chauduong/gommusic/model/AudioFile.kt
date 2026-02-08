package com.chauduong.gommusic.model

import android.net.Uri
import android.os.Parcel
import android.os.Parcelable

data class AudioFile(
    val id: Long,
    val uri: Uri,
    val name: String,
    val artist: String?,
    val album: String?,
    val duration: Long,
    val isMusic: Int
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readLong(),
        parcel.readParcelable(Uri::class.java.classLoader)!!,
        parcel.readString()!!,
        parcel.readString(),
        parcel.readString(),
        parcel.readLong(),
        parcel.readInt()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeLong(id)
        parcel.writeParcelable(uri, flags)
        parcel.writeString(name)
        parcel.writeString(artist)
        parcel.writeString(album)
        parcel.writeLong(duration)
        parcel.writeInt(isMusic)
    }

    override fun describeContents() = 0

    companion object CREATOR : Parcelable.Creator<AudioFile> {
        override fun createFromParcel(parcel: Parcel) = AudioFile(parcel)
        override fun newArray(size: Int) = arrayOfNulls<AudioFile>(size)
    }
}