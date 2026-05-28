package com.novaday.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Média (photo ou pièce jointe) attaché à une note — projet, objectif ou tâche.
 *
 * @param parentId   ID de la note parente
 * @param parentType "PROJET" | "OBJECTIF" | "TACHE"
 * @param type       "PHOTO" | "FICHIER"
 * @param path       Chemin absolu dans le dossier privé de l'app
 * @param nom        Nom d'affichage du fichier
 */
@Entity(tableName = "medias")
data class MediaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val parentId: Long,
    val parentType: String,
    val type: String,
    val path: String,
    val nom: String = "",
    val createdAt: Long = System.currentTimeMillis()
)