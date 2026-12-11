package com.sergiocv.mygymapp.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.sergiocv.mygymapp.ui.catalog.CatalogScreen
import com.sergiocv.mygymapp.ui.catalog.CatalogViewModel
import com.sergiocv.mygymapp.ui.credits.CreditsScreen
import com.sergiocv.mygymapp.ui.detail.ExerciseDetailScreen
import com.sergiocv.mygymapp.ui.detail.ExerciseDetailViewModel
import kotlinx.serialization.Serializable

// Rutas de la navegación. @Serializable: Navigation las convierte en la "dirección" de cada
// pantalla, con sus argumentos tipados (nada de construir rutas con texto a mano).

@Serializable
data object CatalogRoute

@Serializable
data class ExerciseDetailRoute(val exerciseId: String)

@Serializable
data object CreditsRoute

/** Raíz de la interfaz: el NavHost decide qué pantalla se ve y gestiona el botón Atrás. */
@Composable
fun MyGymApp() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = CatalogRoute) {
        composable<CatalogRoute> {
            CatalogScreen(
                viewModel = viewModel(factory = CatalogViewModel.Factory),
                onExerciseClick = { id -> navController.navigate(ExerciseDetailRoute(id)) },
                onCreditsClick = { navController.navigate(CreditsRoute) },
            )
        }
        composable<ExerciseDetailRoute> { entry ->
            val route = entry.toRoute<ExerciseDetailRoute>()
            ExerciseDetailScreen(
                viewModel = viewModel(factory = ExerciseDetailViewModel.factory(route.exerciseId)),
                onBack = { navController.popBackStack() },
            )
        }
        composable<CreditsRoute> {
            CreditsScreen(onBack = { navController.popBackStack() })
        }
    }
}
