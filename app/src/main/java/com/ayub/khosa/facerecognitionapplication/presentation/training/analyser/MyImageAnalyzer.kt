package com.ayub.khosa.facerecognitionapplication.presentation.training.analyser

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.SCALE
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.toRotatedBitmap
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.visualize
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.core.Rect
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import org.opencv.objdetect.FaceDetectorYN
import kotlin.math.roundToInt


class MyImageAnalyzer(
    private val faceDetector: FaceDetectorYN?,
    private val onFinalBitmapReady: (bitmap:Bitmap ,save : Boolean) -> Unit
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


            bgrScaled.release()
            bgr.release()
            PrintLogs.printInfo("faces -> " + faces.rows() + " x " + faces.cols())

            visualize(rgba, faces)

            if (faces.rows() == 1) {
                val faceData = FloatArray(faces.cols() * faces.channels())
                for (i in 0 until faces.rows()) {
                    faces[i, 0, faceData]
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
                    val outputBitmap = Bitmap.createBitmap(
                        one_face.cols(),
                        one_face.rows(),
                        Bitmap.Config.ARGB_8888
                    )
                    Utils.matToBitmap(one_face, outputBitmap)
                    one_face.release()
                    rgba.release()
                    faces.release()
                    onFinalBitmapReady(outputBitmap,true)
                }
            }


            val outputBitmap = Bitmap.createBitmap(
                rgba.cols(),
                rgba.rows(),
                Bitmap.Config.ARGB_8888
            )
            Utils.matToBitmap(rgba, outputBitmap)

            rgba.release()
            faces.release()
            onFinalBitmapReady(outputBitmap,false)

        } finally {
            // Always close the ImageProxy so CameraX can deliver the next frame
            image.close()
        }

    }








}
