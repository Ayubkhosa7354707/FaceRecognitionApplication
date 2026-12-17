package com.ayub.khosa.facerecognitionapplication.presentation.training

import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.UseCaseGroup
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.lifecycle.awaitInstance
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavHostController
import com.ayub.khosa.facerecognitionapplication.navigation.AppRoutes
import com.ayub.khosa.facerecognitionapplication.presentation.training.analyser.MyImageAnalyzer
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import java.util.concurrent.ExecutorService

@Composable
fun TrainingScreen(
    modifier: Modifier,
    navController: NavHostController,
    cameraExecutor: ExecutorService
) {

    val viewModel: TrainingScreenViewModel = hiltViewModel()
    var linearZoom by remember { mutableFloatStateOf(0f) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_FRONT) }
    val uiState by viewModel.uiState.collectAsState()
    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    val localContext = LocalContext.current
    val faceDetector = OpenCvUtils.initFaceDetector(localContext)
    var nextscreen by rememberSaveable { mutableStateOf(false) }

    fun rebindCameraProvider() {

        val resolutionSelector = ResolutionSelector.Builder().setAspectRatioStrategy(
            AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY
        ).setResolutionStrategy(
            ResolutionStrategy(
//                android.util.Size(1920, 1080), // Target resolution
                Size(1920, 1080), // Target resolution
                ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
            )
        ).build()


        val imageAnalysis = ImageAnalysis.Builder()
            .setResolutionSelector(resolutionSelector)
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
            .also { analysis ->



                analysis.setAnalyzer(
                    cameraExecutor,
                    MyImageAnalyzer(faceDetector) { bitmap ->
                        viewModel.setBitmap(bitmap)
                    }
                )


            }


        cameraProvider?.let { provider ->


            val cameraSelector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
            var useCaseGroup: UseCaseGroup = UseCaseGroup.Builder().addUseCase(imageAnalysis)
                //  .addUseCase(preview)
                .build()

            try {
                provider.unbindAll()
                if (provider.hasCamera(cameraSelector)) {
                    val camera = provider.bindToLifecycle(
                        localContext as LifecycleOwner, cameraSelector, useCaseGroup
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
    LaunchedEffect(Unit) {
        cameraProvider = ProcessCameraProvider.awaitInstance(localContext)
        rebindCameraProvider()
    }

    LaunchedEffect(lensFacing) {
        rebindCameraProvider()
    }

    LaunchedEffect(linearZoom) {
        rebindCameraProvider()
    }

    Column(modifier = modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            uiState.bitmap?.let { bitmap ->
                PrintLogs.printInfo("in composer bitmap -> width " + bitmap.width + " height " + bitmap.height)
                Image(
                    bitmap = bitmap!!.asImageBitmap(), "bitmap ", modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                )
            }


        }

        Box {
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


                    if (nextscreen) {
                        OutlinedButton(
                            shape = RectangleShape,
                            onClick = {
                                navController.navigate(AppRoutes.Traning.fullRoute)
                            },
                            modifier = Modifier.width(200.dp),
                        ) {
                            Text(
                                text = "Next",
                                style = TextStyle(
                                    color = Color.Blue,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Light,
                                    fontFamily = FontFamily.Serif
                                ),
                            )
                        }
                    }


                }
            }
        }

    }


}



