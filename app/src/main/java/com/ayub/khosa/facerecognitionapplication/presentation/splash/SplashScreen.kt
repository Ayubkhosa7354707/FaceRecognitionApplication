package com.ayub.khosa.facerecognitionapplication.presentation.splash





import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import com.ayub.khosa.facerecognitionapplication.navigation.AppRoutes
import kotlinx.coroutines.delay
import java.util.concurrent.ExecutorService


@Composable
fun SplashScreen(
    modifier: Modifier,
    navController: NavHostController,
) {



    LaunchedEffect(key1 = true) {
        delay(200)
         navController.navigate(AppRoutes.Selection.fullRoute)  {
            popUpTo(AppRoutes.Splash.fullRoute) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Face Recognition Application", style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.W600
            )
        )
    }



}