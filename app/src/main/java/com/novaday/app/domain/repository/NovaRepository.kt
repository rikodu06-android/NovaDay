package com.novaday.app.domain.repository

import com.novaday.app.domain.model.*
import com.novaday.app.domain.model.NovaAudio
import kotlinx.coroutines.flow.Flow

interface NovaRepository {
    // ── Lecture ───────────────────────────────────────────────────────────────
    fun getAllProjetsWithProgress(): Flow<List<Projet>>
    fun getProjetDetail(projetId: Long): Flow<Projet>
    fun getObjectifDetail(objectifId: Long): Flow<Objectif>
    fun getTacheDetail(tacheId: Long): Flow<Tache>          // ← NOUVEAU Niveau 3
    fun getAllCategories(): Flow<List<Categorie>>
    fun getAudiosByParent(parentId: Long, parentType: String): Flow<List<NovaAudio>>  // ← NOUVEAU

    // ── Création ──────────────────────────────────────────────────────────────
    suspend fun createProjet(params: CreateNoteParams): Long
    suspend fun createObjectif(projetId: Long, params: CreateNoteParams): Long
    suspend fun createTache(objectifId: Long, params: CreateNoteParams): Long

    // ── Mutations statut/champs ───────────────────────────────────────────────
    suspend fun updateStatut(id: Long, type: String, statut: String)
    suspend fun updateTitre(id: Long, type: String, titre: String)
    suspend fun updateDescription(id: Long, type: String, description: String)
    suspend fun updateUrgence(id: Long, type: String, urgence: String)
    suspend fun updateEcheance(id: Long, type: String, dateEcheance: Long?)

    // ── Médias ────────────────────────────────────────────────────────────────
    suspend fun addMedia(parentId: Long, parentType: String, type: String, path: String, nom: String): Long
    suspend fun deleteMedia(mediaId: Long)

    // ── Liste à cocher ────────────────────────────────────────────────────────
    suspend fun addListeChoixItem(parentId: Long, parentType: String, libelle: String): Long
    suspend fun toggleListeChoixItem(itemId: Long, coche: Boolean)
    suspend fun updateListeChoixItem(itemId: Long, libelle: String)  // ← NOUVEAU
    suspend fun deleteListeChoixItem(itemId: Long)

    // ── Notes texte ───────────────────────────────────────────────────────────
    suspend fun addNoteTexte(parentId: Long, parentType: String, contenu: String): Long
    suspend fun updateNoteTexte(noteId: Long, contenu: String)       // ← NOUVEAU
    suspend fun deleteNoteTexte(noteId: Long)

    // ── Valeurs numériques ────────────────────────────────────────────────────
    suspend fun addValeurNumerique(parentId: Long, parentType: String, label: String, valeur: Double, unite: String): Long
    suspend fun deleteValeurNumerique(valeurId: Long)

    // ── Audio ─────────────────────────────────────────────────────────────────
    suspend fun addAudio(parentId: Long, parentType: String, path: String, nom: String, durationMs: Long): Long  // ← NOUVEAU
    suspend fun deleteAudio(audioId: Long)                            // ← NOUVEAU

    // ── Catégories ────────────────────────────────────────────────────────────
    suspend fun createCategorie(nom: String, couleurHex: String, emoji: String): Long
    suspend fun deleteCategorie(categorieId: Long)

    // ── Suppression ──────────────────────────────────────────────────────────
    suspend fun toggleTache(tacheId: Long, completed: Boolean)
    suspend fun deleteProjet(projetId: Long)
    suspend fun deleteObjectif(objectifId: Long)
    suspend fun deleteTache(tacheId: Long)
    suspend fun cloturerProjet(projetId: Long)
}

/**
 * Paramètres de création communs aux 3 niveaux.
 */
data class CreateNoteParams(
    val titre: String,
    val description: String = "",
    val urgence: String = "FAIBLE",
    val statut: String = "DEBUT",
    val categorieId: Long? = null,
    val dateEcheance: Long? = null,
    val couleurIndex: Int = 0,
    val listeChoixItems: List<String> = emptyList(),
    val valeurNumerique: Double?
)