package com.ayub.khosa.facerecognitionapplication.presentation.training

import android.graphics.Bitmap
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.ayub.khosa.facerecognitionapplication.presentation.training.analyser.MyImageAnalyzer
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import java.util.concurrent.ExecutorService
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.*
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.SCALE
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.extractFaceFeature
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Rect
import org.opencv.imgproc.Imgproc
import kotlin.math.roundToInt

@Composable
fun TrainingScreen(
    modifier: Modifier,
    cameraExecutor: ExecutorService,
    onNavigateToRecognation: () -> Unit,
    onNavigateBack: () -> Boolean
) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val viewModel: TrainingScreenViewModel = hiltViewModel()
    var linearZoom by remember { mutableFloatStateOf(0f) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_FRONT) }
    val uiState by viewModel.uiState.collectAsState()

    var cameraProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }

    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }


    val faceDetector = remember { OpenCvUtils.initFaceDetector(context) }
    val recognizer = remember { OpenCvUtils.initRecognizerSF(context) }
    var cropedfaceimageBmp: Bitmap? by remember { mutableStateOf<Bitmap?>(null) }
    var faceFeature: Mat by remember { mutableStateOf<Mat>(Mat()) }
    val usernameState = rememberTextFieldState()
    var showDialog by remember { mutableStateOf(false) }
    var saveit by remember { mutableStateOf(false) }

    fun unbindCameraProvider() {
        PrintLogs.printInfo("TraningScreen unbindCameraProvider")
        cameraProvider?.let { provider ->
            provider.unbindAll()
        }
    }

    fun rebindCameraProvider() {

        val resolutionSelector = ResolutionSelector.Builder().setAspectRatioStrategy(
            AspectRatioStrategy.RATIO_16_9_FALLBACK_AUTO_STRATEGY
        ).setResolutionStrategy(
            ResolutionStrategy(
//                android.util.Size(1920, 1080), // Target resolution
                android.util.Size(1280, 720), // Target resolution
                ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
            )
        ).build()


        val imageAnalysis = ImageAnalysis.Builder()
            .setResolutionSelector(resolutionSelector)
            .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
            .also { analysis ->
                if ((faceDetector != null) && (recognizer != null)) {
                    analysis.setAnalyzer(
                        cameraExecutor,
                        MyImageAnalyzer(
                            faceDetector ,
                        ) { bitmap  ->

                            if (!showDialog) {
                                viewModel.setBitmap(bitmap)
                                cropedfaceimageBmp = bitmap



                                //// testing
                                val rgba = Mat()
                                val bgr = Mat()
                                val bgrScaled = Mat()
                                val faces = Mat()

                                Utils.bitmapToMat(cropedfaceimageBmp, rgba)
                                val tempSize =  org.opencv.core.Size(
                                    (rgba.cols() / OpenCvUtils.SCALE).roundToInt().toDouble(),
                                    (rgba.rows() / OpenCvUtils.SCALE).roundToInt().toDouble()
                                )
                                faceDetector.inputSize = tempSize
                                // 4. faceDetector need's images in BGR
                                Imgproc.cvtColor(rgba, bgr, Imgproc.COLOR_RGBA2BGR)
                                // 5. downscale the BRG image
                                Imgproc.resize(
                                    bgr, bgrScaled, org.opencv.core.Size(
                                        tempSize.width, tempSize.height
                                    )
                                )
                                // 6. detect faces, the result will be in "faces" variable
                                faceDetector.detect(bgrScaled, faces)
                                if(faces.rows() == 1){

                                    val faceData = FloatArray(faces.cols() * faces.channels())
                                    faces[0, 0, faceData]

                                    PrintLogs.printInfo(
                                        "Detected face (" + faceData[0] + ", " + faceData[1] + ", " +
                                                faceData[2] + ", " + faceData[3] + ") -- " + faceData.size
                                    )

                                    val rect = Rect(
                                        (SCALE * faceData[0]).roundToInt(),
                                        (SCALE * faceData[1]).roundToInt(),
                                        (SCALE * faceData[2]).roundToInt(),
                                        (SCALE * faceData[3]).roundToInt()
                                    )
                                    var one_face = Mat()
                                    one_face = OpenCvUtils.cropMat(rgba, rect.x, rect.y, rect.width, rect.height)
                                    val one_face_Bitmap = Bitmap.createBitmap(
                                        one_face.cols(),
                                        one_face.rows(),
                                        Bitmap.Config.ARGB_8888
                                    )
                                    Utils.matToBitmap(one_face, one_face_Bitmap)

                                    cropedfaceimageBmp = one_face_Bitmap
                                    one_face.release()

                                    saveit=true
                                    val myfaceFeature = extractFaceFeature(bgrScaled, faceDetector, recognizer)
                                    faceFeature = myfaceFeature
                                }
                                rgba.release()
                                bgr.release()
                                bgrScaled.release()
                                faces.release()

                            }
                        }
                    )
                }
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

    LaunchedEffect(Unit) {
        cameraProvider = ProcessCameraProvider.awaitInstance(context)
        rebindCameraProvider()
    }
    LaunchedEffect(lensFacing) {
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


                    if (cropedfaceimageBmp != null) {
                        if (saveit) {
                            OutlinedButton(
                                shape = RectangleShape,
                                onClick = {
                                    showDialog = true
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


        if (showDialog) {

            Dialog(
                onDismissRequest = { showDialog = false },
                properties = DialogProperties(
                    dismissOnBackPress = true,
                    dismissOnClickOutside = true,
                    usePlatformDefaultWidth = false // Allows custom width below
                )
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .wrapContentHeight(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Save Image",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        cropedfaceimageBmp?.let {

                            Image(
                                bitmap = cropedfaceimageBmp!!.asImageBitmap(),
                                "bitmap ",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            state = usernameState,
                            label = { Text("Username") },
                            placeholder = { Text("Enter your username") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { showDialog = false }) {
                                Text("Cancel")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(onClick = {
                                PrintLogs.printInfo("username -> ${usernameState.text}")
                                PrintLogs.printInfo("bitmap ->  " + cropedfaceimageBmp?.width + " " + cropedfaceimageBmp?.height)
                                if (saveit) {
                                    viewModel.saveImage(
                                        cropedfaceimageBmp!!, faceFeature ,usernameState.text.toString()
                                    )
                                } else {
                                    viewModel.setToast("Can not save faceFeature is null")
                                }
                                showDialog = false
                                onNavigateToRecognation()
                            }) {
                                Text("Confirm")
                            }
                        }
                    }
                }
            }
        }


    }


}



