package com.novaday.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Valeur numérique additionnable attachée à une note.
 * Ex: "Budget" = 1500.0, "Calories" = 320.0
 */
@Entity(tableName = "valeurs_numeriques")
data class ValeurNumeriqueEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val parentId: Long,
    val parentType: String,
    val label: String,
    val valeur: Double,
    val unite: String = "",   // ex: "€", "kg", "km"
    val createdAt: Long = System.currentTimeMillis()
)