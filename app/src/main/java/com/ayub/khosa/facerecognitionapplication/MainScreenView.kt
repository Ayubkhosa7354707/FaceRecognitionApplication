package com.ayub.khosa.facerecognitionapplication

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ayub.khosa.facerecognitionapplication.navigation.AppNavigation
import org.opencv.core.Mat
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Composable
fun MainScreenView(modifier: Modifier ,) {



    val cameraExecutor: ExecutorService =
        remember { Executors.newSingleThreadExecutor() }
    AppNavigation(modifier, cameraExecutor)
}