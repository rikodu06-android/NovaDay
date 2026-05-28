package com.novaday.app.domain.model

data class Categorie(
    val id: Long = 0,
    val nom: String,
    val couleurHex: String,
    val emoji: String = "",
    val predefined: Boolean = false
)