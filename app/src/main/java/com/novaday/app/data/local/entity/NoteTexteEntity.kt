package com.novaday.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Note textuelle libre attachée à une note parente.
 */
@Entity(tableName = "notes_texte")
data class NoteTexteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val parentId: Long,
    val parentType: String,
    val contenu: String,
    val createdAt: Long = System.currentTimeMillis()
)