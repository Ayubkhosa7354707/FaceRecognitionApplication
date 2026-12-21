package com.ayub.khosa.facerecognitionapplication.presentation.recognation.analyser

import android.graphics.Bitmap
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.ayub.khosa.facerecognitionapplication.domain.model.User
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.toRotatedBitmap
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.visualizeandputNames
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import org.opencv.objdetect.FaceDetectorYN
import org.opencv.objdetect.FaceRecognizerSF
import kotlin.math.roundToInt


class SFaceAnalyzer(
    private val faceDetector: FaceDetectorYN,
    private val facerecognizer: FaceRecognizerSF,
    private val faceregisteredFaces: List<User>,
    private val onMatchFound: (bitmap: Bitmap) -> Unit,
) : ImageAnalysis.Analyzer {
    private val cosineThreshold = 0.363 // Official OpenCV SFace cosine threshold

    override fun analyze(imageProxy: ImageProxy) {
        var bitmap: Bitmap? = null
        val rgbaMat = Mat()
        val bgr = Mat()
        val bgrScaled = Mat()
        val faces = Mat()
        try {
            bitmap = imageProxy.toRotatedBitmap()
            Utils.bitmapToMat(bitmap, rgbaMat)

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


            val emptyNames = mutableListOf<Namefacetomat>()


            if (faces.rows() >= 0) {

                for (i in 0 until faces.rows()) {
                    // Take the first detected face (row 0)
                    val faceRow = faces.row(i)
                    // 3. Align and crop face using landmarks from YuNet
                    val alignedFace = Mat()
                    facerecognizer.alignCrop(bgrScaled, faceRow, alignedFace)

                    // 4. Extract 128-D feature embedding
                    val currentFeature = Mat()


                    facerecognizer.feature(alignedFace, currentFeature)

                            // currentFeature ---  1 128 1
                    PrintLogs.printInfo("  currentFeature ok in Sface analyser ready to match ")


                    PrintLogs.printInfo("  faceregisteredFaces  Sface analyser ready to match "+faceregisteredFaces.size)
                    faceregisteredFaces.forEach { user ->

                        PrintLogs.printInfo("name -> ${user.name} id -> ${user.id}")
                        // 5. Compare against stored embeddings
                        var bestName = "Unknown"
                        var bestScore  :Double = -1.0


                        val score = facerecognizer.match(
                            currentFeature,
                            user.facesMat,
                            FaceRecognizerSF.FR_COSINE
                        )
                        PrintLogs.printInfo("name -> ${user.name} facerecognizer match   score -> $score")

                        if (score > bestScore) {
                            bestScore = score
                            bestName = user.name
                        }


                        // 3. Align and crop face using landmarks from YuNet

                        if (bestScore >= cosineThreshold) {
                            val namefacetomat: Namefacetomat =
                                Namefacetomat(bestName, bestScore ,i)
                            val index = emptyNames.indexOfFirst { it.name == namefacetomat.name }
                            if (index != -1) {
                                emptyNames[index] = namefacetomat // Replace existing
                            } else {
                                emptyNames.add(namefacetomat)     // Add new
                            }
                        }
                        PrintLogs.printInfo("bestName -> $bestName bestScore -> $bestScore")
                    }
                    alignedFace.release()
                    currentFeature.release()
                    faceRow.release()

                }
                PrintLogs.printInfo("emptyNames.size   --  " + emptyNames.size)
                if (emptyNames.size > 0) {
                    PrintLogs.printInfo(" face matched " + emptyNames.get(0).name + " ....")

                } else {
                    PrintLogs.printInfo(" Sorry no face match  ")
                    for (i in 0 until faces.rows()) {
                        val namefacetomat: Namefacetomat =
                            Namefacetomat("Unknown", 0.0,  i )
                        val index = emptyNames.indexOfFirst { it.name == namefacetomat.name }
                        if (index != -1) {
                            emptyNames[index] = namefacetomat // Replace existing
                        } else {
                            emptyNames.add(namefacetomat)     // Add new
                        }
                    }

                }

                visualizeandputNames(rgbaMat, faces, emptyNames)

                val outputBitmap = Bitmap.createBitmap(
                    rgbaMat.cols(),
                    rgbaMat.rows(),
                    Bitmap.Config.ARGB_8888
                )
                Utils.matToBitmap(rgbaMat, outputBitmap)
                onMatchFound(outputBitmap)
            } else {
                // No face detected to recognize


                PrintLogs.printInfo(" No face detected to recognize")

                val outputBitmap = Bitmap.createBitmap(
                    rgbaMat.cols(),
                    rgbaMat.rows(),
                    Bitmap.Config.ARGB_8888
                )
                Utils.matToBitmap(rgbaMat, outputBitmap)
                onMatchFound(outputBitmap)
            }
            emptyNames.clear()
        } catch (e: Exception) {
            PrintLogs.printE("Exception  analyzer sface   --- " + e.message)
            e.printStackTrace()

        } finally {
            faces.release()
            bgrScaled.release()
            bgr.release()
            rgbaMat.release()
            bitmap?.recycle()
            imageProxy.close()
        }
    }

}


data class Namefacetomat(
    val name: String = "",
    val score: Double = 0.0,
    val facenumber: Int = -1,
)

