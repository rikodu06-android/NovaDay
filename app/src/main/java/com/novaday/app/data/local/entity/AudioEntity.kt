package com.novaday.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Enregistrement audio attaché à un Projet, Objectif ou Tâche.
 *
 * @param parentId   ID du parent
 * @param parentType "PROJET" | "OBJECTIF" | "TACHE"
 * @param path       Chemin absolu dans le stockage privé de l'app
 * @param nom        Nom affiché (ex : "Mémo 1")
 * @param durationMs Durée en millisecondes
 */
@Entity(tableName = "audios")
data class AudioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val parentId: Long,
    val parentType: String,
    val path: String,
    val nom: String = "",
    val durationMs: Long = 0L,
    val createdAt: Long = System.currentTimeMillis()
)
