package com.novaday.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "taches",
    foreignKeys = [
        ForeignKey(
            entity    = ObjectifEntity::class,
            parentColumns = ["id"],
            childColumns  = ["objectifId"],
            onDelete  = ForeignKey.CASCADE
        )
    ],
    indices = [Index("objectifId")]
)
data class TacheEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val objectifId: Long,
    val titre: String,
    val description: String = "",
    val completed: Boolean = false,
    // ── Nouveaux champs v2 ──────────────────────────────────────────
    val urgence: String = "FAIBLE",
    val statut: String = "DEBUT",
    val categorieId: Long? = null,
    val dateEcheance: Long? = null,
    val photoCouverturePath: String? = null,
    val cloture: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)