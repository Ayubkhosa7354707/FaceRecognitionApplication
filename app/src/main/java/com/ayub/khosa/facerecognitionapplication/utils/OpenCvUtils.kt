package com.ayub.khosa.facerecognitionapplication.utils


import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.graphics.Matrix
import androidx.camera.core.ImageProxy
import com.ayub.khosa.facerecognitionapplication.R
import com.ayub.khosa.facerecognitionapplication.presentation.recognation.analyser.Namefacetomat
import org.opencv.android.Utils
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
import org.opencv.objdetect.FaceRecognizerSF
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import kotlin.collections.forEach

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

            PrintLogs.printInfo(
                "Detected face (" + faceData[0] + ", " + faceData[1] + ", " +
                        faceData[2] + ", " + faceData[3] + ") -- " + faceData.size
            )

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


    @SuppressLint("SuspiciousIndentation")
    fun visualizeandputNames(rgba: Mat, faces: Mat, losfotnames: MutableList<Namefacetomat>) {


        val faceData = FloatArray(faces.cols() * faces.channels())
        for (i in 0 until faces.rows()) {
            faces[i, 0, faceData]

            PrintLogs.printInfo(
                "Detected face (" + faceData[0] + ", " + faceData[1] + ", " +
                        faceData[2] + ", " + faceData[3] + ") -- " + faceData.size
            )

            // Draw bounding box

            val rect = Rect(
                (SCALE * faceData[0]).roundToInt(),
                (SCALE * faceData[1]).roundToInt(),
                (SCALE * faceData[2]).roundToInt(),
                (SCALE * faceData[3]).roundToInt()
            )

            Imgproc.rectangle(
                rgba,
                rect,
                BOX_COLOR, THICKNESS
            )


            losfotnames.forEach { namefacetomat ->
                if (namefacetomat.facenumber == i) {
                    drawLabel(
                        rgba,
                        namefacetomat.name + " " + namefacetomat.score,
                        (SCALE * faceData[0]).toDouble(),
                        (SCALE * faceData[1]).toDouble(),
                    )
                }
            }
        }

    }

    fun initRecognizerSF(context: Context): FaceRecognizerSF? {

        var filepath: String = ""
        try {
            // load cascade file from application resources
            // Get the latest version here: (don't pick "file_name"+int8.onnx)
            // https://github.com/opencv/opencv_zoo/blob/main/models
            val inputStream: InputStream =
                context.resources.openRawResource(R.raw.face_recognition_sface_2021dec)

            val file = File(context.filesDir, "face_recognition_sface_2021dec.onnx")
            FileOutputStream(file).use { output ->
                inputStream.copyTo(output)
            }
            filepath = file.absolutePath
            inputStream.close()
        } catch (e: IOException) {
            e.printStackTrace()
            PrintLogs.printE("Failed to ONNX model from resources! Exception thrown: $e")
            return null
        }

        // we can update the size later when we know it
        val recognizer: FaceRecognizerSF = FaceRecognizerSF.create("" + filepath, "")


        PrintLogs.printInfo("FaceDetectorYN initialized successfully!")

        return recognizer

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
            PrintLogs.printE("Failed to ONNX model from resources! Exception thrown: $e")
            return null
        }

        val modelBuffer = MatOfByte(*buffer)
        val configBuffer = MatOfByte()
        // we can update the size later when we know it


        val faceDetector: FaceDetectorYN? =
            FaceDetectorYN.create("onnx", modelBuffer, configBuffer, Size(320.0, 320.0))

        if (faceDetector == null) {
            PrintLogs.printE("Failed to create FaceDetectorYN!")
            return null
        } else {
            PrintLogs.printInfo("FaceDetectorYN initialized successfully!")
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


    fun extractFaceFeature(
        bgrFrame: Mat,
        detector: FaceDetectorYN,
        recognizer: FaceRecognizerSF
    ): Mat {
        PrintLogs.printInfo(" extractFaceFeature bgrFrame to face feature")
        detector.inputSize = bgrFrame.size()
        val faces = Mat()
        detector.detect(bgrFrame, faces)

        if (faces.rows() <= 0) return Mat()

        // Align and crop the first detected face
        val alignedFace = Mat()
        recognizer.alignCrop(bgrFrame, faces.row(0), alignedFace)

        // Extract feature embedding
        val feature = Mat()
        recognizer.feature(alignedFace, feature)

        // Clone to ensure continuous memory before returning
        return feature
    }

    /**
     * Compares two feature vectors using Cosine Similarity.
     * Returns true if similarity >= 0.363 (OpenCV recommended threshold).
     */
    fun isMatch(
        recognizer: FaceRecognizerSF,
        feature1: Mat,
        feature2: Mat,
        threshold: Double = 0.363
    ): Boolean {
        // Ensure both Mats have identical continuous 1x128 dimensions
        val f1 = feature1.reshape(1, 1)
        val f2 = feature2.reshape(1, 1)
        val score = recognizer.match(f1, f2, FaceRecognizerSF.FR_COSINE)
        return score >= threshold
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
        val rotatedBitmap = Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
        )
        bitmap.recycle()
        return rotatedBitmap
    }


    fun Extract128Dfeature(
        rgbaMat: Mat,
        faceDetector: FaceDetectorYN,
        facerecognizer: FaceRecognizerSF
    ): Mat? {

        var currentFeature: Mat? = Mat()

        // 3. Optional: Convert RGBA to BGR (standard format for OpenCV functions like FaceDetectorYN)
        var bgrMat = Mat()
        Imgproc.cvtColor(rgbaMat, bgrMat, Imgproc.COLOR_RGBA2BGR)
        rgbaMat.release()

        PrintLogs.printInfo("Extract128Dfeature  - bgrMat  -> " + bgrMat.width() + " " + bgrMat.height())

        currentFeature = extractFaceFeature(bgrMat, detector = faceDetector, facerecognizer)
//        val faces = Mat()
//        faceDetector?.detect(bgrMat, faces)
//        for (i in 0 until faces.rows()) {
//
//            val faceRow = faces.row(i)
//            // 3. Align and crop face using landmarks from YuNet
//            val alignedFace = Mat()
//            facerecognizer?.alignCrop(bgrMat, faceRow, alignedFace)
//
//            // 4. Extract 128-D feature embedding
//
//            facerecognizer?.feature(alignedFace, currentFeature)
//            PrintLogs.printInfo("Extract128Dfeature currentFeature ---  " + currentFeature.rows() + " " + currentFeature.cols() + " " + currentFeature.channels())
//            PrintLogs.printInfo("Extract128Dfeature currentFeature --- currentFeature[0,0]  --  " + currentFeature[0, 0])
//
//            val faceData = FloatArray(currentFeature.cols() * currentFeature.channels())
//            currentFeature[0, 0, faceData]
//            PrintLogs.printInfo(
//                "Extract128Dfeature currentFeature  (" + faceData[0] + ", " + faceData[1] + ", " +
//                        faceData[2] + ", " + faceData[3] + "  -- " + faceData.size + " )"
//            )
//
//        }
        return currentFeature
    }


    fun fileToMat(imageFile: File?): Mat {
        // 1. Ensure Bitmap is decoded as ARGB_8888 (required by OpenCV)
        val options = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = BitmapFactory.decodeFile(imageFile?.absolutePath, options)

        // 2. Convert Bitmap to RGBA Mat
        val rgbaMat = Mat()
        Utils.bitmapToMat(bitmap, rgbaMat)

        // Recycle the Bitmap immediately to free up memory
        bitmap.recycle()

        // 3. Optional: Convert RGBA to BGR (standard format for OpenCV functions like FaceDetectorYN)
        val bgrMat = Mat()
        Imgproc.cvtColor(rgbaMat, bgrMat, Imgproc.COLOR_RGBA2BGR)
        rgbaMat.release()

        PrintLogs.printInfo("fileToMat  - bgrMat  -> " + bgrMat.width() + " " + bgrMat.height() + " " + imageFile?.absolutePath)

        return bgrMat
    }


    fun drawLabel(frame: Mat, label: String, x: Double, y: Double) {
        // Position slightly above the bounding box, clamped so it doesn't go off-screen
        val textOrigin = Point(x, (y - 10.0).coerceAtLeast(25.0))

        val fontFace = Imgproc.FONT_HERSHEY_SIMPLEX
        val fontScale = 0.8
        val color = Scalar(0.0, 255.0, 0.0, 255.0) // Green (RGBA depending on Mat format)
        val thickness = 2

        Imgproc.putText(
            frame,
            label,
            textOrigin,
            fontFace,
            fontScale,
            color,
            thickness,
            Imgproc.LINE_AA // Anti-aliased for smoother edges
        )
    }

    fun ImageProxy.yuvToRgba(): Mat {
        val rgbaMat = Mat()

        if (format == ImageFormat.YUV_420_888 && planes.size == 3){
            val chromaPixelStride = planes[1].pixelStride

            if (chromaPixelStride == 2) // chroma channels are interleaved
            {
                assert(planes[0].pixelStride == 1)
                assert(planes[2].pixelStride == 2)
                val yPlane = planes[0].buffer
                val uvPlane1 = planes[1].buffer
                val uvPlane2 = planes[2].buffer

                val yMat = Mat(height, width, CvType.CV_8UC1, yPlane)
                val uvMat1 = Mat(height / 2, width / 2, CvType.CV_8UC2, uvPlane1)
                val uvMat2 = Mat(height / 2, width / 2, CvType.CV_8UC2, uvPlane2)
                val addrDiff = uvMat2.dataAddr() - uvMat1.dataAddr()

                if (addrDiff > 0) {
                    assert(addrDiff == 1L)
                    Imgproc.cvtColorTwoPlane(yMat,uvMat1, rgbaMat, Imgproc.COLOR_YUV2RGBA_NV12)
                } else {
                    assert(addrDiff == -1L)
                    Imgproc.cvtColorTwoPlane(yMat, uvMat2, rgbaMat, Imgproc.COLOR_YUV2RGBA_NV21)
                }
            }
            else // chroma channels are not interleaved
            {
                val yuvBytes = ByteArray(width * (height + height / 2))
                val yPlane = planes[0].buffer
                val uPlane = planes[1].buffer
                val vPlane = planes[2].buffer

                yPlane.get(yuvBytes, 0, width * height)

                val chromaRowStride = planes[1].rowStride
                val chromaRowPadding = chromaRowStride - width / 2

                var offset = width * height

                if (chromaRowPadding == 0) {
                    // When the row stride of the chroma channels equals their width, we can copy
                    // the entire channels in one go
                    uPlane.get(yuvBytes, offset, width * height / 4)
                    offset += width * height / 4
                    vPlane.get(yuvBytes, offset, width * height / 4)
                } else {
                    // When not equal, we need to copy the channels row by row
                    for (i in 0 until height / 2) {
                        uPlane.get(yuvBytes, offset, width / 2)
                        offset += width / 2
                        if (i < height / 2 - 1) {
                            uPlane.position(uPlane.position() + chromaRowPadding)
                        }
                    }
                    for (i in 0 until height / 2) {
                        vPlane.get(yuvBytes, offset, width / 2)
                        offset += width / 2
                        if (i < height / 2 - 1) {
                            vPlane.position(vPlane.position() + chromaRowPadding)
                        }
                    }
                }

                val yuvMat = Mat(height + height / 2, width, CvType.CV_8UC1)
                yuvMat.put(0,0,yuvBytes)
                Imgproc.cvtColor(yuvMat, rgbaMat, Imgproc.COLOR_YUV2RGBA_I420, 4)
            }
        }
        return rgbaMat
    }

}