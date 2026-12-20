package com.ayub.khosa.facerecognitionapplication.domain.usecases

import com.ayub.khosa.facerecognitionapplication.domain.model.User
import com.ayub.khosa.facerecognitionapplication.domain.repository.UserRepository

class InsertMessageToFirebase(
    private val repository: UserRepository
) {

    suspend operator fun invoke(user: User
    ) = repository.insertUserData(user = user)
}