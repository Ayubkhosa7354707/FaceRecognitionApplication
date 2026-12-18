package com.ayub.khosa.facerecognitionapplication.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ayub.khosa.facerecognitionapplication.presentation.recognation.RecognationScreen
import com.ayub.khosa.facerecognitionapplication.presentation.recognation.RecognationScreenViewModel
import com.ayub.khosa.facerecognitionapplication.presentation.selection.SelectionScreen
import com.ayub.khosa.facerecognitionapplication.presentation.splash.SplashScreen
import com.ayub.khosa.facerecognitionapplication.presentation.training.TrainingScreen
import org.opencv.core.Mat
import java.util.concurrent.ExecutorService


@Composable
fun AppNavigation(modifier: Modifier, cameraExecutor: ExecutorService ,) {

//    val viewModel: RecognationScreenViewModel = hiltViewModel()
    val navHostController = rememberNavController()
    CompositionLocalProvider(
        LocalNavigator provides navHostController
    ) {

        NavHost(navController = navHostController, startDestination = AppRoutes.Splash.fullRoute) {

            composable(AppRoutes.Splash.fullRoute) {
                SplashScreen(modifier , navHostController )
            }
            composable(AppRoutes.Selection.fullRoute) {
                SelectionScreen(modifier , navHostController )
            }
            composable(AppRoutes.Traning.fullRoute) {
                TrainingScreen(modifier,navHostController , cameraExecutor)
            }
            composable(AppRoutes.Recognation.fullRoute) {
                RecognationScreen(modifier,navHostController, cameraExecutor,)
            }


        }
    }


}