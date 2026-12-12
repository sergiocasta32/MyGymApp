package com.sergiocv.mygymapp.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.sergiocv.mygymapp.ui.auth.AuthUiState
import com.sergiocv.mygymapp.ui.auth.AuthViewModel
import com.sergiocv.mygymapp.ui.auth.LoginScreen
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

/**
 * Raíz de la interfaz: sin sesión, el login; con sesión, la app.
 * Al cerrar sesión se vuelve al login solo, porque AuthViewModel escucha a Firebase.
 */
@Composable
fun MyGymApp() {
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    when (val state = authState) {
        AuthUiState.Loading -> Box(Modifier.fillMaxSize()) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
        is AuthUiState.SignedOut -> LoginScreen(error = state.error, onSignIn = authViewModel::signIn)
        is AuthUiState.SignedIn -> SignedInApp()
    }
}

/** La app con sesión: el NavHost decide qué pantalla se ve y gestiona el botón Atrás. */
@Composable
private fun SignedInApp() {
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
