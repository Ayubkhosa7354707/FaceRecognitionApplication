package com.ayub.khosa.facerecognitionapplication.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import com.ayub.khosa.facerecognitionapplication.R
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.Extract128Dfeature
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.extractFaceFeature
import org.opencv.android.Utils
import org.opencv.core.Mat
import org.opencv.imgproc.Imgproc
import java.io.IOException
import java.io.InputStream


fun showToast(context: Context, msg: String) {
    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
}

fun bitmaptofaceFeature(context: Context, bitmap: Bitmap): Mat {

    val rgbaMat = Mat()
    try {
        Utils.bitmapToMat(bitmap, rgbaMat)

        // 3. Optional: Convert RGBA to BGR (standard format for OpenCV functions like FaceDetectorYN)
        val bgrMat = Mat()
        Imgproc.cvtColor(rgbaMat, bgrMat, Imgproc.COLOR_RGBA2BGR)



        rgbaMat.release()
        val detector = OpenCvUtils.initFaceDetector(context)
        val recognizer = OpenCvUtils.initRecognizerSF(context)
        var currentFeature : Mat = Mat()
        if ((detector != null) && (recognizer != null)) {
            currentFeature = extractFaceFeature(bgrMat, detector, recognizer)
        } else {
            PrintLogs.printInfo("detector or recognizer is null ")
        }
        bgrMat.release()
        return currentFeature
    } catch (e: Exception) {
        e.printStackTrace()
        PrintLogs.printE("bitmaptofaceFeature Exception " + e.message)
        rgbaMat.release()
        return Mat()
    }
}

fun load_raw_alias_faceFeature(context: Context): Mat {
    return try {
        val inputStream: InputStream =
            context.resources.openRawResource(R.raw.alias)
        val bitmap = BitmapFactory.decodeStream(inputStream)
        inputStream.close()
        if (bitmap != null) {
            val feature = bitmaptofaceFeature(context, bitmap)
            bitmap.recycle()
            feature
        } else {
            PrintLogs.printE("Failed to decode raw alias bitmap")
            Mat()
        }
    } catch (e: Exception) {
        e.printStackTrace()
        PrintLogs.printE("load_raw_alias_Bitmap Exception " + e.message)
        Mat()
    }
}



