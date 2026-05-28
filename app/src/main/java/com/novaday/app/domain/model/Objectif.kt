package com.novaday.app.domain.model

data class Objectif(
    val id: Long = 0,
    val projetId: Long,
    val titre: String,
    val description: String = "",
    val taches: List<Tache> = emptyList(),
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
     * Si l'objectif a des tâches → moyenne de leurs progressions (statut)
     * Sinon → progression propre de l'objectif (son statut)
     */
    val progression: Float
        get() = if (taches.isEmpty()) statut.toProgression()
        else taches.map { it.progression }.average().toFloat()

    val tachesCompleted: Int get() = taches.count { it.statut == Statut.FIN }
    val tachesTotal: Int     get() = taches.size
}