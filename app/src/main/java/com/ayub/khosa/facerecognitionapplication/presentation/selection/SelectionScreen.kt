package com.ayub.khosa.facerecognitionapplication.presentation.selection

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import org.opencv.android.Utils
import org.opencv.core.Mat

@Composable
fun SelectionScreen(
    modifier: Modifier,
    onNavigateToTraning: () -> Unit,
    onNavigateToRecognation: () -> Unit,
    onNavigateToSetting: () -> Unit,
) {

//    val viewModel: SelectionScreenViewModel = hiltViewModel()
//
//    val uiState by viewModel.uiState.collectAsState()
//    val facesMap = uiState.facesMap
//
//    val names = facesMap.keys.toList()
//    LazyColumn {
//        items(
//            count = names.size,
//            key = { index -> names[index] }
//        ) { index ->
//            val rgbaMat = facesMap.get(names[index])
//            val outputBitmap = Bitmap.createBitmap(
//                rgbaMat?.cols() ?: 0,
//                rgbaMat?.rows() ?: 0,
//                Bitmap.Config.ARGB_8888
//            )
//            Utils.matToBitmap(rgbaMat, outputBitmap)
//            Text(text = names[index])
//            Spacer(modifier = Modifier.width(8.dp))
//            Image(
//                bitmap = outputBitmap!!.asImageBitmap(),
//                "bitmap ",
//                modifier = Modifier
//                    .height(50.dp)
//                    .width(50.dp)
//            )
//        }
//    }
    Box(
        modifier = modifier.wrapContentSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedButton(
                    shape = RectangleShape,
                    onClick = {
                        onNavigateToTraning()

                    },
                ) {
                    Text(
                        text = "Traning",
                        style = TextStyle(
                            color = Color.Blue,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Light,
                            fontFamily = FontFamily.Serif
                        ),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(shape = RectangleShape, onClick = {
                    onNavigateToRecognation()
                }) {
                    Text(
                        text = "RecognationScreen", style = TextStyle(
                            color = Color.Blue,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Light,
                            fontFamily = FontFamily.Serif
                        )
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {

                Text(
                    text = "Welcome to ayub khosa!",
                    textDecoration = TextDecoration.Underline,
                    style = TextStyle(
                        color = Color.Red,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    ),
                    modifier = Modifier.clickable {
                        onNavigateToSetting()
                    }
                )
            }
        }
    }


}
