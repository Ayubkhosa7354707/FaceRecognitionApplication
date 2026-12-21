package com.ayub.khosa.facerecognitionapplication.presentation.training

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayub.khosa.facerecognitionapplication.domain.model.User
import com.ayub.khosa.facerecognitionapplication.domain.usecases.AuthUseCases
import com.ayub.khosa.facerecognitionapplication.utils.OpenCvUtils.toRotatedBitmap
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import com.ayub.khosa.facerecognitionapplication.utils.bitmaptofaceFeature
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.Mat
import java.io.File
import java.io.FileOutputStream

@HiltViewModel
class TrainingScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authUseCases: AuthUseCases
) : ViewModel() {

    init {
        PrintLogs.printD("******** TrainingScreenViewModel ********")
    }

    private val _uiState = MutableStateFlow(ImageUiState())
    val uiState: StateFlow<ImageUiState> = _uiState.asStateFlow()

    fun setBitmap(bitmap: Bitmap?) {
        PrintLogs.printInfo(" setBitmap in TrainingScreenViewModel model  ")
        _uiState.update { it.copy(bitmap = bitmap, isLoading = false) }
    }

    fun setToast(string: String) {
        _uiState.update { it.copy(toastMessage = string) }
    }

    fun setLoading(isloading: Boolean) {
        _uiState.update { it.copy(isLoading = isloading) }
    }

    fun saveImage(cropedimageBmp: Bitmap,faceFeature:Mat, name: String) = viewModelScope.launch {

        if (faceFeature != null) {
            PrintLogs.printInfo("TrainingScreenViewModel saveImage faceFeature not null")
            val file: File? = saveBitmapToInternalStorage(context, cropedimageBmp , name)
            PrintLogs.printInfo(" Filename " + name + " Filepath" + file?.absolutePath)
            authUseCases.upsertMessageToFirebase(User(name = name, facesMat = faceFeature))

            setToast("Image saved successfully")
        } else {
            PrintLogs.printInfo("TrainingScreenViewModel saveImage faceFeature null")
        }
    }

    suspend private fun saveBitmapToInternalStorage(
        context: Context,
        bitmap: Bitmap,
        fileName: String
    ): File? = withContext(Dispatchers.IO) {
        try {
            val directory = File(context.filesDir, "images").apply {
                if (!exists()) mkdirs()
            }
            val file = File(directory, fileName + ".jpg")

            FileOutputStream(file).use { outputStream ->
                // Use JPEG (quality 85-95) for photos, or PNG (quality 100) for lossless/transparency
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
            }
            file // Access file.absolutePath to save in Room or reload later
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}

data class ImageUiState(
    val bitmap: Bitmap? = null,
    val toastMessage: String = "",
    val isLoading: Boolean = false

)