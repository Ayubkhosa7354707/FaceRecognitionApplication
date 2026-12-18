package com.ayub.khosa.facerecognitionapplication.presentation.recognation

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import java.io.File
import javax.inject.Inject


@HiltViewModel
class RecognationScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel() {


    private val _uiState = MutableStateFlow(RecognationImageUiState())
    val uiState: StateFlow<RecognationImageUiState> = _uiState.asStateFlow()

    init {
        LoadRegisteredFaces()
    }

    fun LoadRegisteredFaces() = viewModelScope.launch {

        loadregisteredfaces()
    }

    suspend fun loadregisteredfaces() = withContext(Dispatchers.IO) {
        val facesMapList = mutableListOf<MutableMap<String, Mat>>()
        try {
            val directory = File(context.filesDir, "images").apply {
                if (!exists()) mkdirs()
            }
            val file_list = directory.listFiles()

            if (file_list != null) {
                for (file in file_list) {
                    PrintLogs.printInfo("file.name -> " + file?.name)
                    if (file != null) {
                        val mat = fileToMat(file)
                        val name = file.nameWithoutExtension.ifEmpty { file.name }
                        val facesMap = mutableMapOf(name to mat)
                        facesMapList.add(facesMap)
                    }
                }
            }

            PrintLogs.printInfo("loadregisteredfaces facesMap size -> " + facesMapList.size)

            _uiState.update { it.copy(registeredFaces = facesMapList) }

        } catch (e: Exception) {
            e.printStackTrace()
            PrintLogs.printE("loadregisteredfaces Exception " + e.message)

        }


    }


}


data class RecognationImageUiState(
    val registeredFaces: List<MutableMap<String, Mat>> = emptyList()
)