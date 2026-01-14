package com.example.appmusic.model
import com.example.appmusic.data.local.SongEntity

data class Song(
    val id: String = "",              // dùng cho Firebase sau này
    val title: String,
    val artist: String,
    val duration: Long,

    // OFFLINE
    val localPath: String? = null,

    // ONLINE (Firebase)
    val audioUrl: String? = null,
    val uploadedBy: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

fun SongEntity.toSong(): Song =
    Song(
        title = title,
        artist = artist,
        duration = duration,
        localPath = localPath
    )

fun Song.toEntity(): SongEntity =
    SongEntity(
        localPath = localPath ?: "",
        title = title,
        artist = artist,
        duration = duration
    )
