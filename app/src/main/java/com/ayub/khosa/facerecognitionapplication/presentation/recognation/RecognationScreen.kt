package com.ayub.khosa.facerecognitionapplication.presentation.recognation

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
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import java.util.concurrent.ExecutorService
import android.util.Size
import androidx.activity.compose.BackHandler
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ayub.khosa.facerecognitionapplication.presentation.recognation.analyser.SFaceAnalyzer
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils


@Composable
fun RecognationScreen(
    modifier: Modifier,
    cameraExecutor: ExecutorService,
    onNavigateBack: () -> Boolean,
) {

    val viewModel: RecognationScreenViewModel = hiltViewModel()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var linearZoom by remember { mutableFloatStateOf(0f) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_FRONT) }
    val uiState by viewModel.uiState.collectAsState()
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }


    val detector = remember { OpenCvUtils.initFaceDetector(context) }
    val recognizer = remember { OpenCvUtils.initRecognizerSF(context) }


    var registeredFaces = uiState.dbuserslist

    PrintLogs.printInfo("registeredFaces size -> " + registeredFaces.size)
    registeredFaces.forEach {   user ->
            PrintLogs.printInfo("registeredFaces -> name=${user.name}, mat=${user.facesMat}")

    }
    fun unbindCameraProvider() {
        PrintLogs.printInfo("RecognationScreen unbindCameraProvider")
        cameraProvider?.let { provider ->
            provider.unbindAll()
        }
        cameraProvider = null
    }
    fun rebindCameraProvider() {

        val resolutionSelector = ResolutionSelector.Builder().setAspectRatioStrategy(
            AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY
        ).setResolutionStrategy(
            ResolutionStrategy(
//                android.util.Size(1920, 1080), // Target resolution
//                Size(1280, 720),
                Size(1280, 720),
                ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
            )
        ).build()


        val imageAnalysis = ImageAnalysis.Builder().setResolutionSelector(resolutionSelector)
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
            .also { analysis ->
                if (detector != null && recognizer != null) {
                    analysis.setAnalyzer(
                        cameraExecutor, SFaceAnalyzer(
                            detector,
                            facerecognizer = recognizer,
                            faceregisteredFaces = registeredFaces
                        ) {   bitmap ->
                            viewModel.setBitmap(bitmap)
                        })
                } else {
                    PrintLogs.printE("FaceDetector or FaceRecognizer is null in RecognationScreen")
                }
            }


        cameraProvider?.let { provider ->


            val cameraSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
            var useCaseGroup: UseCaseGroup = UseCaseGroup.Builder().addUseCase(imageAnalysis)

                .build()

            try {
                provider.unbindAll()
                if (provider.hasCamera(cameraSelector)) {
                    val camera = provider.bindToLifecycle(
                        lifecycleOwner, cameraSelector, useCaseGroup
                    )
                    val cameraInfo = (camera as androidx.camera.core.Camera).cameraInfo
                    val cameraControl = (camera as androidx.camera.core.Camera).cameraControl

                    PrintLogs.printInfo("rebindCameraProvider cameraControl is ok ")
                    cameraControl!!.setLinearZoom(linearZoom)

                }
            } catch (e: Exception) {
                PrintLogs.printInfo("Failed to bind camera: ${e.message}")
            }
        }
    }
    LaunchedEffect(lifecycleOwner) {
        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()
            rebindCameraProvider()
            linearZoom = 0.001F
        }, cameraExecutor)
    }
    // Clean up executor when screen leaves composition
    DisposableEffect(lifecycleOwner) {
        cameraProviderFuture.addListener({
            cameraProvider = cameraProviderFuture.get()
            rebindCameraProvider()
            linearZoom = 0.001F
        }, cameraExecutor)
        onDispose {
            unbindCameraProvider()
        }
    }
    LaunchedEffect(lensFacing) {
        rebindCameraProvider()
    }

    LaunchedEffect(Unit) {
        cameraProvider = ProcessCameraProvider.awaitInstance(context)
        rebindCameraProvider()
    }
    LaunchedEffect(linearZoom) {
        rebindCameraProvider()
    }
    BackHandler() {
        onNavigateBack()
    }

    Column(modifier = modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            uiState.bitmap?.let { bitmap ->
                PrintLogs.printInfo("in composer bitmap -> width " + bitmap.width + " height " + bitmap.height)
                Image(
                    bitmap = bitmap!!.asImageBitmap(),
                    "bitmap ",
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                )
            }
        }

        Box(modifier) {
            Column(modifier = Modifier.align(Alignment.BottomCenter)) {
                Row {
                    Slider(
                        value = linearZoom, onValueChange = { newValue ->
                            linearZoom = newValue
                        }, valueRange = 0f..1f
                    )
                }
                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        shape = RectangleShape,
                        onClick = {
                            PrintLogs.printInfo("Camera Change 98front and 99back -> $lensFacing")
                            if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                lensFacing = CameraSelector.LENS_FACING_FRONT
                            } else {
                                if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                                    lensFacing = CameraSelector.LENS_FACING_BACK
                                }
                            }
                            PrintLogs.printInfo("Camera Change 98front and 99back to -> $lensFacing")
                        },
                        modifier = Modifier.width(200.dp),
                    ) {
                        Text(
                            text = "Camera Change",
                            style = TextStyle(
                                color = Color.Blue,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Light,
                                fontFamily = FontFamily.Serif
                            ),
                        )
                    }
                    Text(
                        text = " registeredFaces.size --  " + registeredFaces.size,
                        color = Color.Red ,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            rebindCameraProvider()
                        }
                    )
                }

            }
        }
    }

}



