package com.ayub.khosa.facerecognitionapplication.presentation.splash





import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.ayub.khosa.facerecognitionapplication.navigation.AppRoutes
import com.ayub.khosa.facerecognitionapplication.presentation.selection.SelectionScreenViewModel
import kotlinx.coroutines.delay
import org.opencv.core.Mat


@Composable
fun SplashScreen(
    modifier: Modifier,
    onNavigateToSelection: () -> Unit,
) {


    val viewModel: SplashScreenViewModel = hiltViewModel()

    LaunchedEffect(key1 = true) {
        delay(200)

        onNavigateToSelection()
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