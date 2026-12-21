package com.ayub.khosa.facerecognitionapplication.domain.repository



import com.ayub.khosa.facerecognitionapplication.domain.model.User
import kotlinx.coroutines.flow.Flow


interface UserRepository {

    suspend fun deleteUserData(user: User)
    suspend fun getAllUsers(): Flow<List<User>>
    suspend fun upsertUserData(user: User)


    suspend fun findUserData(name :String) : User?

}

