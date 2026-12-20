package com.ayub.khosa.facerecognitionapplication.presentation.training.analyser

import android.graphics.Bitmap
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
import org.opencv.objdetect.FaceRecognizerSF
import kotlin.math.roundToInt


class MyImageAnalyzer(
    private val faceDetector: FaceDetectorYN,
    private val facerecognizer: FaceRecognizerSF,
    private val onFinalBitmapReady: (bitmap: Bitmap, onefaceBitmap: Bitmap, faceFeature: Mat, save: Boolean) -> Unit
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
            var saveit: Boolean = false
            var onefaceBitmap = Bitmap.createBitmap(
                rgba.cols(),
                rgba.rows(),
                Bitmap.Config.ARGB_8888
            )

            val faceFeature = Mat()

            if (faces.rows() == 1) {


                val faceRow = faces.row(0)
                // 3. Align and crop face using landmarks from YuNet
                val alignedFace = Mat()
                facerecognizer.alignCrop(bgrScaled, faceRow, alignedFace)
                // 4. Extract 128-D feature embedding
                facerecognizer.feature(alignedFace, faceFeature)

                if (!faceFeature.empty()) {
                    saveit = true
                }
                alignedFace.release()
                faceRow.release()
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
                val one_face = OpenCvUtils.cropMat(rgba, rect.x, rect.y, rect.width, rect.height)
                onefaceBitmap = Bitmap.createBitmap(
                    one_face.cols(),
                    one_face.rows(),
                    Bitmap.Config.ARGB_8888
                )
                Utils.matToBitmap(one_face, onefaceBitmap)
                one_face.release()
            }

            val outputBitmap = Bitmap.createBitmap(
                rgba.cols(),
                rgba.rows(),
                Bitmap.Config.ARGB_8888
            )
            Utils.matToBitmap(rgba, outputBitmap)
            onFinalBitmapReady(outputBitmap, onefaceBitmap, faceFeature, saveit)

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
