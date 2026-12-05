package com.motionprompt.byok.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.motionprompt.byok.ui.home.HomeScreen
import com.motionprompt.byok.ui.workspace.WorkspaceScreen
import java.net.URLEncoder

private object Routes {
    const val HOME = "home"
    const val WORKSPACE = "workspace/{projectId}"

    fun workspace(projectId: String): String {
        val encoded = URLEncoder.encode(projectId, Charsets.UTF_8.name())
        return "workspace/$encoded"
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
            )
        }
    }
}
