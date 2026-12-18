package com.ayub.khosa.facerecognitionapplication.presentation.recognation

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import com.ayub.khosa.facerecognitionapplication.presentation.recognation.analyser.SFaceAnalyzer
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import java.util.concurrent.ExecutorService


import android.util.Log
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils


@SuppressLint("RememberReturnType")
@Composable
fun RecognationScreen(
    modifier: Modifier,
    navHostController: NavHostController,
    cameraExecutor: ExecutorService,
) {

    val viewModel: RecognationScreenViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()


    var registeredFaces by remember { mutableStateOf(uiState.registeredFaces) }

    PrintLogs.printInfo("registeredFaces size -> " + registeredFaces.size)
    registeredFaces.forEach { map ->
        map.forEach { (name, mat) ->
            PrintLogs.printInfo("registeredFaces -> name=$name, mat=$mat")
        }
    }


    val context = LocalContext.current


    val lifecycleOwner = LocalLifecycleOwner.current
    //  var recognizedUser by remember { mutableStateOf("Scanning...") }


    // 2. UI State for the currently recognized person
    var matchedName: String? by remember { mutableStateOf("Scanning...") }


    val detector = remember { OpenCvUtils.initFaceDetector(context) }
    val recognizer = remember { OpenCvUtils.initRecognizerSF(context) }


    // 4. Keep analyzer updated if registeredFaces changes without restarting the camera

    val faceAnalyzer: SFaceAnalyzer = remember(registeredFaces) {
        (if (detector != null && recognizer != null  ) {
            SFaceAnalyzer(context, detector, recognizer, registeredFaces, { name, score ->
                matchedName = name
                PrintLogs.printInfo("recognizedUser: " + "$name (${String.format("%.2f", score)})")
            })
        } else {
            null
        }) as SFaceAnalyzer
    }
    // Clean up executor when screen leaves composition
    DisposableEffect(Unit) {
        onDispose {
            cameraExecutor.shutdown()
            faceAnalyzer.close() // Release OpenCV FaceDetectorYN / FaceRecognizerSF if needed
        }
    }



    Box(modifier = modifier.fillMaxSize()) {

        // CameraX Preview
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()

                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                    val resolutionSelector = ResolutionSelector.Builder().setAspectRatioStrategy(
                        AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY
                    ).setResolutionStrategy(
                        ResolutionStrategy(
//                android.util.Size(1920, 1080), // Target resolution
                            Size(1280, 720), // Target resolution
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    ).build()
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setResolutionSelector(resolutionSelector)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also {
                            it.setAnalyzer(cameraExecutor, faceAnalyzer)
                        }

                    try {
                        cameraProvider.unbindAll()

                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_FRONT_CAMERA, // Switch to DEFAULT_BACK_CAMERA if needed
                                preview,
                                imageAnalysis
                            )


                    } catch (e: Exception) {
                        Log.e("FaceRecognitionScreen", "Camera binding failed", e)
                    }
                }, ContextCompat.getMainExecutor(ctx))

                previewView
            }
        )

        // Recognition Status Banner Overlay
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            Text(
                text = "" + matchedName,
                color = if (matchedName != "Unknown" && matchedName != "Scanning...") Color.Green else Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }


}