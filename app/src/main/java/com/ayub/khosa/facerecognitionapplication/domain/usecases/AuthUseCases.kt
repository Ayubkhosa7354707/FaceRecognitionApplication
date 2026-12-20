package com.ayub.khosa.facerecognitionapplication.domain.usecases

data class AuthUseCases(
    val insertMessageToFirebase: InsertMessageToFirebase,
    val updateMessageToFirebase: UpdateMessageToFirebase,
    val deleteMessageToFirebase: DeleteMessageToFirebase,
    val getAllMessageToFirebase: GetAllMessageToFirebase,
)