package com.ayub.khosa.facerecognitionapplication.presentation.selection

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.ayub.khosa.facerecognitionapplication.navigation.AppRoutes

@Composable
fun SelectionScreen(
    modifier: Modifier,
    navController: NavHostController,
) {


    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {

            OutlinedButton(onClick = {
                navController.navigate(AppRoutes.Traning.fullRoute) {

                    launchSingleTop = true
                }
            }) {
                Text("Traning")
            }
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedButton(onClick = {
                navController.navigate(AppRoutes.Recognation.fullRoute) {

                     launchSingleTop = true
                }
            }) {
                Text("RecognationScreen")
            }
        }

    }



}