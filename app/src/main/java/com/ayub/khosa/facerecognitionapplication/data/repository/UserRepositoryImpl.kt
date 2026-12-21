package com.ayub.khosa.facerecognitionapplication.data.repository

import com.ayub.khosa.facerecognitionapplication.data.local.UserDao
import com.ayub.khosa.facerecognitionapplication.domain.model.User
import com.ayub.khosa.facerecognitionapplication.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject





class UserRepositoryImpl @Inject constructor(private val userDao: UserDao
) : UserRepository {

    override suspend fun findUserData(name: String) : User? {
        return userDao.finduserByname(name)
    }

    override suspend fun deleteUserData(user: User) {
        return userDao.deleteUser(user)
    }

    override suspend fun getAllUsers(): Flow<List<User>> {
        return  userDao.getAllUsers()
    }

    override suspend fun upsertUserData(user: User) {
        return userDao.upsertUser(user)
    }


}