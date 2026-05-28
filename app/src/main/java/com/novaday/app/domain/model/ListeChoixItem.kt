package com.novaday.app.domain.model

data class ListeChoixItem(
    val id: Long = 0,
    val parentId: Long,
    val parentType: String,
    val libelle: String,
    val coche: Boolean = false,
    val ordre: Int = 0
)