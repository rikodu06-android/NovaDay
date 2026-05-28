package com.novaday.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Item d'une liste à cocher attaché à une note.
 */
@Entity(tableName = "liste_choix_items")
data class ListeChoixItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val parentId: Long,
    val parentType: String,   // "PROJET" | "OBJECTIF" | "TACHE"
    val libelle: String,
    val coche: Boolean = false,
    val ordre: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)