package com.ayub.khosa.facerecognitionapplication.presentation.settings.listimages

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.ayub.khosa.facerecognitionapplication.presentation.settings.UserImage


@Composable
fun UserRow(userImage: UserImage, onClick: () -> Unit) {

    //  raw commit
    //  raw commit all ok ok
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = userImage.name, style = MaterialTheme.typography.titleMedium)

            if(userImage.bitmap != null){
                Image(
                    bitmap = userImage.bitmap!!.asImageBitmap(),
                    "bitmap ",
                    modifier = Modifier
                        .height(50.dp)
                        .width(50.dp)
                )
            }else{
                Text(text = "No Image")
            }
            Text(text = "id in db  "+userImage.userid)
            Text(text = "fileabsolutePath "+userImage.fileabsolutePath)


        }
    }
}
