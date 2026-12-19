package com.ayub.khosa.facerecognitionapplication.presentation.selection

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.Extract128Dfeature
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.fileToMat
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.opencv.core.Mat
import java.io.File
import javax.inject.Inject
import kotlin.io.nameWithoutExtension
import kotlin.text.ifEmpty


@HiltViewModel
class SelectionScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel() {



    private val _uiState = MutableStateFlow(SelectionImageUiState())
    val uiState: StateFlow<SelectionImageUiState> = _uiState.asStateFlow()

    init {



        LoadRegisteredFaces()
    }


    fun LoadRegisteredFaces() = viewModelScope.launch {
        loadregisteredfaces()
    }


    suspend fun loadregisteredfaces() = withContext(Dispatchers.IO) {

        val facesMap = mutableMapOf<String, Mat>()
        try {
            val directory = File(context.filesDir, "images").apply {
                if (!exists()) mkdirs()
            }
            val fileList = directory.listFiles()
            if (fileList != null) {
                for (file in fileList) {
                //    PrintLogs.printInfo("file.name -> " + file?.name)
                    if (file != null) {
                        val rgbaMat = fileToMat(file)
                        val name = file.nameWithoutExtension.ifEmpty { file.name }
                        facesMap[name] = rgbaMat.clone()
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

data class SelectionImageUiState(
    val facesMap: MutableMap<String, Mat> = mutableMapOf<String, Mat>(),
)