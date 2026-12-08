package com.motionprompt.byok.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.motionprompt.byok.ui.bridge.GeminiBridgeScreen
import com.motionprompt.byok.ui.home.HomeScreen
import com.motionprompt.byok.ui.workspace.WorkspaceScreen
import java.net.URLEncoder

private object Routes {
    const val HOME = "home"
    const val WORKSPACE = "workspace/{projectId}"
    const val GEMINI_BRIDGE = "gemini_bridge?repolishProjectId={repolishProjectId}"

    fun workspace(projectId: String): String {
        val encoded = URLEncoder.encode(projectId, Charsets.UTF_8.name())
        return "workspace/$encoded"
    }

    fun geminiBridge(repolishProjectId: String? = null): String {
        return if (repolishProjectId.isNullOrBlank()) {
            "gemini_bridge"
        } else {
            val encoded = URLEncoder.encode(repolishProjectId, Charsets.UTF_8.name())
            "gemini_bridge?repolishProjectId=$encoded"
        }
    }
}

@Composable
fun MotionPromptNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
    ) {
        composable(route = Routes.HOME) {
            HomeScreen(
                onOpenProject = { projectId ->
                    navController.navigate(Routes.workspace(projectId))
                },
                onOpenGeminiBridge = {
                    navController.navigate(Routes.geminiBridge())
                },
            )
        }

        composable(
            route = Routes.WORKSPACE,
            arguments = listOf(
                navArgument("projectId") { type = NavType.StringType },
            ),
        ) {
            WorkspaceScreen(
                onNavigateBack = { navController.popBackStack() },
                onOpenGeminiBridgeForRePolish = { projectId ->
                    navController.navigate(Routes.geminiBridge(projectId))
                },
            )
        }

        composable(
            route = Routes.GEMINI_BRIDGE,
            arguments = listOf(
                navArgument("repolishProjectId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) {
            GeminiBridgeScreen(
                onNavigateBack = { navController.popBackStack() },
                onOpenProject = { projectId ->
                    navController.navigate(Routes.workspace(projectId)) {
                        popUpTo(Routes.HOME)
                    }
                },
            )
        }
    }
}
