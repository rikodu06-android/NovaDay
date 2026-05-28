package com.novaday.app.data.repository

import com.novaday.app.data.local.dao.*
import com.novaday.app.data.local.entity.*
import com.novaday.app.domain.model.*
import com.novaday.app.domain.repository.CreateNoteParams
import com.novaday.app.domain.repository.NovaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NovaRepositoryImpl @Inject constructor(
    private val projetDao          : ProjetDao,
    private val objectifDao        : ObjectifDao,
    private val tacheDao           : TacheDao,
    private val categorieDao       : CategorieDao,
    private val mediaDao           : MediaDao,
    private val listeChoixDao      : ListeChoixDao,
    private val noteTexteDao       : NoteTexteDao,
    private val valeurNumeriqueDao : ValeurNumeriqueDao,
    private val audioDao           : AudioDao           // ← NOUVEAU
) : NovaRepository {

    // ── Catégories ─────────────────────────────────────────────────────────────

    override fun getAllCategories(): Flow<List<Categorie>> =
        categorieDao.getAllCategories().map { list -> list.map { it.toDomain() } }

    override suspend fun createCategorie(nom: String, couleurHex: String, emoji: String): Long =
        categorieDao.insertCategorie(
            CategorieEntity(nom = nom, couleurHex = couleurHex, emoji = emoji,
                createdAt = System.currentTimeMillis())
        )

    override suspend fun deleteCategorie(categorieId: Long) =
        categorieDao.deleteCategorie(categorieId)

    // ── Audio ──────────────────────────────────────────────────────────────────

    override fun getAudiosByParent(parentId: Long, parentType: String): Flow<List<NovaAudio>> =
        audioDao.getAudiosByParent(parentId, parentType).map { list -> list.map { it.toDomain() } }

    override suspend fun addAudio(parentId: Long, parentType: String, path: String, nom: String, durationMs: Long): Long =
        audioDao.insertAudio(
            AudioEntity(parentId = parentId, parentType = parentType,
                path = path, nom = nom, durationMs = durationMs,
                createdAt = System.currentTimeMillis())
        )

    override suspend fun deleteAudio(audioId: Long) = audioDao.deleteAudioById(audioId)

    // ── Dashboard ──────────────────────────────────────────────────────────────

    override fun getAllProjetsWithProgress(): Flow<List<Projet>> =
        combine(
            projetDao.getAllProjets(),
            objectifDao.getAllObjectifs(),
            tacheDao.getAllTaches(),
            categorieDao.getAllCategories(),
            mediaDao.getAllMedias()
        ) { projets, objectifs, taches, categories, medias ->
            Quintuple(projets, objectifs, taches, categories, medias)
        }.combine(listeChoixDao.getAllItems()) { (projets, objectifs, taches, categories, medias), listeChoix ->
            projets
                .filter { !it.cloture }
                .map { p -> p.toDomain(objectifs, taches, categories, medias, listeChoix) }
        }

    // ── Projet détail ──────────────────────────────────────────────────────────

    override fun getProjetDetail(projetId: Long): Flow<Projet> =
        combine(
            projetDao.getProjetByIdFlow(projetId),
            objectifDao.getObjectifsByProjet(projetId),
            tacheDao.getTachesByProjet(projetId),
            categorieDao.getAllCategories(),
            mediaDao.getAllMedias()
        ) { projetEntity, objectifs, taches, categories, medias ->
            Quintuple(projetEntity, objectifs, taches, categories, medias)
        }.combine(listeChoixDao.getAllItems()) { (projetEntity, objectifs, taches, categories, medias), listeChoix ->
            projetEntity?.toDomain(objectifs, taches, categories, medias, listeChoix)
                ?: Projet(id = projetId, titre = "")
        }

    // ── Objectif détail ────────────────────────────────────────────────────────

    override fun getObjectifDetail(objectifId: Long): Flow<Objectif> =
        combine(
            objectifDao.getObjectifByIdFlow(objectifId),
            tacheDao.getTachesByObjectif(objectifId),
            categorieDao.getAllCategories(),
            mediaDao.getAllMedias()
        ) { objectifEntity, taches, categories, medias ->
            Quadruple(objectifEntity, taches, categories, medias)
        }.combine(listeChoixDao.getAllItems()) { (objectifEntity, taches, categories, medias), listeChoix ->
            Quintuple(objectifEntity, taches, categories, medias, listeChoix)
        }.combine(valeurNumeriqueDao.getAllValeurs()) { (objectifEntity, taches, categories, medias, listeChoix), valeurs ->
            objectifEntity?.toDomain(taches, categories, medias, listeChoix, valeurs)
                ?: Objectif(id = objectifId, projetId = 0, titre = "")
        }

    // ── Tâche détail (Niveau 3) ────────────────────────────────────────────────

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun getTacheDetail(tacheId: Long): Flow<Tache> =
        tacheDao.getTacheByIdFlow(tacheId).flatMapLatest { tacheEntity ->
            combine(
                categorieDao.getAllCategories(),
                mediaDao.getAllMedias(),
                listeChoixDao.getAllItems(),
                noteTexteDao.getAllNoteTextes(),
                valeurNumeriqueDao.getAllValeurs()
            ) { categories, medias, listeChoix, notes, valeurs ->
                tacheEntity?.toDomain(categories, medias, listeChoix, notes, valeurs)
                    ?: Tache(id = tacheId, objectifId = 0, titre = "")
            }
        }

    // ── Création universelle ───────────────────────────────────────────────────

    override suspend fun createProjet(params: CreateNoteParams): Long {
        val id = projetDao.insertProjet(
            ProjetEntity(
                titre        = params.titre,
                description  = params.description,
                couleurIndex = params.couleurIndex,
                urgence      = params.urgence,
                statut       = params.statut,
                categorieId  = params.categorieId,
                dateEcheance = params.dateEcheance,
                createdAt    = System.currentTimeMillis()
            )
        )
        params.listeChoixItems.forEachIndexed { index, libelle ->
            listeChoixDao.insertItem(ListeChoixItemEntity(
                parentId = id, parentType = "PROJET", libelle = libelle,
                ordre = index, createdAt = System.currentTimeMillis()
            ))
        }
        return id
    }

    override suspend fun createObjectif(projetId: Long, params: CreateNoteParams): Long {
        val id = objectifDao.insertObjectif(
            ObjectifEntity(
                projetId     = projetId,
                titre        = params.titre,
                description  = params.description,
                urgence      = params.urgence,
                statut       = params.statut,
                categorieId  = params.categorieId,
                dateEcheance = params.dateEcheance,
                createdAt    = System.currentTimeMillis()
            )
        )
        params.listeChoixItems.forEachIndexed { index, libelle ->
            listeChoixDao.insertItem(ListeChoixItemEntity(
                parentId = id, parentType = "OBJECTIF", libelle = libelle,
                ordre = index, createdAt = System.currentTimeMillis()
            ))
        }
        if (params.valeurNumerique != null) {
            valeurNumeriqueDao.insertValeur(ValeurNumeriqueEntity(
                parentId = id, parentType = "OBJECTIF", label = "",
                valeur = params.valeurNumerique, unite = "",
                createdAt = System.currentTimeMillis()
            ))
        }
        return id
    }

    override suspend fun createTache(objectifId: Long, params: CreateNoteParams): Long {
        val id = tacheDao.insertTache(
            TacheEntity(
                objectifId   = objectifId,
                titre        = params.titre,
                description  = params.description,
                urgence      = params.urgence,
                statut       = params.statut,
                categorieId  = params.categorieId,
                dateEcheance = params.dateEcheance,
                createdAt    = System.currentTimeMillis()
            )
        )
        params.listeChoixItems.forEachIndexed { index, libelle ->
            listeChoixDao.insertItem(ListeChoixItemEntity(
                parentId = id, parentType = "TACHE", libelle = libelle,
                ordre = index, createdAt = System.currentTimeMillis()
            ))
        }
        return id
    }

    // ── Médias ─────────────────────────────────────────────────────────────────

    override suspend fun addMedia(parentId: Long, parentType: String, type: String, path: String, nom: String): Long =
        mediaDao.insertMedia(MediaEntity(
            parentId = parentId, parentType = parentType,
            type = type, path = path, nom = nom,
            createdAt = System.currentTimeMillis()
        ))

    override suspend fun deleteMedia(mediaId: Long) = mediaDao.deleteMedia(mediaId)

    // ── Liste à cocher ─────────────────────────────────────────────────────────

    override suspend fun addListeChoixItem(parentId: Long, parentType: String, libelle: String): Long =
        listeChoixDao.insertItem(ListeChoixItemEntity(
            parentId = parentId, parentType = parentType, libelle = libelle,
            createdAt = System.currentTimeMillis()
        ))

    override suspend fun toggleListeChoixItem(itemId: Long, coche: Boolean) =
        listeChoixDao.updateCoche(itemId, coche)

    override suspend fun updateListeChoixItem(itemId: Long, libelle: String) =
        listeChoixDao.updateLibelle(itemId, libelle)

    override suspend fun deleteListeChoixItem(itemId: Long) =
        listeChoixDao.deleteItem(itemId)

    // ── Notes texte ────────────────────────────────────────────────────────────

    override suspend fun addNoteTexte(parentId: Long, parentType: String, contenu: String): Long =
        noteTexteDao.insertNote(NoteTexteEntity(
            parentId = parentId, parentType = parentType,
            contenu = contenu, createdAt = System.currentTimeMillis()
        ))

    override suspend fun updateNoteTexte(noteId: Long, contenu: String) =
        noteTexteDao.updateNoteContenu(noteId, contenu)

    override suspend fun deleteNoteTexte(noteId: Long) = noteTexteDao.deleteNote(noteId)

    // ── Valeurs numériques ─────────────────────────────────────────────────────

    override suspend fun addValeurNumerique(parentId: Long, parentType: String, label: String, valeur: Double, unite: String): Long =
        valeurNumeriqueDao.insertValeur(ValeurNumeriqueEntity(
            parentId = parentId, parentType = parentType, label = label,
            valeur = valeur, unite = unite, createdAt = System.currentTimeMillis()
        ))

    override suspend fun deleteValeurNumerique(valeurId: Long) =
        valeurNumeriqueDao.deleteValeur(valeurId)

    // ── Mutations ──────────────────────────────────────────────────────────────

    override suspend fun toggleTache(tacheId: Long, completed: Boolean) =
        tacheDao.updateTacheCompleted(tacheId, completed)

    override suspend fun deleteProjet(projetId: Long)     = projetDao.deleteProjetById(projetId)
    override suspend fun deleteObjectif(objectifId: Long) = objectifDao.deleteObjectifById(objectifId)
    override suspend fun deleteTache(tacheId: Long)       = tacheDao.deleteTacheById(tacheId)

    override suspend fun cloturerProjet(projetId: Long) {
        val p = projetDao.getProjetById(projetId) ?: return
        projetDao.updateProjet(p.copy(cloture = true))
    }

    override suspend fun updateTitre(id: Long, type: String, titre: String) = when (type) {
        "PROJET"   -> projetDao.updateTitre(id, titre)
        "OBJECTIF" -> objectifDao.updateTitre(id, titre)
        "TACHE"    -> tacheDao.updateTitre(id, titre)
        else       -> Unit
    }

    override suspend fun updateDescription(id: Long, type: String, description: String) = when (type) {
        "PROJET"   -> projetDao.updateDescription(id, description)
        "OBJECTIF" -> objectifDao.updateDescription(id, description)
        "TACHE"    -> tacheDao.updateDescription(id, description)
        else       -> Unit
    }

    override suspend fun updateUrgence(id: Long, type: String, urgence: String) = when (type) {
        "PROJET"   -> projetDao.updateUrgence(id, urgence)
        "OBJECTIF" -> objectifDao.updateUrgence(id, urgence)
        "TACHE"    -> tacheDao.updateUrgence(id, urgence)
        else       -> Unit
    }

    override suspend fun updateEcheance(id: Long, type: String, dateEcheance: Long?) = when (type) {
        "PROJET"   -> projetDao.updateEcheance(id, dateEcheance)
        "OBJECTIF" -> objectifDao.updateEcheance(id, dateEcheance)
        "TACHE"    -> tacheDao.updateEcheance(id, dateEcheance)
        else       -> Unit
    }

    override suspend fun updateStatut(id: Long, type: String, statut: String) = when (type) {
        "PROJET"   -> projetDao.updateStatut(id, statut)
        "OBJECTIF" -> objectifDao.updateStatut(id, statut)
        "TACHE"    -> tacheDao.updateStatut(id, statut)
        else       -> Unit
    }

    // ── Mappers ────────────────────────────────────────────────────────────────

    private fun ProjetEntity.toDomain(
        allObjectifs : List<ObjectifEntity>,
        allTaches    : List<TacheEntity>,
        categories   : List<CategorieEntity>,
        allMedias    : List<MediaEntity>,
        allListeChoix: List<ListeChoixItemEntity>
    ): Projet {
        val cat          = categories.firstOrNull { it.id == this.categorieId }
        val projetMedias = allMedias.filter { it.parentId == this.id && it.parentType == "PROJET" }
        val projetChoix  = allListeChoix.filter { it.parentId == this.id && it.parentType == "PROJET" }
        return Projet(
            id                  = id,
            titre               = titre,
            description         = description,
            couleurIndex        = couleurIndex,
            urgence             = urgence.toUrgence(),
            statut              = statut.toStatut(),
            categorie           = cat?.toDomain(),
            dateEcheance        = dateEcheance,
            photoCouverturePath = photoCouverturePath,
            cloture             = cloture,
            medias              = projetMedias.map { it.toDomain() },
            listeChoix          = projetChoix.map { it.toDomain() },
            objectifs           = allObjectifs.filter { it.projetId == this.id }.map { o ->
                o.toDomain(allTaches.filter { it.objectifId == o.id }, categories, allMedias, allListeChoix)
            },
            createdAt           = createdAt
        )
    }

    private fun ObjectifEntity.toDomain(
        taches       : List<TacheEntity>,
        categories   : List<CategorieEntity>,
        allMedias    : List<MediaEntity>,
        allListeChoix: List<ListeChoixItemEntity>,
        allValeurs   : List<ValeurNumeriqueEntity> = emptyList()
    ): Objectif {
        val cat             = categories.firstOrNull { it.id == this.categorieId }
        val objectifMedias  = allMedias.filter { it.parentId == this.id && it.parentType == "OBJECTIF" }
        val objectifChoix   = allListeChoix.filter { it.parentId == this.id && it.parentType == "OBJECTIF" }
        val objectifValeurs = allValeurs.filter { it.parentId == this.id && it.parentType == "OBJECTIF" }
        return Objectif(
            id                  = id,
            projetId            = projetId,
            titre               = titre,
            description         = description,
            urgence             = urgence.toUrgence(),
            statut              = statut.toStatut(),
            categorie           = cat?.toDomain(),
            dateEcheance        = dateEcheance,
            photoCouverturePath = photoCouverturePath,
            cloture             = cloture,
            medias              = objectifMedias.map { it.toDomain() },
            listeChoix          = objectifChoix.map { it.toDomain() },
            valeurs             = objectifValeurs.map { it.toDomain() },
            taches              = taches.map { it.toDomain(categories, allMedias, allListeChoix) },
            createdAt           = createdAt
        )
    }

    private fun TacheEntity.toDomain(
        categories   : List<CategorieEntity>,
        allMedias    : List<MediaEntity>,
        allListeChoix: List<ListeChoixItemEntity>,
        allNotes     : List<NoteTexteEntity>       = emptyList(),
        allValeurs   : List<ValeurNumeriqueEntity> = emptyList()
    ): Tache {
        val cat        = categories.firstOrNull { it.id == this.categorieId }
        val tacheMedias = allMedias.filter { it.parentId == this.id && it.parentType == "TACHE" }
        val tacheChoix  = allListeChoix.filter { it.parentId == this.id && it.parentType == "TACHE" }
        val tacheNotes  = allNotes.filter { it.parentId == this.id && it.parentType == "TACHE" }
        val tacheValeurs = allValeurs.filter { it.parentId == this.id && it.parentType == "TACHE" }
        return Tache(
            id                  = id,
            objectifId          = objectifId,
            titre               = titre,
            description         = description,
            completed           = completed,
            urgence             = urgence.toUrgence(),
            statut              = statut.toStatut(),
            categorie           = cat?.toDomain(),
            dateEcheance        = dateEcheance,
            photoCouverturePath = photoCouverturePath,
            cloture             = cloture,
            medias              = tacheMedias.map { it.toDomain() },
            listeChoix          = tacheChoix.map { it.toDomain() },
            notes               = tacheNotes.map { it.toDomain() },
            valeurs             = tacheValeurs.map { it.toDomain() },
            createdAt           = createdAt
        )
    }

    private fun NoteTexteEntity.toDomain() = NoteTexte(
        id = id, parentId = parentId, parentType = parentType, contenu = contenu
    )

    private fun ValeurNumeriqueEntity.toDomain() = ValeurNumerique(
        id = id, parentId = parentId, parentType = parentType,
        label = label, valeur = valeur, unite = unite
    )

    private fun ListeChoixItemEntity.toDomain() = ListeChoixItem(
        id = id, parentId = parentId, parentType = parentType,
        libelle = libelle, coche = coche, ordre = ordre
    )

    private fun CategorieEntity.toDomain() = Categorie(
        id = id, nom = nom, couleurHex = couleurHex, emoji = emoji, predefined = predefined
    )

    private fun MediaEntity.toDomain() = Media(
        id = id, parentId = parentId, parentType = parentType,
        type = if (type == "PHOTO") MediaType.PHOTO else MediaType.FICHIER,
        path = path, nom = nom, createdAt = createdAt
    )

    private fun AudioEntity.toDomain() = NovaAudio(
        id = id, parentId = parentId, parentType = parentType,
        path = path, nom = nom, durationMs = durationMs, createdAt = createdAt
    )

    private data class Quintuple<A, B, C, D, E>(
        val first: A, val second: B, val third: C, val fourth: D, val fifth: E
    )
    private data class Quadruple<A, B, C, D>(
        val first: A, val second: B, val third: C, val fourth: D
    )
}

