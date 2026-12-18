package com.ayub.khosa.facerecognitionapplication.presentation.recognation.analyser

import android.content.Context
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.toRotatedBitmap
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import org.opencv.objdetect.FaceDetectorYN
import org.opencv.objdetect.FaceRecognizerSF

class SFaceAnalyzer(
    context: Context,
    private val faceDetector: FaceDetectorYN,
    private val facerecognizer: FaceRecognizerSF,
    private val faceregisteredFaces: List<MutableMap<String, Mat>>,
    private val onMatchFound: (name: String, score: Double) -> Unit,
) : ImageAnalysis.Analyzer {

    private val cosineThreshold = 0.363 // Official OpenCV SFace cosine threshold

    override fun analyze(imageProxy: ImageProxy) {
        val bitmap = imageProxy.toRotatedBitmap()
//        val bitmap = imageProxy.toBitmap() // Requires CameraX 1.3+
        val rgbaMat = Mat()
        val bgrMat = Mat()
        try {
            Utils.bitmapToMat(bitmap, rgbaMat)
            // Rotate if needed based on imageProxy.imageInfo.rotationDegrees
            Imgproc.cvtColor(rgbaMat, bgrMat, Imgproc.COLOR_RGBA2BGR)

            // 1. Update detector input size to match current frame
            faceDetector.inputSize = Size(bgrMat.cols().toDouble(), bgrMat.rows().toDouble())

            // 2. Detect faces
            val faces = Mat()
            faceDetector.detect(bgrMat, faces)
            if (faces.rows() > 0) {
                // Take the first detected face (row 0)
                val faceRow = faces.row(0)

                // 3. Align and crop face using landmarks from YuNet
                val alignedFace = Mat()
                facerecognizer.alignCrop(bgrMat, faceRow, alignedFace)

                // 4. Extract 128-D feature embedding
                val currentFeature = Mat()
                facerecognizer.feature(alignedFace, currentFeature)

                // 5. Compare against stored embeddings
                var bestName = "Unknown"
                var bestScore = -1.0


                PrintLogs.printInfo("faceregisteredFaces in analyser -> "+faceregisteredFaces.size)
                faceregisteredFaces.forEach { map ->
                    map.forEach { (name, mat) ->
                        PrintLogs.printInfo("faceregisteredFaces in analyser -> name=$name, mat=$mat")
                    }
                }

                faceregisteredFaces.forEach { map ->

                    PrintLogs.printInfo("faceregisteredFaces map.keys -> " + map.keys)
                    map.forEach { (name, mat) ->

                        val currentFeature1 = Mat()
                        facerecognizer.feature(mat, currentFeature1)

                        val score = facerecognizer.match(
                            currentFeature,
                            currentFeature1,
                            FaceRecognizerSF.FR_COSINE
                        )

                        PrintLogs.printInfo("name -> $name score -> $score")

                        if (score > bestScore) {
                            bestScore = score
                            bestName = name
                        }
                    }
                }

                if (bestScore >= cosineThreshold) {
                    onMatchFound(bestName, bestScore)
                } else {
                    onMatchFound("Unknown", bestScore)
                }

                alignedFace.release()
                currentFeature.release()
            } else {
                onMatchFound("Scanning...", 0.0)
            }


        } finally {
            rgbaMat.release()
            bgrMat.release()
            imageProxy.close()
        }


    }

    fun close() {
        PrintLogs.printInfo("SFaceAnalyzer close")
        faceregisteredFaces.forEach { map ->
            map.values.forEach { mat ->
                mat.release()
            }
        }
    }


}