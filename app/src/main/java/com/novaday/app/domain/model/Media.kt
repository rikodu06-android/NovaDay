package com.novaday.app.domain.model

enum class MediaType { PHOTO, FICHIER }

data class Media(
    val id: Long = 0,
    val parentId: Long,
    val parentType: String,
    val type: MediaType,
    val path: String,
    val nom: String = "",
    val createdAt: Long = System.currentTimeMillis()
)