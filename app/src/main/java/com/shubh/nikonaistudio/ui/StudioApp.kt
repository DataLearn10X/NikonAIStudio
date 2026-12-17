package com.shubh.nikonaistudio.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shubh.nikonaistudio.AppContainer
import com.shubh.nikonaistudio.ui.diagnostics.DiagnosticsRoute
import com.shubh.nikonaistudio.ui.editor.EditorRoute
import com.shubh.nikonaistudio.ui.home.HomeRoute

object Routes {
    const val HOME = "home"
    const val DIAGNOSTICS = "diagnostics"
    const val EDITOR = "editor"
    const val SESSION_ID = "sessionId"
    const val EDITOR_PATTERN = "$EDITOR/{$SESSION_ID}"

    fun editor(sessionId: String): String = "$EDITOR/$sessionId"
}

@Composable
fun StudioApp(container: AppContainer) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
    ) {
        composable(Routes.HOME) {
            HomeRoute(
                container = container,
                onOpenSession = { sessionId ->
                    navController.navigate(Routes.editor(sessionId))
                },
                onOpenDiagnostics = {
                    navController.navigate(Routes.DIAGNOSTICS)
                },
            )
        }
        composable(
            route = Routes.EDITOR_PATTERN,
            arguments = listOf(
                navArgument(Routes.SESSION_ID) { type = NavType.StringType },
            ),
        ) { entry ->
            val sessionId = entry.arguments?.getString(Routes.SESSION_ID).orEmpty()
            EditorRoute(
                container = container,
                sessionId = sessionId,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.DIAGNOSTICS) {
            DiagnosticsRoute(
                container = container,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
