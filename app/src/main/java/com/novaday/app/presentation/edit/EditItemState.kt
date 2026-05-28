package com.novaday.app.presentation.edit

import android.net.Uri
import com.novaday.app.domain.model.Statut
import com.novaday.app.domain.model.Urgence

enum class ItemLevel(val label: String, val emoji: String) {
    PROJET("Projet", "🌌"),
    OBJECTIF("Objectif", "⭐"),
    TACHE("Tâche", "✦")
}

enum class ContentType(val label: String, val icon: String) {
    TEXT("Texte", "📝"),
    PHOTOS("Photos", "🖼️"),
    CHECKLIST("Liste", "☑️")
}

data class ChecklistItemUi(
    val id: Long = System.nanoTime(),
    val text: String = "",
    val isChecked: Boolean = false
)

data class EditSheetState(
    val itemLevel: ItemLevel = ItemLevel.PROJET,
    val itemId: Long = -1L,
    val titre: String = "",
    val statut: Statut = Statut.DEBUT,
    val urgence: Urgence = Urgence.FAIBLE,
    val contentType: ContentType = ContentType.TEXT,
    val texte: String = "",
    val photos: List<Uri> = emptyList(),
    val checklist: List<ChecklistItemUi> = emptyList(),
    val newChecklistText: String = "",
    val isLoading: Boolean = true,
    val isDismissed: Boolean = false,
    val showDeleteConfirm: Boolean = false,
    val error: String? = null
)

sealed class EditSheetEvent {
    data class TitreChanged(val value: String) : EditSheetEvent()
    data class StatutChanged(val statut: Statut) : EditSheetEvent()
    data class UrgenceChanged(val urgence: Urgence) : EditSheetEvent()
    data class ContentTypeChanged(val type: ContentType) : EditSheetEvent()
    data class TexteChanged(val value: String) : EditSheetEvent()
    data class PhotoAdded(val uri: Uri) : EditSheetEvent()
    data class PhotoRemoved(val uri: Uri) : EditSheetEvent()
    data class NewChecklistTextChanged(val value: String) : EditSheetEvent()
    data class ChecklistItemAdded(val text: String) : EditSheetEvent()
    data class ChecklistItemToggled(val id: Long) : EditSheetEvent()
    data class ChecklistItemRemoved(val id: Long) : EditSheetEvent()
    object Save : EditSheetEvent()
    object Archive : EditSheetEvent()
    object RequestDelete : EditSheetEvent()
    object ConfirmDelete : EditSheetEvent()
    object CancelDelete : EditSheetEvent()
    object CreateSubItem : EditSheetEvent()
}