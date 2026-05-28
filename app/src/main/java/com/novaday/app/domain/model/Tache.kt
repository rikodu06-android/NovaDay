package com.novaday.app.domain.model

data class Tache(
    val id: Long = 0,
    val objectifId: Long,
    val titre: String,
    val description: String = "",
    val completed: Boolean = false,   // conservé pour compatibilité, mais n'impacte plus le %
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
    /** Progression pilotée uniquement par le statut */
    val progression: Float get() = statut.toProgression()
}