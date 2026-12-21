package com.ayub.khosa.facerecognitionapplication.domain.usecases

import com.ayub.khosa.facerecognitionapplication.domain.repository.UserRepository


class FindMessageToFirebase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(name : String
    ) = repository.findUserData(name)
}