package com.novaday.app.presentation.objectif

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novaday.app.domain.model.NovaAudio
import com.novaday.app.domain.model.Categorie
import com.novaday.app.domain.model.Objectif
import com.novaday.app.domain.model.Statut
import com.novaday.app.domain.model.Urgence
import com.novaday.app.domain.repository.CreateNoteParams
import com.novaday.app.domain.repository.NovaRepository
import com.novaday.app.util.MediaHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ObjectifUiState(
    val objectif      : Objectif? = null,
    val categories    : List<Categorie> = emptyList(),
    val audios        : List<NovaAudio> = emptyList(),
    val isLoading     : Boolean = true,
    val savedFeedback : Boolean = false
)

@OptIn(FlowPreview::class)
@HiltViewModel
class ObjectifViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: NovaRepository
) : ViewModel() {

    private val objectifId: Long = checkNotNull(savedStateHandle["objectifId"])

    private val _titreFlow       = MutableStateFlow<String?>(null)
    private val _descriptionFlow = MutableStateFlow<String?>(null)
    private val _savedFeedback   = MutableStateFlow(false)

    val uiState: StateFlow<ObjectifUiState> = combine(
        repository.getObjectifDetail(objectifId),
        repository.getAllCategories(),
        repository.getAudiosByParent(objectifId, "OBJECTIF"),
        _savedFeedback
    ) { objectif, categories, audios, savedFeedback ->
        ObjectifUiState(
            objectif      = objectif,
            categories    = categories,
            audios        = audios,
            isLoading     = false,
            savedFeedback = savedFeedback
        )
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = ObjectifUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            _titreFlow.filterNotNull().debounce(500).collect { titre ->
                if (titre.isNotBlank()) {
                    repository.updateTitre(objectifId, "OBJECTIF", titre)
                    showSavedFeedback()
                }
            }
        }
        viewModelScope.launch {
            _descriptionFlow.filterNotNull().debounce(500).collect { description ->
                repository.updateDescription(objectifId, "OBJECTIF", description)
                showSavedFeedback()
            }
        }
    }

    // ── Édition texte ──────────────────────────────────────────────────────────
    fun onTitreChange(titre: String)             { _titreFlow.value = titre }
    fun onDescriptionChange(description: String) { _descriptionFlow.value = description }

    // ── Statut / Urgence / Échéance ────────────────────────────────────────────
    fun updateStatutObjectif(statut: Statut) {
        viewModelScope.launch { repository.updateStatut(objectifId, "OBJECTIF", statut.name) }
    }

    fun updateUrgenceObjectif(urgence: Urgence) {
        viewModelScope.launch { repository.updateUrgence(objectifId, "OBJECTIF", urgence.name) }
    }

    fun updateEcheance(dateEcheance: Long?) {
        viewModelScope.launch { repository.updateEcheance(objectifId, "OBJECTIF", dateEcheance) }
    }

    // ── Photos ─────────────────────────────────────────────────────────────────
    fun addPhoto(uri: Uri, context: Context) {
        viewModelScope.launch {
            val path = MediaHelper.copyToPrivateStorage(context, uri, "covers")
            if (path != null) repository.addMedia(objectifId, "OBJECTIF", "PHOTO", path, "photo")
        }
    }

    fun deleteMedia(mediaId: Long) {
        viewModelScope.launch { repository.deleteMedia(mediaId) }
    }

    // ── Liste à cocher ─────────────────────────────────────────────────────────
    fun toggleListeChoixItem(itemId: Long, coche: Boolean) {
        viewModelScope.launch { repository.toggleListeChoixItem(itemId, coche) }
    }

    fun addListeChoixItem(libelle: String) {
        viewModelScope.launch { repository.addListeChoixItem(objectifId, "OBJECTIF", libelle) }
    }

    fun updateListeChoixItem(itemId: Long, libelle: String) {
        viewModelScope.launch { repository.updateListeChoixItem(itemId, libelle) }
    }

    fun deleteListeChoixItem(itemId: Long) {
        viewModelScope.launch { repository.deleteListeChoixItem(itemId) }
    }

    // ── Tâches ────────────────────────────────────────────────────────────────
    fun createTache(params: CreateNoteParams, photoUris: List<Uri>, context: Context) {
        viewModelScope.launch {
            val tacheId = repository.createTache(objectifId, params)
            photoUris.forEach { uri ->
                val path = MediaHelper.copyToPrivateStorage(context, uri, "photos")
                if (path != null) repository.addMedia(tacheId, "TACHE", "PHOTO", path, "photo")
            }
        }
    }

    fun toggleTache(tacheId: Long, completed: Boolean) {
        viewModelScope.launch { repository.toggleTache(tacheId, completed) }
    }

    fun updateStatutTache(tacheId: Long, statut: Statut) {
        viewModelScope.launch { repository.updateStatut(tacheId, "TACHE", statut.name) }
    }

    fun deleteTache(tacheId: Long) {
        viewModelScope.launch { repository.deleteTache(tacheId) }
    }

    fun deleteValeurNumerique(valeurId: Long) {
        viewModelScope.launch { repository.deleteValeurNumerique(valeurId) }
    }

    // ── Audio ──────────────────────────────────────────────────────────────────
    fun addAudio(path: String, nom: String, durationMs: Long) {
        viewModelScope.launch { repository.addAudio(objectifId, "OBJECTIF", path, nom, durationMs) }
    }

    fun deleteAudio(audioId: Long) {
        viewModelScope.launch { repository.deleteAudio(audioId) }
    }

    // ── Feedback ───────────────────────────────────────────────────────────────
    private fun showSavedFeedback() {
        viewModelScope.launch {
            _savedFeedback.value = true
            kotlinx.coroutines.delay(1500)
            _savedFeedback.value = false
        }
    }
}
