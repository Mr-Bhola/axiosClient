package com.mediaclient.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mediaclient.presentation.home.HomeScreen
import com.mediaclient.presentation.login.LoginScreen
import com.mediaclient.presentation.login.LoginViewModel
import com.mediaclient.presentation.image.ImageDetailScreen
import com.mediaclient.presentation.scene.SceneDetailScreen
import com.mediaclient.presentation.splash.SplashScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "splash") {
        composable("splash") {
            SplashScreen(navController)
        }

        composable("login") {
            LoginScreen(navController)
        }

        composable("home") {
            HomeScreen(navController)
        }

        composable(
            route = "scene/{sceneId}",
            arguments = listOf(navArgument("sceneId") { type = NavType.StringType })
        ) { backStackEntry ->
            SceneDetailScreen(navController)
        }

        composable(
            route = "image/{imageId}",
            arguments = listOf(navArgument("imageId") { type = NavType.StringType })
        ) { backStackEntry ->
            ImageDetailScreen(navController)
        }
    }
}
