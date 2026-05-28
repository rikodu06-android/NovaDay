package com.novaday.app.domain.model

data class ValeurNumerique(
    val id: Long = 0,
    val parentId: Long,
    val parentType: String,
    val label: String,
    val valeur: Double,
    val unite: String = ""
)