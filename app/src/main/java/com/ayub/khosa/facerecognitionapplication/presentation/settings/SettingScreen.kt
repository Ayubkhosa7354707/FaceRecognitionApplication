package com.ayub.khosa.facerecognitionapplication.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ayub.khosa.facerecognitionapplication.presentation.settings.facemat.UserListScreen
import com.ayub.khosa.facerecognitionapplication.presentation.settings.listimages.UserImageListScreen
import com.ayub.khosa.facerecognitionapplication.utils.PrintLogs
import com.ayub.khosa.facerecognitionapplication.utils.showToast


@Composable
fun SettingScreen(modifier: Modifier, onNavigateBack: () -> Boolean) {


    val viewModel: SettingScreenViewModel = hiltViewModel()
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var registeredFaces = uiState.dbuserslist
    var usersimageslist = uiState.usersimageslist


    var imagesOrfaceMat by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.toastMessage) {
        showToast(context, uiState.toastMessage)
    }

    LaunchedEffect(registeredFaces) {
        PrintLogs.printInfo("SettingScreen registeredFaces size -> " + registeredFaces.size)
    }

    Column(
        modifier = Modifier.padding(horizontal = 1.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = modifier.wrapContentSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "SettingScreen",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.W600
                )
            )
        }
        Box(
            modifier = modifier.wrapContentSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 1.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    OutlinedButton(
                        shape = RectangleShape,
                        onClick = {
                            viewModel.getAllUsers()
                            viewModel.loadregisteredfaces()
                        },
                    ) {
                        Text(
                            text = "Refresh",
                            style = TextStyle(
                                color = Color.Blue,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Light,
                                fontFamily = FontFamily.Serif
                            ),
                        )
                    }
                }
//                Row(
//                    modifier = Modifier.fillMaxWidth(),
//                    horizontalArrangement = Arrangement.Center
//                ) {
//                    OutlinedButton(
//                        shape = RectangleShape,
//                        onClick = {
//                            imagesOrfaceMat = !imagesOrfaceMat
//                        },
//                    ) {
//                        Text(
//                            text = "Images",
//                            style = TextStyle(
//                                color = Color.Blue,
//                                fontSize = 18.sp,
//                                fontWeight = FontWeight.Light,
//                                fontFamily = FontFamily.Serif
//                            ),
//                        )
//                    }
//                    Spacer(modifier = Modifier.width(8.dp))
//                    OutlinedButton(
//                        shape = RectangleShape,
//                        onClick = {
//                            imagesOrfaceMat = !imagesOrfaceMat
//                        },
//                    ) {
//                        Text(
//                            text = "Face Feature",
//                            style = TextStyle(
//                                color = Color.Blue,
//                                fontSize = 18.sp,
//                                fontWeight = FontWeight.Light,
//                                fontFamily = FontFamily.Serif
//                            ),
//                        )
//                    }
//                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (imagesOrfaceMat) {
                        if (registeredFaces.size > 0) {
                            UserListScreen(
                                users = registeredFaces,
                                onUserClick = { user ->
                                    viewModel.deleteuser("" + user.name)

                                },
                                modifier = modifier
                            )
                        } else {
                            Text(text = "No registered faces Mat")
                        }
                    } else {
                        if (usersimageslist.size > 0) {

                            UserImageListScreen(
                                users = usersimageslist,
                                onUserClick = { user ->
                                       viewModel.deleteimagefile("" + user.name)
                                    viewModel.deleteuser("" + user.name)

                                },
                                modifier = modifier
                            )


                        } else {
                            Text(text = "No Images in internal files")
                        }

                    }

                }
            }
        }

    }

}