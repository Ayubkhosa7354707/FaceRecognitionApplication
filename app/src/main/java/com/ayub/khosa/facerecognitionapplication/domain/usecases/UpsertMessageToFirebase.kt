package com.ayub.khosa.facerecognitionapplication.domain.usecases

import com.ayub.khosa.facerecognitionapplication.domain.model.User
import com.ayub.khosa.facerecognitionapplication.domain.repository.UserRepository


class UpsertMessageToFirebase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(user: User
    ) = repository.upsertUserData(user)
}