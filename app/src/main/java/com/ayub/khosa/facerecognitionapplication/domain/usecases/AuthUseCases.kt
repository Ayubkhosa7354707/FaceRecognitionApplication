package com.ayub.khosa.facerecognitionapplication.domain.usecases

data class AuthUseCases(

    val upsertMessageToFirebase: UpsertMessageToFirebase,
    val deleteMessageToFirebase: DeleteMessageToFirebase,
    val getAllMessageToFirebase: GetAllMessageToFirebase,
)