package com.ayub.khosa.facerecognitionapplication

import android.app.Application
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import dagger.hilt.android.HiltAndroidApp
import org.opencv.android.OpenCVLoader

@HiltAndroidApp
class BaseApplication : Application() {
    override fun onCreate() {
        super.onCreate()

        if (OpenCVLoader.initLocal()) {
            PrintLogs.printInfo("OpenCV 4.9.0 loaded successfully ")
        } else {
            PrintLogs.printE("OpenCV initialization failed! ")
        }




    }
}