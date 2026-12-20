package com.ayub.khosa.facerecognitionapplication.presentation.recognation

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.Extract128Dfeature
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.extractFaceFeature
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.fileToMat
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import org.opencv.core.Mat
import org.opencv.core.Size
import org.opencv.imgproc.Imgproc
import java.io.File
import javax.inject.Inject
import kotlin.math.roundToInt


@HiltViewModel
class RecognationScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel() {


    private val _uiState = MutableStateFlow(RecognationImageUiState())
    val uiState: StateFlow<RecognationImageUiState> = _uiState.asStateFlow()

    fun setBitmap(bitmap: Bitmap?) {
        PrintLogs.printInfo(" setBitmap in RecognationScreenViewModel model  ")
        _uiState.update { it.copy(bitmap = bitmap, isLoading = false) }
    }

    fun setToast(string: String) {
        _uiState.update { it.copy(toastMessage = string) }
    }

    fun setLoading(isloading: Boolean) {
        _uiState.update { it.copy(isLoading = isloading) }
    }

    init {

        PrintLogs.printD("******** RecognationScreenViewModel ********")
        LoadRegisteredFacestoExtract128Dfeature()
      //  LoadRegisteredFaces()
    }


    fun LoadRegisteredFacestoExtract128Dfeature() = viewModelScope.launch {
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
                        val rgbaMat = fileToMat(file)
                        val detector =  OpenCvUtils.initFaceDetector(context)
                        val recognizer = OpenCvUtils.initRecognizerSF(context)
                        if( (detector != null)&& (recognizer != null) ){
                              currentFeature =   Extract128Dfeature(rgbaMat ,detector ,recognizer )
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
            _uiState.update { it.copy(facesMap = facesMap) }
        } catch (e: Exception) {
            e.printStackTrace()
            PrintLogs.printE("loadregisteredfaces Exception " + e.message)

        }
    }






}

data class RecognationImageUiState(
    val facesMap: MutableMap<String, Mat> = mutableMapOf<String, Mat>(),
    val bitmap: Bitmap? = null,
    val toastMessage: String = "",
    val isLoading: Boolean = false,
)