package com.novaday.app.presentation.dashboard

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novaday.app.domain.model.Categorie
import com.novaday.app.domain.model.Projet
import com.novaday.app.domain.model.Statut
import com.novaday.app.domain.repository.CreateNoteParams
import com.novaday.app.domain.repository.NovaRepository
import com.novaday.app.util.MediaHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val projets: List<Projet> = emptyList(),
    val tousLesProjets: List<Projet> = projets,    // ← AJOUTER — liste brute sans filtres
    val categories: List<Categorie> = emptyList(),
    val globalProgress: Float = 0f,
    val filtreCategorie: Long? = null,
    val jourFiltre: Long? = null,
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: NovaRepository
) : ViewModel() {

    private val _filtreCategorie = MutableStateFlow<Long?>(null)
    private val _jourFiltre      = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.getAllProjetsWithProgress(),
        repository.getAllCategories(),
        _filtreCategorie,
        _jourFiltre
    ) { projets, categories, filtreCategorie, jourFiltre ->

        // Filtre catégorie
        val filtresCat = if (filtreCategorie == null) projets
        else projets.filter { it.categorie?.id == filtreCategorie }

        // Filtre jour timeline
        val filtresJour = if (jourFiltre == null) filtresCat
        else filtresCat.filter { projet ->
            isSameDay(projet.createdAt, jourFiltre) ||
                    (projet.dateEcheance != null && isSameDay(projet.dateEcheance, jourFiltre))
        }

        val globalProgress = if (filtresJour.isEmpty()) 0f
        else filtresJour.map { it.progression }.average().toFloat()

        DashboardUiState(
            projets          = filtresJour,
            categories       = categories,
            globalProgress   = globalProgress,
            filtreCategorie  = filtreCategorie,
            jourFiltre       = jourFiltre,
            isLoading        = false
        )
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(isLoading = true)
    )

    fun setFiltreCategorie(categorieId: Long?) {
        _filtreCategorie.value = if (_filtreCategorie.value == categorieId) null else categorieId
    }

    fun setJourFiltre(timestamp: Long?) {
        _jourFiltre.value = if (_jourFiltre.value != null &&
            timestamp != null && isSameDay(_jourFiltre.value!!, timestamp)) null
        else timestamp
    }

    fun createProjet(params: CreateNoteParams, photoUris: List<Uri>, context: Context) {
        viewModelScope.launch {
            val projetId = repository.createProjet(params)
            photoUris.forEach { uri ->
                val path = MediaHelper.copyToPrivateStorage(context, uri, "covers")
                if (path != null) {
                    repository.addMedia(projetId, "PROJET", "PHOTO", path, "photo")
                }
            }
        }
    }

    fun deleteProjet(projetId: Long)     = viewModelScope.launch { repository.deleteProjet(projetId) }
    fun cloturerProjet(projetId: Long)   = viewModelScope.launch { repository.cloturerProjet(projetId) }

    fun deleteMedia(mediaId: Long) {
        viewModelScope.launch { repository.deleteMedia(mediaId) }
    }

    fun updateStatutProjet(projetId: Long, statut: Statut) {
        viewModelScope.launch { repository.updateStatut(projetId, "PROJET", statut.name) }
    }
    private fun isSameDay(ts1: Long, ts2: Long): Boolean {
        val c1 = java.util.Calendar.getInstance().apply { timeInMillis = ts1 }
        val c2 = java.util.Calendar.getInstance().apply { timeInMillis = ts2 }
        return c1.get(java.util.Calendar.YEAR)         == c2.get(java.util.Calendar.YEAR) &&
                c1.get(java.util.Calendar.DAY_OF_YEAR)  == c2.get(java.util.Calendar.DAY_OF_YEAR)
    }
}