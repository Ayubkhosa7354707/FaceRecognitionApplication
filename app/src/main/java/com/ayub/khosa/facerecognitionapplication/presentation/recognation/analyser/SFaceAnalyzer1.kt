package com.ayub.khosa.facerecognitionapplication.presentation.recognation.analyser

import android.graphics.Bitmap
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.toRotatedBitmap
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.visualize
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import org.opencv.objdetect.FaceDetectorYN
import org.opencv.objdetect.FaceRecognizerSF
import kotlin.math.roundToInt


class SFaceAnalyzer1(
        private val faceDetector: FaceDetectorYN,
        private val facerecognizer: FaceRecognizerSF,
        private val faceregisteredFaces: List<MutableMap<String, Mat>>,
        private val onMatchFound: (name: String, score: Double,bitmap: Bitmap) -> Unit,
    ) : ImageAnalysis.Analyzer {
        private val cosineThreshold = 0.363 // Official OpenCV SFace cosine threshold

        override fun analyze(imageProxy: ImageProxy) {
            val bitmap = imageProxy.toRotatedBitmap()
//        val bitmap = imageProxy.toBitmap() // Requires CameraX 1.3+
            val rgbaMat = Mat()
            val bgrMat = Mat()
            try {

                Utils.bitmapToMat(bitmap, rgbaMat)
                val bgr = Mat()
                val bgrScaled = Mat()
                val faces = Mat()

                val tempSize = Size(
                    (rgbaMat.cols() / OpenCvUtils.SCALE).roundToInt().toDouble(),
                    (rgbaMat.rows() / OpenCvUtils.SCALE).roundToInt().toDouble()
                )
                faceDetector.inputSize = tempSize
                // 4. faceDetector need's images in BGR
                Imgproc.cvtColor(rgbaMat, bgr, Imgproc.COLOR_RGBA2BGR)
                // 5. downscale the BRG image
                Imgproc.resize(
                    bgr, bgrScaled, org.opencv.core.Size(
                        tempSize.width, tempSize.height
                    )
                )
                // 6. detect faces, the result will be in "faces" variable
                faceDetector.detect(bgrScaled, faces)

                if (faces.rows() > 0) {
                    // Take the first detected face (row 0)
                    val faceRow = faces.row(0)


                    // 3. Align and crop face using landmarks from YuNet
                    val alignedFace = Mat()
                    facerecognizer.alignCrop(bgrScaled, faceRow, alignedFace)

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
                    visualize(rgbaMat, faces)

                    val outputBitmap = Bitmap.createBitmap(
                        rgbaMat.cols(),
                        rgbaMat.rows(),
                        Bitmap.Config.ARGB_8888
                    )
                    Utils.matToBitmap(rgbaMat, outputBitmap)

                    if (bestScore >= cosineThreshold) {
                        onMatchFound(bestName, bestScore ,outputBitmap)
                    } else {
                        onMatchFound("Unknown", bestScore ,outputBitmap)
                    }

                    alignedFace.release()
                    currentFeature.release()
                } else {
                    visualize(rgbaMat, faces)

                    val outputBitmap = Bitmap.createBitmap(
                        rgbaMat.cols(),
                        rgbaMat.rows(),
                        Bitmap.Config.ARGB_8888
                    )
                    Utils.matToBitmap(rgbaMat, outputBitmap)
                    onMatchFound("Scanning...", 0.0 ,outputBitmap)
                }


            } catch (e :Exception) {
                PrintLogs.printE("Exception  analyzer sface 1 --- "+e.message)
                e.printStackTrace()

            }finally {
                    rgbaMat.release()
                    bgrMat.release()
                    imageProxy.close()
                }
            }











    }

