package com.novaday.app.presentation.tache

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novaday.app.domain.model.NovaAudio
import com.novaday.app.domain.model.Categorie
import com.novaday.app.domain.model.Statut
import com.novaday.app.domain.model.Tache
import com.novaday.app.domain.model.Urgence
import com.novaday.app.domain.repository.NovaRepository
import com.novaday.app.util.MediaHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TacheUiState(
    val tache        : Tache? = null,
    val categories   : List<Categorie> = emptyList(),
    val audios       : List<NovaAudio> = emptyList(),
    val isLoading    : Boolean = true,
    val savedFeedback: Boolean = false
)

@OptIn(FlowPreview::class)
@HiltViewModel
class TacheViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: NovaRepository
) : ViewModel() {

    private val tacheId: Long = checkNotNull(savedStateHandle["tacheId"])

    private val _titreFlow       = MutableStateFlow<String?>(null)
    private val _descriptionFlow = MutableStateFlow<String?>(null)
    private val _savedFeedback   = MutableStateFlow(false)

    val uiState: StateFlow<TacheUiState> = combine(
        repository.getTacheDetail(tacheId),
        repository.getAllCategories(),
        repository.getAudiosByParent(tacheId, "TACHE"),
        _savedFeedback
    ) { tache, categories, audios, savedFeedback ->
        TacheUiState(
            tache         = tache,
            categories    = categories,
            audios        = audios,
            isLoading     = false,
            savedFeedback = savedFeedback
        )
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = TacheUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            _titreFlow
                .filterNotNull()
                .debounce(500)
                .collect { titre ->
                    if (titre.isNotBlank()) {
                        repository.updateTitre(tacheId, "TACHE", titre)
                        showSavedFeedback()
                    }
                }
        }
        viewModelScope.launch {
            _descriptionFlow
                .filterNotNull()
                .debounce(500)
                .collect { description ->
                    repository.updateDescription(tacheId, "TACHE", description)
                    showSavedFeedback()
                }
        }
    }

    // ── Édition texte ──────────────────────────────────────────────────────────
    fun onTitreChange(titre: String)             { _titreFlow.value = titre }
    fun onDescriptionChange(description: String) { _descriptionFlow.value = description }

    // ── Statut / Urgence / Échéance ────────────────────────────────────────────
    fun updateStatut(statut: Statut) {
        viewModelScope.launch { repository.updateStatut(tacheId, "TACHE", statut.name) }
    }

    fun updateUrgence(urgence: Urgence) {
        viewModelScope.launch { repository.updateUrgence(tacheId, "TACHE", urgence.name) }
    }

    fun updateEcheance(dateEcheance: Long?) {
        viewModelScope.launch { repository.updateEcheance(tacheId, "TACHE", dateEcheance) }
    }

    // ── Photos ─────────────────────────────────────────────────────────────────
    fun addPhoto(uri: Uri, context: Context) {
        viewModelScope.launch {
            val path = MediaHelper.copyToPrivateStorage(context, uri, "photos")
            if (path != null) {
                repository.addMedia(tacheId, "TACHE", "PHOTO", path, "photo")
            }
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
        viewModelScope.launch { repository.addListeChoixItem(tacheId, "TACHE", libelle) }
    }

    fun updateListeChoixItem(itemId: Long, libelle: String) {
        viewModelScope.launch { repository.updateListeChoixItem(itemId, libelle) }
    }

    fun deleteListeChoixItem(itemId: Long) {
        viewModelScope.launch { repository.deleteListeChoixItem(itemId) }
    }

    // ── Notes texte ────────────────────────────────────────────────────────────
    fun addNoteTexte(contenu: String) {
        viewModelScope.launch { repository.addNoteTexte(tacheId, "TACHE", contenu) }
    }

    fun updateNoteTexte(noteId: Long, contenu: String) {
        viewModelScope.launch { repository.updateNoteTexte(noteId, contenu) }
    }

    fun deleteNoteTexte(noteId: Long) {
        viewModelScope.launch { repository.deleteNoteTexte(noteId) }
    }

    // ── Audio ──────────────────────────────────────────────────────────────────
    fun addAudio(path: String, nom: String, durationMs: Long) {
        viewModelScope.launch { repository.addAudio(tacheId, "TACHE", path, nom, durationMs) }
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
