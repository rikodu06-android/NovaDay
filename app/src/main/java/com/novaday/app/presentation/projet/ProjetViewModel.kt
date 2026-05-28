package com.novaday.app.presentation.projet

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novaday.app.domain.model.NovaAudio
import com.novaday.app.domain.model.Categorie
import com.novaday.app.domain.model.Projet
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

data class ProjetUiState(
    val projet        : Projet? = null,
    val categories    : List<Categorie> = emptyList(),
    val audios        : List<NovaAudio> = emptyList(),
    val isLoading     : Boolean = true,
    val savedFeedback : Boolean = false
)

@OptIn(FlowPreview::class)
@HiltViewModel
class ProjetViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: NovaRepository
) : ViewModel() {

    private val projetId: Long = checkNotNull(savedStateHandle["projetId"])

    private val _titreFlow       = MutableStateFlow<String?>(null)
    private val _descriptionFlow = MutableStateFlow<String?>(null)
    private val _savedFeedback   = MutableStateFlow(false)

    val uiState: StateFlow<ProjetUiState> = combine(
        repository.getProjetDetail(projetId),
        repository.getAllCategories(),
        repository.getAudiosByParent(projetId, "PROJET"),
        _savedFeedback
    ) { projet, categories, audios, savedFeedback ->
        ProjetUiState(
            projet        = projet,
            categories    = categories,
            audios        = audios,
            isLoading     = false,
            savedFeedback = savedFeedback
        )
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProjetUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            _titreFlow.filterNotNull().debounce(500).collect { titre ->
                if (titre.isNotBlank()) {
                    repository.updateTitre(projetId, "PROJET", titre)
                    showSavedFeedback()
                }
            }
        }
        viewModelScope.launch {
            _descriptionFlow.filterNotNull().debounce(500).collect { description ->
                repository.updateDescription(projetId, "PROJET", description)
                showSavedFeedback()
            }
        }
    }

    // ── Édition texte ──────────────────────────────────────────────────────────
    fun onTitreChange(titre: String)             { _titreFlow.value = titre }
    fun onDescriptionChange(description: String) { _descriptionFlow.value = description }

    // ── Statut / Urgence / Échéance ────────────────────────────────────────────
    fun updateStatutProjet(statut: Statut) {
        viewModelScope.launch { repository.updateStatut(projetId, "PROJET", statut.name) }
    }

    fun updateUrgenceProjet(urgence: Urgence) {
        viewModelScope.launch { repository.updateUrgence(projetId, "PROJET", urgence.name) }
    }

    fun updateEcheance(dateEcheance: Long?) {
        viewModelScope.launch { repository.updateEcheance(projetId, "PROJET", dateEcheance) }
    }

    // ── Photos ─────────────────────────────────────────────────────────────────
    fun addPhoto(uri: Uri, context: Context) {
        viewModelScope.launch {
            val path = MediaHelper.copyToPrivateStorage(context, uri, "covers")
            if (path != null) repository.addMedia(projetId, "PROJET", "PHOTO", path, "photo")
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
        viewModelScope.launch { repository.addListeChoixItem(projetId, "PROJET", libelle) }
    }

    fun updateListeChoixItem(itemId: Long, libelle: String) {
        viewModelScope.launch { repository.updateListeChoixItem(itemId, libelle) }
    }

    fun deleteListeChoixItem(itemId: Long) {
        viewModelScope.launch { repository.deleteListeChoixItem(itemId) }
    }

    // ── Objectifs ─────────────────────────────────────────────────────────────
    fun createObjectif(params: CreateNoteParams, photoUris: List<Uri>, context: Context) {
        viewModelScope.launch {
            val objectifId = repository.createObjectif(projetId, params)
            photoUris.forEach { uri ->
                val path = MediaHelper.copyToPrivateStorage(context, uri, "covers")
                if (path != null) repository.addMedia(objectifId, "OBJECTIF", "PHOTO", path, "photo")
            }
        }
    }

    fun updateStatutObjectif(objectifId: Long, statut: Statut) {
        viewModelScope.launch { repository.updateStatut(objectifId, "OBJECTIF", statut.name) }
    }

    fun deleteObjectif(objectifId: Long) {
        viewModelScope.launch { repository.deleteObjectif(objectifId) }
    }

    // ── Audio ──────────────────────────────────────────────────────────────────
    fun addAudio(path: String, nom: String, durationMs: Long) {
        viewModelScope.launch { repository.addAudio(projetId, "PROJET", path, nom, durationMs) }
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
