package com.novaday.app.domain.model

data class Projet(
    val id: Long = 0,
    val titre: String,
    val description: String = "",
    val couleurIndex: Int = 0,
    val objectifs: List<Objectif> = emptyList(),
    val urgence: Urgence = Urgence.FAIBLE,
    val statut: Statut = Statut.DEBUT,
    val categorie: Categorie? = null,
    val dateEcheance: Long? = null,
    val photoCouverturePath: String? = null,
    val cloture: Boolean = false,
    val medias: List<Media> = emptyList(),
    val listeChoix: List<ListeChoixItem> = emptyList(),
    val notes: List<NoteTexte> = emptyList(),
    val valeurs: List<ValeurNumerique> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
) {
    /**
     * Si le projet a des objectifs → moyenne de leurs progressions (cascade statut)
     * Sinon → progression propre du projet (son statut)
     */
    val progression: Float
        get() = if (objectifs.isEmpty()) statut.toProgression()
        else objectifs.map { it.progression }.average().toFloat()

    val tachesCompleted: Int get() = objectifs.sumOf { it.tachesCompleted }
    val tachesTotal: Int     get() = objectifs.sumOf { it.tachesTotal }
}