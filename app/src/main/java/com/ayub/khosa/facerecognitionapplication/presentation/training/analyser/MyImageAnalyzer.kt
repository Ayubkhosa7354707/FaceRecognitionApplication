package com.ayub.khosa.facerecognitionapplication.presentation.training.analyser

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.visualize
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import org.opencv.objdetect.FaceDetectorYN
import kotlin.math.roundToInt


class MyImageAnalyzer(
    private val faceDetector: FaceDetectorYN?,
    private val onFinalBitmapReady: (Bitmap) -> Unit
) : ImageAnalysis.Analyzer {


    override fun analyze(image: ImageProxy) {
        try {

            val bitmap = image.toRotatedBitmap()
            val rgba = Mat()
            Utils.bitmapToMat(bitmap, rgba)
            val bgr = Mat()
            val bgrScaled = Mat()
            val faces = Mat()

            val tempSize = Size(
                (rgba.cols() / OpenCvUtils.SCALE).roundToInt().toDouble(),
                (rgba.rows() / OpenCvUtils.SCALE).roundToInt().toDouble()
            )
            faceDetector?.inputSize = tempSize
            // 4. faceDetector need's images in BGR
            Imgproc.cvtColor(rgba, bgr, Imgproc.COLOR_RGBA2BGR)
            // 5. downscale the BRG image
            Imgproc.resize(
                bgr, bgrScaled, org.opencv.core.Size(
                    tempSize.width, tempSize.height
                )
            )
            // 6. detect faces, the result will be in "faces" variable
            faceDetector?.detect(bgrScaled, faces)

            PrintLogs.printInfo("faces -> "+faces.rows()+" x "+faces.cols())



            visualize(rgba, faces)


            val outputBitmap = Bitmap.createBitmap(
                rgba.cols(),
                rgba.rows(),
                Bitmap.Config.ARGB_8888
            )
            Utils.matToBitmap(rgba, outputBitmap)

            onFinalBitmapReady(outputBitmap)

        } finally {
            // Always close the ImageProxy so CameraX can deliver the next frame
            image.close()
        }

    }


    fun ImageProxy.toRotatedBitmap(): Bitmap {
        // 1. Convert ImageProxy to Bitmap (supports YUV_420_888 and RGBA_8888)
        val bitmap = this.toBitmap()

        // 2. Rotate the Bitmap to match display orientation
        val rotationDegrees = this.imageInfo.rotationDegrees
        if (rotationDegrees == 0) return bitmap

        val matrix = Matrix().apply {
            postRotate(rotationDegrees.toFloat())
        }
        return Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
        )
    }


    fun faceDetetionMethod(
        blurredMat: Mat,
        faceDetector: FaceDetectorYN?,
    ): Mat {


        val rgba = Mat()
        blurredMat.copyTo(rgba)
        val bgr = Mat()
        val bgrScaled = Mat()
        val faces = Mat()


        val tempSize = Size(
            (rgba.cols() / OpenCvUtils.SCALE).roundToInt().toDouble(),
            (rgba.rows() / OpenCvUtils.SCALE).roundToInt().toDouble()
        )
        faceDetector?.inputSize = tempSize
        // 4. faceDetector need's images in BGR
        Imgproc.cvtColor(rgba, bgr, Imgproc.COLOR_RGBA2BGR)
        // 5. downscale the BRG image
        Imgproc.resize(
            bgr, bgrScaled, org.opencv.core.Size(
                tempSize.width, tempSize.height
            )
        )
        // 6. detect faces, the result will be in "faces" variable
        faceDetector?.detect(bgrScaled, faces)

        PrintLogs.printInfo("faces -> "+faces.rows()+" x "+faces.cols())



        visualize(rgba, faces)


        val outputmat = Mat()
//        rotateMat(rgba, outputmat, 270)
        rgba.release()
        return outputmat


    }


}
