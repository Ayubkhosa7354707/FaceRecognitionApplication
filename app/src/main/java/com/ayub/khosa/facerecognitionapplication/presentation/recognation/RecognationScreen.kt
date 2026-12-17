package com.ayub.khosa.facerecognitionapplication.presentation.recognation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import java.util.concurrent.ExecutorService


@Composable
fun RecognationScreen(
    modifier: Modifier,
    navHostController: NavHostController,
    cameraExecutor: ExecutorService
) {

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Recognation Screen", style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.W600
            )
        )
    }

}