package com.novaday.app.presentation.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import com.novaday.app.domain.model.MediaType
import com.novaday.app.domain.model.Statut
import com.novaday.app.domain.model.Urgence
import com.novaday.app.domain.repository.NovaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditSheetViewModel @Inject constructor(
    private val repository: NovaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(EditSheetState())
    val state: StateFlow<EditSheetState> = _state.asStateFlow()

    private val _createSubItemEvent = MutableSharedFlow<Long>()
    val createSubItemEvent = _createSubItemEvent.asSharedFlow()

    // ─── Chargement ───────────────────────────────────────────────────────────

    fun loadItem(level: ItemLevel, id: Long) {
        _state.update { it.copy(itemLevel = level, itemId = id, isLoading = true) }
        viewModelScope.launch {
            try {
                when (level) {
                    ItemLevel.PROJET -> {
                        repository.getProjetDetail(id).first().let { projet ->
                            _state.update { s -> s.copy(
                                titre       = projet.titre,
                                statut      = projet.statut,
                                urgence     = projet.urgence,
                                texte       = projet.description,
                                photos      = projet.medias
                                    .filter { it.type == MediaType.PHOTO }
                                    .map { Uri.parse(it.path) },
                                checklist   = projet.listeChoix.map {
                                    ChecklistItemUi(it.id, it.libelle, it.coche)
                                },
                                contentType = when {
                                    projet.medias.any { it.type == MediaType.PHOTO } -> ContentType.PHOTOS
                                    projet.listeChoix.isNotEmpty()           -> ContentType.CHECKLIST
                                    else                                      -> ContentType.TEXT
                                },
                                isLoading   = false
                            )}
                        }
                    }
                    ItemLevel.OBJECTIF -> {
                        repository.getObjectifDetail(id).first().let { objectif ->
                            _state.update { s -> s.copy(
                                titre       = objectif.titre,
                                statut      = objectif.statut,
                                urgence     = objectif.urgence,
                                texte       = objectif.description,
                                photos      = objectif.medias
                                    .filter { it.type == MediaType.PHOTO }
                                    .map { Uri.parse(it.path) },
                                checklist   = objectif.listeChoix.map {
                                    ChecklistItemUi(it.id, it.libelle, it.coche)
                                },
                                contentType = when {
                                    objectif.medias.any { it.type == MediaType.PHOTO } -> ContentType.PHOTOS
                                    objectif.listeChoix.isNotEmpty()           -> ContentType.CHECKLIST
                                    else                                        -> ContentType.TEXT
                                },
                                isLoading   = false
                            )}
                        }
                    }
                    ItemLevel.TACHE -> {
                        // Les tâches sont dans le détail de l'objectif parent
                        // On reconstruit depuis l'état local uniquement
                        _state.update { it.copy(isLoading = false) }
                    }
                }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    // ─── Events ───────────────────────────────────────────────────────────────

    fun onEvent(event: EditSheetEvent) {
        when (event) {
            is EditSheetEvent.TitreChanged ->
                _state.update { it.copy(titre = event.value) }

            is EditSheetEvent.StatutChanged ->
                _state.update { it.copy(statut = event.statut) }

            is EditSheetEvent.UrgenceChanged ->
                _state.update { it.copy(urgence = event.urgence) }

            is EditSheetEvent.ContentTypeChanged ->
                _state.update { it.copy(contentType = event.type) }

            is EditSheetEvent.TexteChanged ->
                _state.update { it.copy(texte = event.value) }

            is EditSheetEvent.PhotoAdded -> {
                _state.update { it.copy(photos = it.photos + event.uri) }
            }

            is EditSheetEvent.PhotoRemoved -> {
                _state.update { it.copy(photos = it.photos.filter { u -> u != event.uri }) }
            }

            is EditSheetEvent.NewChecklistTextChanged ->
                _state.update { it.copy(newChecklistText = event.value) }

            is EditSheetEvent.ChecklistItemAdded -> {
                if (event.text.isBlank()) return
                _state.update { it.copy(
                    checklist        = it.checklist + ChecklistItemUi(text = event.text),
                    newChecklistText = ""
                )}
            }

            is EditSheetEvent.ChecklistItemToggled -> {
                _state.update { s -> s.copy(
                    checklist = s.checklist.map {
                        if (it.id == event.id) it.copy(isChecked = !it.isChecked) else it
                    }
                )}
            }

            is EditSheetEvent.ChecklistItemRemoved -> {
                _state.update { s -> s.copy(
                    checklist = s.checklist.filter { it.id != event.id }
                )}
            }

            EditSheetEvent.Save         -> saveItem()
            EditSheetEvent.Archive      -> archiveItem()
            EditSheetEvent.RequestDelete ->
                _state.update { it.copy(showDeleteConfirm = true) }
            EditSheetEvent.CancelDelete ->
                _state.update { it.copy(showDeleteConfirm = false) }
            EditSheetEvent.ConfirmDelete -> deleteItem()
            EditSheetEvent.CreateSubItem -> {
                viewModelScope.launch {
                    _createSubItemEvent.emit(_state.value.itemId)
                }
            }
        }
    }

    // ─── Persistance ──────────────────────────────────────────────────────────

    private fun saveItem() = viewModelScope.launch {
        val s = _state.value

        // 1. Statut
        repository.updateStatut(
            id     = s.itemId,
            type   = s.itemLevel.name,      // "PROJET" / "OBJECTIF" / "TACHE"
            statut = s.statut.name
        )

        // 2. Nouvelles photos (celles sans id = ajoutées en session)
        s.photos.forEach { uri ->
            repository.addMedia(
                parentId   = s.itemId,
                parentType = s.itemLevel.name,
                type       = "PHOTO",
                path       = uri.toString(),
                nom        = uri.lastPathSegment ?: "photo"
            )
        }

        // 3. Checklist — on push les items non encore persistés (id = nanoTime ≠ Room id)
        s.checklist.forEach { item ->
            repository.addListeChoixItem(
                parentId   = s.itemId,
                parentType = s.itemLevel.name,
                libelle    = item.text
            )
        }

        _state.update { it.copy(isDismissed = true) }
    }

    private fun archiveItem() = viewModelScope.launch {
        val s = _state.value
        // archive = clôturer pour les projets, deleteObjectif/Tache pour les sous-niveaux
        when (s.itemLevel) {
            ItemLevel.PROJET   -> repository.cloturerProjet(s.itemId)
            ItemLevel.OBJECTIF -> repository.deleteObjectif(s.itemId)
            ItemLevel.TACHE    -> repository.deleteTache(s.itemId)
        }
        _state.update { it.copy(isDismissed = true) }
    }

    private fun deleteItem() = viewModelScope.launch {
        val s = _state.value
        when (s.itemLevel) {
            ItemLevel.PROJET   -> repository.deleteProjet(s.itemId)
            ItemLevel.OBJECTIF -> repository.deleteObjectif(s.itemId)
            ItemLevel.TACHE    -> repository.deleteTache(s.itemId)
        }
        _state.update { it.copy(isDismissed = true) }
    }
}