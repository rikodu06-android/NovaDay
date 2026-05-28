package com.novaday.app.presentation.analytique

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novaday.app.domain.model.Categorie
import com.novaday.app.domain.model.Projet
import com.novaday.app.domain.repository.NovaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class AnalytiqueUiState(
    val projets: List<Projet> = emptyList(),
    val tousLesProjets: List<Projet> = emptyList(), // ← AJOUTER
    val categories: List<Categorie> = emptyList(),
    val globalProgress: Float = 0f,
    val totalValeurs: Double = 0.0,
    val phraseMotivante: String = "",
    val insights: List<String> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardAnalytiqueViewModel @Inject constructor(
    private val repository: NovaRepository
) : ViewModel() {

    val uiState: StateFlow<AnalytiqueUiState> = combine(
        repository.getAllProjetsWithProgress(),
        repository.getAllCategories()
    ) { projets, categories ->

        val globalProgress = if (projets.isEmpty()) 0f
        else projets.map { it.progression }.average().toFloat()

        AnalytiqueUiState(
            projets          = projets,
            categories       = categories,
            globalProgress   = globalProgress,
            phraseMotivante  = buildPhrase(globalProgress, projets),
            insights         = buildInsights(projets),
            isLoading        = false
        )
    }.stateIn(
        scope        = viewModelScope,
        started      = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalytiqueUiState(isLoading = true)
    )

    private fun buildPhrase(progress: Float, projets: List<Projet>): String = when {
        projets.isEmpty()  -> "L'univers attend ta première étoile ✨"
        progress == 0f     -> "Chaque voyage commence par un premier pas 🚀"
        progress < 0.25f   -> "Les étoiles s'alignent… Continue ! 🌌"
        progress < 0.5f    -> "Tu es sur la bonne orbite ⚡"
        progress < 0.75f   -> "La constellation prend forme, tu es brillant(e) 🌟"
        progress < 1f      -> "Plus que quelques étoiles à allumer ! 🔥"
        else               -> "Univers complété. Tu es une supernova ! ✦"
    }

    private fun buildInsights(projets: List<Projet>): List<String> {
        val insights = mutableListOf<String>()

        val coincés = projets.filter { it.statut.name == "COINCE" }
        if (coincés.isNotEmpty()) {
            insights.add("⚠️ ${coincés.size} projet${if (coincés.size > 1) "s" else ""} coincé${if (coincés.size > 1) "s" else ""} : ${coincés.joinToString { it.titre }}")
        }

        val critiques = projets.filter { it.urgence.name == "CRITIQUE" }
        if (critiques.isNotEmpty()) {
            insights.add("🔴 ${critiques.size} projet${if (critiques.size > 1) "s" else ""} critique${if (critiques.size > 1) "s" else ""} nécessite${if (critiques.size == 1) "" else "nt"} ton attention")
        }

        val enRetard = projets.filter {
            it.dateEcheance != null && it.dateEcheance < System.currentTimeMillis() && it.progression < 1f
        }
        if (enRetard.isNotEmpty()) {
            insights.add("📅 ${enRetard.size} projet${if (enRetard.size > 1) "s" else ""} en retard sur l'échéance")
        }

        val termines = projets.filter { it.progression >= 1f }
        if (termines.isNotEmpty()) {
            insights.add("✅ ${termines.size} projet${if (termines.size > 1) "s" else ""} complété${if (termines.size > 1) "s" else ""} — Félicitations !")
        }

        if (insights.isEmpty() && projets.isNotEmpty()) {
            insights.add("✨ Tout est en ordre dans ton univers NovaDay")
        }

        return insights
    }
}