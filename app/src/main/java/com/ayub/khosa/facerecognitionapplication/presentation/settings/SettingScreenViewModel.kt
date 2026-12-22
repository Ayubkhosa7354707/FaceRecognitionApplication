package com.ayub.khosa.facerecognitionapplication.presentation.settings

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ayub.khosa.facerecognitionapplication.domain.model.User
import com.ayub.khosa.facerecognitionapplication.domain.usecases.AuthUseCases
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
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlin.io.nameWithoutExtension


@HiltViewModel
class SettingScreenViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authUseCases: AuthUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingUiState())
    val uiState: StateFlow<SettingUiState> = _uiState.asStateFlow()

    fun setToast(string: String) {
        _uiState.update { it.copy(toastMessage = string) }
    }

    fun setLoading(isloading: Boolean) {
        _uiState.update { it.copy(isLoading = isloading) }
    }

    init {
        PrintLogs.printD("******** SettingScreenViewModel ********")
        getAllUsers()
        loadregisteredfaces()
    }

    fun getAllUsers() {
        //   val facesMap = mutableMapOf<String, Mat>()
        viewModelScope.launch(Dispatchers.IO) {
            authUseCases.getAllMessageToFirebase().collect { response ->
                PrintLogs.printD("SettingScreenViewModel getAllUsers in db size -- " + response.size)
                for (user in response) {
                    PrintLogs.printD("SettingScreenViewModel getAllUsers -> id " + user.id + " Name " + user.name + " facesMat " + user.facesMat)
                }
                _uiState.update { it.copy(dbuserslist = response) }
            }
        }
    }

    fun deleteuser(name: String) = viewModelScope.launch(Dispatchers.IO) {
        authUseCases.findMessageToFirebase(name = name).let { user ->
            if (user != null) {
                authUseCases.deleteMessageToFirebase(user = user)
                setToast("User deleted successfully")
            } else {
                setToast("User not found")
            }
        }
        getAllUsers()
    }


    fun loadregisteredfaces() = viewModelScope.launch(Dispatchers.IO) {
        try {

            val tempuserslist: MutableList<UserImage> = mutableListOf<UserImage>()

//            val tempuserslist:  List<UserImage> = emptyList()
            val directory = File(context.filesDir, "images").apply {
                if (!exists()) mkdirs()
            }
            val fileList = directory.listFiles()
            if (fileList != null) {
                for (file in fileList) {
                    //    PrintLogs.printInfo("file.name -> " + file?.name)

                    if (file != null) {

                        // 1. Ensure Bitmap is decoded as ARGB_8888 (required by OpenCV)
                        val options = BitmapFactory.Options().apply {
                            inPreferredConfig = Bitmap.Config.ARGB_8888
                        }
                        val bitmap = BitmapFactory.decodeFile(file.absolutePath, options)
                        val name = file.nameWithoutExtension

                        authUseCases.findMessageToFirebase(name = name).let { mydbuser ->
                            if (mydbuser != null) {
                                tempuserslist.add(
                                    UserImage(
                                        bitmap = bitmap,
                                        fileabsolutePath = file.absolutePath,
                                        userid = mydbuser.id,
                                        name = mydbuser.name
                                    )
                                )
                            }
                        }
                    }
                }

                _uiState.update { it.copy(usersimageslist = tempuserslist) }
            } else {
                PrintLogs.printInfo("fileList is null")
            }


        } catch (e: Exception) {
            e.printStackTrace()
            PrintLogs.printE("loadregisteredfaces Exception " + e.message)

        }
    }

    fun deleteimagefile(fileName: String) = viewModelScope.launch(Dispatchers.IO) {

        deleteBitmapToInternalStorage(context, fileName)
    }


    suspend private fun deleteBitmapToInternalStorage(
        context: Context,
        fileName: String
    ) = withContext(Dispatchers.IO) {
        try {
            val directory = File(context.filesDir, "images").apply {
                if (!exists()) mkdirs()
            }
            val file = File(directory, fileName + ".jpg")
            // Access file.absolutePath to save in Room or reload later
            file.delete()
            setToast("Image deleted successfully")
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

}

data class SettingUiState(

    val dbuserslist: List<User> = emptyList(),
    val usersimageslist: List<UserImage> = emptyList(),
    val toastMessage: String = "",
    val isLoading: Boolean = false,
)

data class UserImage(
    val bitmap: Bitmap? = null,
    val name: String = "",
    val fileabsolutePath: String = "",
    val userid: Int = 0
)