package com.ayub.khosa.facerecognitionapplication.utils




import android.content.Context
import androidx.camera.core.ImageProxy
import com.ayub.khosa.facerecognitionapplication.R
import org.opencv.core.Core
import org.opencv.core.CvType
import kotlin.math.roundToInt
import org.opencv.core.Mat
import org.opencv.core.MatOfByte
import org.opencv.core.Point
import org.opencv.core.Rect
import org.opencv.core.Scalar
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import org.opencv.objdetect.FaceDetectorYN
import java.io.IOException
import java.io.InputStream

object OpenCvUtils {
    // 1=No down scale, 2=half size...
    const val SCALE = 3f
    private val BOX_COLOR = Scalar(0.0, 255.0, 0.0)
    private val RIGHT_EYE_COLOR = Scalar(255.0, 0.0, 0.0)
    private val LEFT_EYE_COLOR = Scalar(0.0, 0.0, 255.0)
    private val NOSE_TIP_COLOR = Scalar(0.0, 255.0, 0.0)
    private val MOUTH_RIGHT_COLOR = Scalar(255.0, 0.0, 255.0)
    private val MOUTH_LEFT_COLOR = Scalar(0.0, 255.0, 255.0)
    private const val THICKNESS = 2


    fun visualize(rgba: Mat, faces: Mat) {
        val faceData = FloatArray(faces.cols() * faces.channels())
        for (i in 0 until faces.rows()) {
            faces[i, 0, faceData]

            PrintLogs.printInfo( "Detected face (" + faceData[0] + ", " + faceData[1] + ", " +
                    faceData[2] + ", " + faceData[3]+ ") -- " + faceData.size)

            // Draw bounding box

           val rect = Rect(
                (SCALE * faceData[0]).roundToInt(),
                (SCALE * faceData[1]).roundToInt(),
                (SCALE * faceData[2]).roundToInt(),
                (SCALE * faceData[3]).roundToInt()
            )

            Imgproc.rectangle(
                rgba,
                Rect(
                    (SCALE * faceData[0]).roundToInt(),
                    (SCALE * faceData[1]).roundToInt(),
                    (SCALE * faceData[2]).roundToInt(),
                    (SCALE * faceData[3]).roundToInt()
                ),
                BOX_COLOR, THICKNESS
            )
            // Draw landmarks
            Imgproc.circle(
                rgba,
                Point(
                    (SCALE * faceData[4]).roundToInt().toDouble(),
                    (SCALE * faceData[5]).roundToInt().toDouble()
                ),
                2,
                RIGHT_EYE_COLOR,
                THICKNESS
            )
            Imgproc.circle(
                rgba,
                Point(
                    (SCALE * faceData[6]).roundToInt().toDouble(),
                    (SCALE * faceData[7]).roundToInt().toDouble()
                ),
                2,
                LEFT_EYE_COLOR,
                THICKNESS
            )
            Imgproc.circle(
                rgba,
                Point(
                    (SCALE * faceData[8]).roundToInt().toDouble(),
                    (SCALE * faceData[9]).roundToInt().toDouble()
                ),
                2,
                NOSE_TIP_COLOR,
                THICKNESS
            )
            Imgproc.circle(
                rgba,
                Point(
                    (SCALE * faceData[10]).roundToInt().toDouble(),
                    (SCALE * faceData[11]).roundToInt().toDouble()
                ),
                2,
                MOUTH_RIGHT_COLOR,
                THICKNESS
            )
            Imgproc.circle(
                rgba,
                Point(
                    (SCALE * faceData[12]).roundToInt().toDouble(),
                    (SCALE * faceData[13]).roundToInt().toDouble()
                ),
                2,
                MOUTH_LEFT_COLOR,
                THICKNESS
            )
        }
    }
    fun initFaceDetector(context: Context): FaceDetectorYN? {
        val buffer: ByteArray
        try {
            // load cascade file from application resources
            // Get the latest version here: (don't pick "file_name"+int8.onnx)
            // https://github.com/opencv/opencv_zoo/blob/main/models
            val inputStream: InputStream =
                context.resources.openRawResource(R.raw.face_detection_yunet_2023mar)
            val size = inputStream.available()
            buffer = ByteArray(size)
            inputStream.read(buffer)
            inputStream.close()
        } catch (e: IOException) {
            e.printStackTrace()
            PrintLogs.printE( "Failed to ONNX model from resources! Exception thrown: $e")
            return null
        }

        val modelBuffer = MatOfByte(*buffer)
        val configBuffer = MatOfByte()
        // we can update the size later when we know it


        val faceDetector: FaceDetectorYN? =
            FaceDetectorYN.create("onnx", modelBuffer, configBuffer, Size(320.0, 320.0))

        if (faceDetector == null) {
            PrintLogs.printE( "Failed to create FaceDetectorYN!")
            return null
        } else {
            PrintLogs.printInfo( "FaceDetectorYN initialized successfully!")
        }
        return faceDetector
    }


    fun cropMat(sourceMat: Mat, x: Int, y: Int, width: Int, height: Int): Mat {
        // 1. Clamp coordinates to prevent out-of-bounds crashes
        val safeX = x.coerceIn(0, sourceMat.cols() - 1)
        val safeY = y.coerceIn(0, sourceMat.rows() - 1)
        val safeWidth = width.coerceAtMost(sourceMat.cols() - safeX)
        val safeHeight = height.coerceAtMost(sourceMat.rows() - safeY)

        // 2. Define the crop area
        val roi = Rect(safeX, safeY, safeWidth, safeHeight)

        // 3. Create the cropped view (shares memory with sourceMat)
        val croppedView = Mat(sourceMat, roi)

        // 4. Clone it if you need an independent copy
        val independentCrop = croppedView.clone()

        // Release the temporary header
        croppedView.release()

        return independentCrop
    }



}