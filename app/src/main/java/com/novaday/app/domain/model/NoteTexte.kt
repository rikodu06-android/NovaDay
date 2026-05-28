package com.novaday.app.domain.model

data class NoteTexte(
    val id: Long = 0,
    val parentId: Long,
    val parentType: String,
    val contenu: String,
    val createdAt: Long = System.currentTimeMillis()
)