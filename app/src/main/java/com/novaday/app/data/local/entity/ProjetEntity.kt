package com.novaday.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projets")
data class ProjetEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val titre: String,
    val description: String = "",
    val couleurIndex: Int = 0,
    // ── Nouveaux champs v2 ──────────────────────────────────────────
    val urgence: String = "FAIBLE",          // FAIBLE | IMPORTANT | CRITIQUE
    val statut: String = "DEBUT",            // DEBUT | EN_COURS | COINCÉ | FIN
    val categorieId: Long? = null,           // FK vers CategorieEntity (nullable)
    val dateEcheance: Long? = null,          // timestamp ms, nullable
    val photoCouverturePath: String? = null, // chemin vers la photo de couverture
    val cloture: Boolean = false,            // note clôturée → disparaît du fil
    val createdAt: Long = System.currentTimeMillis()
)