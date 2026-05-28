package com.novaday.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.novaday.app.presentation.analytique.DashboardAnalytiqueScreen
import com.novaday.app.presentation.dashboard.DashboardScreen
import com.novaday.app.presentation.objectif.ObjectifScreen
import com.novaday.app.presentation.projet.ProjetScreen
import com.novaday.app.presentation.tache.TacheScreen

@Composable
fun NavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController    = navController,
        startDestination = Screen.Dashboard.route
    ) {

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onProjetClick              = { navController.navigate(Screen.Projet.createRoute(it)) },
                onDashboardAnalytiqueClick = { navController.navigate(Screen.DashboardAnalytique.route) }
            )
        }

        composable(Screen.DashboardAnalytique.route) {
            DashboardAnalytiqueScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route     = Screen.Projet.route,
            arguments = listOf(navArgument("projetId") { type = NavType.LongType })
        ) {
            ProjetScreen(
                onObjectifClick = { navController.navigate(Screen.Objectif.createRoute(it)) },
                onNavigateBack  = { navController.popBackStack() }
            )
        }

        composable(
            route     = Screen.Objectif.route,
            arguments = listOf(navArgument("objectifId") { type = NavType.LongType })
        ) {
            ObjectifScreen(
                onTacheClick   = { navController.navigate(Screen.Tache.createRoute(it)) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route     = Screen.Tache.route,
            arguments = listOf(navArgument("tacheId") { type = NavType.LongType })
        ) {
            TacheScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
