package com.ayub.khosa.facerecognitionapplication.presentation.splash

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayub.khosa.facerecognitionapplication.domain.model.User
import com.ayub.khosa.facerecognitionapplication.domain.usecases.AuthUseCases
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import com.ayub.khosa.facerecognitionapplication.utils.load_raw_alias_faceFeature
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.opencv.core.Mat
import javax.inject.Inject


@HiltViewModel
class SplashScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authUseCases: AuthUseCases
) : ViewModel() {
    init {
        PrintLogs.printD("******** SplashScreenViewModel ********")
        LoadAliasFacestoExtract128Dfeature()
        getAllUsers()
    }

    private fun getAllUsers() {
        viewModelScope.launch(Dispatchers.IO) {
            authUseCases.getAllMessageToFirebase().collect { response ->
                PrintLogs.printD("SplashScreenViewModel getAllUsers in db size -- " + response.size)
                for (user in response) {
                    PrintLogs.printD("SplashScreenViewModel getAllUsers -> id "+user.id+" Name " + user.name + " facesMat " + user.facesMat)
                }
            }
        }
    }

    private fun LoadAliasFacestoExtract128Dfeature() = viewModelScope.launch {
        val aliasfaceFeature: Mat = load_raw_alias_faceFeature(context)
        authUseCases.upsertMessageToFirebase(
            user = User(
                1,
                name = "alias",
                facesMat = aliasfaceFeature
            )
        )
    }
}
