package com.novaday.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Catégorie personnalisable.
 * Les 4 catégories prédéfinies sont insérées via un callback Room à la création.
 */
@Entity(tableName = "categories")
data class CategorieEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nom: String,
    val couleurHex: String,   // ex: "#7B61FF"
    val emoji: String = "",   // ex: "💼"
    val predefined: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)