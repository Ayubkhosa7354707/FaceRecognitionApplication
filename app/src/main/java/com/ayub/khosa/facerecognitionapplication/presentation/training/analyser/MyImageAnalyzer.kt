package com.ayub.khosa.facerecognitionapplication.presentation.training.analyser

import android.graphics.Bitmap
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.extractFaceFeature
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.toRotatedBitmap
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.visualize
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import com.ayub.khosa.facerecognitionapplication.utils.bitmaptofaceFeature
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import org.opencv.objdetect.FaceDetectorYN
import org.opencv.objdetect.FaceRecognizerSF
import kotlin.math.roundToInt


class MyImageAnalyzer(
    private val faceDetector: FaceDetectorYN,
    private val recognizer: FaceRecognizerSF,
    private val onFinalBitmapReady: (bitmap: Bitmap, faceFeature: Mat, save: Boolean) -> Unit
) : ImageAnalysis.Analyzer {


    override fun analyze(image: ImageProxy) {
        var bitmap: Bitmap? = null
        val rgba = Mat()
        val bgr = Mat()
        val bgrScaled = Mat()
        val faces = Mat()
        try {
            bitmap = image.toRotatedBitmap()
            Utils.bitmapToMat(bitmap, rgba)

            val tempSize = Size(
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

            PrintLogs.printInfo("faces -> " + faces.rows() + " x " + faces.cols())

            visualize(rgba, faces)

            val currentFeature = extractFaceFeature(bgrScaled, faceDetector, recognizer)


            val outputBitmap = Bitmap.createBitmap(
                rgba.cols(),
                rgba.rows(),
                Bitmap.Config.ARGB_8888
            )
            Utils.matToBitmap(rgba, outputBitmap)
            onFinalBitmapReady(outputBitmap, currentFeature, faces.rows() == 1)

        } catch (e: Exception) {
            PrintLogs.printE("Exception analyzer myimage --- " + e.message)
            e.printStackTrace()
        } finally {
            faces.release()
            bgrScaled.release()
            bgr.release()
            rgba.release()
            bitmap?.recycle()
            // Always close the ImageProxy so CameraX can deliver the next frame
            image.close()
        }
    }


}
