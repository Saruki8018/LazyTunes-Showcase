package com.wondertunes.domain.model

/** Bản rút gọn của model Song trong app (không gồm annotation Room), đủ để build phần code trích. */
data class Song(
    val id: String,
    val filePath: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val bitrate: Int,
    val format: String,
    val fileSize: Long,
    val coverArtPath: String?,
    val year: Int?,
    val trackNumber: Int?,
    val genre: String?,
    val lyrics: String?,
)
