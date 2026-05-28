package com.novaday.app.domain.model

/**
 * Renommé en NovaAudio pour éviter le conflit avec android.provider.MediaStore.Audio
 */
data class NovaAudio(
    val id: Long = 0,
    val parentId: Long,
    val parentType: String,
    val path: String,
    val nom: String = "",
    val durationMs: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)
