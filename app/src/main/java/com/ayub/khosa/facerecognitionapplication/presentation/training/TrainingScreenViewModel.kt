package com.ayub.khosa.facerecognitionapplication.presentation.training

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayub.khosa.facerecognitionapplication.domain.model.User
import com.ayub.khosa.facerecognitionapplication.domain.usecases.AuthUseCases
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import com.ayub.khosa.facerecognitionapplication.utils.bitmaptofaceFeature
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.opencv.core.Mat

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
    fun saveImage(cropedimageBmp: Bitmap, text: CharSequence, faceFeature: Mat) = viewModelScope.launch {
      //  val facefeature = bitmaptofaceFeature(context, cropedimageBmp)
        authUseCases.upsertMessageToFirebase(User(name = text.toString(), facesMat = faceFeature))
    }
}

data class ImageUiState(
    val bitmap: Bitmap? = null,
    val toastMessage: String = "",
    val isLoading: Boolean = false

)