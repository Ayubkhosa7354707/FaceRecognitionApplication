package com.ayub.khosa.facerecognitionapplication.presentation.settings.listimages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ayub.khosa.facerecognitionapplication.presentation.settings.UserImage

@Composable
fun UserImageListScreen(
    users: List<UserImage>,
    modifier: Modifier = Modifier,
    onUserClick: (UserImage) -> Unit
) {

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Optional header item
        item {
            Text(
                text = "UserImage faceFeature in Internal dir "+users.size,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Dynamic list items
        items(
            items = users,
            key = { user -> user.name } // Keeps scroll position & animations intact
        ) { user ->
            UserRow(
                userImage = user,
                onClick = { onUserClick(user) }
            )
        }
    }




}
