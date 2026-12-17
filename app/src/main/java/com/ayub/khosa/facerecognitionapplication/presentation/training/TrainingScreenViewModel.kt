package com.ayub.khosa.facerecognitionapplication.presentation.training

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@HiltViewModel
class TrainingScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
) : ViewModel() {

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

}

data class ImageUiState(
    val bitmap: Bitmap? = null,
    val toastMessage: String = "",
    val isLoading: Boolean = false
)