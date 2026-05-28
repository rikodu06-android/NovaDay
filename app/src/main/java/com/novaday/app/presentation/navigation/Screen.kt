package com.novaday.app.presentation.navigation

sealed class Screen(val route: String) {
    data object Dashboard           : Screen("dashboard")
    data object DashboardAnalytique : Screen("dashboard_analytique")

    data object Projet : Screen("projet/{projetId}") {
        fun createRoute(projetId: Long) = "projet/$projetId"
    }

    data object Objectif : Screen("objectif/{objectifId}") {
        fun createRoute(objectifId: Long) = "objectif/$objectifId"
    }

    data object Tache : Screen("tache/{tacheId}") {
        fun createRoute(tacheId: Long) = "tache/$tacheId"
    }
}
