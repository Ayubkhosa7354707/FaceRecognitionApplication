package com.ayub.khosa.facerecognitionapplication.domain.usecases

import com.ayub.khosa.facerecognitionapplication.domain.model.User
import com.ayub.khosa.facerecognitionapplication.domain.repository.UserRepository



class DeleteMessageToFirebase(
    private val repository: UserRepository
) {

    suspend operator fun invoke(user: User
    ) = repository.deleteUserData(user = user)
}