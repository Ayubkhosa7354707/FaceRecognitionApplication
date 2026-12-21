package com.ayub.khosa.facerecognitionapplication.presentation.settings.facemat


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ayub.khosa.facerecognitionapplication.domain.model.User

@Composable
fun UserListScreen(
    users: List<User>,
    modifier: Modifier = Modifier,
    onUserClick: (User) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Optional header item
        item {
            Text(
                text = "faceFeature in db "+users.size,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        // Dynamic list items
        items(
            items = users,
            key = { user -> user.id } // Keeps scroll position & animations intact
        ) { user ->
            UserRow(
                user = user,
                onClick = { onUserClick(user) }
            )
        }
    }
}