package com.ayub.khosa.facerecognitionapplication.presentation.splash


import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.delay


@Composable
fun SplashScreen(
    modifier: Modifier,
    onNavigateToSelection: () -> Unit,
) {


    val viewModel: SplashScreenViewModel = hiltViewModel()

    LaunchedEffect(key1 = true) {
        delay(2000)

        onNavigateToSelection()

    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Face Recognition Application",
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.W600
            )
        )
    }

}