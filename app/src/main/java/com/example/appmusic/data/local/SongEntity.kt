package com.example.appmusic.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class SongEntity(
    @PrimaryKey
    val localPath: String,   // path local là unique
    val title: String,
    val artist: String,
    val duration: Long
)
