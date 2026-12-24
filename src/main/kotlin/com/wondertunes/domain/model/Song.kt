package com.wondertunes.domain.model

/** Trimmed version of the app's Song model (no Room annotations), just enough to build the excerpts. */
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
