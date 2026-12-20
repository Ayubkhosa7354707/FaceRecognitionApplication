package com.ayub.khosa.facerecognitionapplication.presentation.splash

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayub.khosa.facerecognitionapplication.domain.model.User
import com.ayub.khosa.facerecognitionapplication.domain.usecases.AuthUseCases
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.Extract128Dfeature
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.extractFaceFeature
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.fileToMat
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.opencv.core.Mat
import java.io.File
import javax.inject.Inject
import kotlin.io.nameWithoutExtension
import kotlin.text.ifEmpty





@HiltViewModel
class SplashScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authUseCases: AuthUseCases
) : ViewModel() {




    init {
        PrintLogs.printD("******** SplashScreenViewModel ********")
        LoadRegisteredFacestoExtract128Dfeature()
        getAllUsers()

    }

    private fun getAllUsers() {

        viewModelScope.launch(Dispatchers.IO) {


            authUseCases.getAllMessageToFirebase().collect {response ->
                PrintLogs.printD("UserViewModel getAllUsers in db size -- "+response.size)
                for (user in response) {
                    PrintLogs.printD("getAllUsers -> firstName "+user.name+" lastName "+user.facesMat)
                }

            }
        }

    }
    private fun LoadRegisteredFacestoExtract128Dfeature() = viewModelScope.launch {
        val facesMap = mutableMapOf<String, Mat>()
        try {
            val directory = File(context.filesDir, "images").apply {
                if (!exists()) mkdirs()
            }
            val fileList = directory.listFiles()
            if (fileList != null) {
                for (file in fileList) {
                    PrintLogs.printInfo("file.name -> " + file?.name)
                    var currentFeature: Mat? = Mat()
                    if (file != null) {
                        val bgrMat = fileToMat(file)
                        val detector =  OpenCvUtils.initFaceDetector(context)
                        val recognizer = OpenCvUtils.initRecognizerSF(context)
                        if( (detector != null)&& (recognizer != null) ){
                            currentFeature = Extract128Dfeature(bgrMat ,detector ,recognizer )
                        }else{
                            PrintLogs.printInfo("detector or recognizer is null ")
                        }
                        val name = file.nameWithoutExtension.ifEmpty { file.name }
                        currentFeature?.empty()?.let {
                            if(!it){
                                facesMap[name] = currentFeature.clone()
                            }else{
                                PrintLogs.printInfo(" currentFeature is empty for "+name)
                            }
                        }




                    }
                }
            }else{
                PrintLogs.printInfo("fileList is null")
            }
            PrintLogs.printInfo("loadregisteredfaces facesMap size -> " + facesMap.size)

            facesMap.forEach { name, currentFeature ->

                viewModelScope.launch(Dispatchers.IO) {
                    authUseCases.insertMessageToFirebase(user = User(name = name, facesMat = currentFeature.clone()) )
                }
            }

        } catch (e: Exception) {
            e.printStackTrace()
            PrintLogs.printE("loadregisteredfaces Exception " + e.message)

        }
    }






}
