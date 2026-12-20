package com.ayub.khosa.facerecognitionapplication.domain.usecases

import com.ayub.khosa.facerecognitionapplication.domain.model.User
import com.ayub.khosa.facerecognitionapplication.domain.repository.UserRepository


class UpdateMessageToFirebase(
    private val repository: UserRepository
) {

    suspend operator fun invoke(user: User
    ) = repository.updateUserData(user = user)
}