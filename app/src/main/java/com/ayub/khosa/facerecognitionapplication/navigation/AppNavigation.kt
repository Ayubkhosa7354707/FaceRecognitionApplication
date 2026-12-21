package com.ayub.khosa.facerecognitionapplication.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ayub.khosa.facerecognitionapplication.presentation.recognation.RecognationScreen
import com.ayub.khosa.facerecognitionapplication.presentation.selection.SelectionScreen
import com.ayub.khosa.facerecognitionapplication.presentation.settings.SettingScreen
import com.ayub.khosa.facerecognitionapplication.presentation.splash.SplashScreen
import com.ayub.khosa.facerecognitionapplication.presentation.training.TrainingScreen
import java.util.concurrent.ExecutorService


@Composable
fun AppNavigation(modifier: Modifier, cameraExecutor: ExecutorService) {

    val navHostController = rememberNavController()
    CompositionLocalProvider(
        LocalNavigator provides navHostController
    ) {

        NavHost(navController = navHostController, startDestination = AppRoutes.Splash.fullRoute) {

            composable(AppRoutes.Splash.fullRoute) {
                SplashScreen(
                    modifier,
                    onNavigateToSelection = {
                        navHostController.popBackStack()
                        navHostController.navigate(AppRoutes.Selection.fullRoute)
                    })
            }
            composable(AppRoutes.Selection.fullRoute) {
                SelectionScreen(
                    modifier,
                    onNavigateToTraning = { navHostController.navigate(AppRoutes.Traning.fullRoute) },
                    onNavigateToRecognation = {
                        navHostController.navigate(AppRoutes.Recognation.fullRoute)
                    },
                    onNavigateToSetting = {
                        navHostController.navigate(AppRoutes.Setting.fullRoute)
                    },
                )
            }
            composable(AppRoutes.Traning.fullRoute) {
                TrainingScreen(modifier, onNavigateToRecognation = {
                    navHostController.popBackStack()
                    navHostController.navigate(AppRoutes.Recognation.fullRoute)
                },onNavigateBack = {
                    // Safely pop the back stack
                    navHostController.popBackStack()
                }, cameraExecutor = cameraExecutor)
            }
            composable(AppRoutes.Recognation.fullRoute) {
                RecognationScreen(modifier  ,onNavigateBack = { 
                    navHostController.popBackStack()
                }, cameraExecutor = cameraExecutor)
            }
            composable(AppRoutes.Setting.fullRoute) {
                SettingScreen(modifier  ,onNavigateBack = {
                    navHostController.popBackStack()
                })
            }
        }
    }
}

