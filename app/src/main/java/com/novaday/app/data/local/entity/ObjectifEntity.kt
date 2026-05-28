package com.novaday.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "objectifs",
    foreignKeys = [
        ForeignKey(
            entity    = ProjetEntity::class,
            parentColumns = ["id"],
            childColumns  = ["projetId"],
            onDelete  = ForeignKey.CASCADE
        )
    ],
    indices = [Index("projetId")]
)
data class ObjectifEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val projetId: Long,
    val titre: String,
    val description: String = "",
    // ── Nouveaux champs v2 ──────────────────────────────────────────
    val urgence: String = "FAIBLE",
    val statut: String = "DEBUT",
    val categorieId: Long? = null,
    val dateEcheance: Long? = null,
    val photoCouverturePath: String? = null,
    val cloture: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)