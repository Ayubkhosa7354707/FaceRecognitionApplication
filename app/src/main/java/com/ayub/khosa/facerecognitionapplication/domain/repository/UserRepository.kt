package com.ayub.khosa.facerecognitionapplication.domain.repository



import com.ayub.khosa.facerecognitionapplication.domain.model.User
import kotlinx.coroutines.flow.Flow


interface UserRepository {
    suspend fun insertUserData(user: User)
    suspend fun updateUserData(user: User)
    suspend fun deleteUserData(user: User)
    suspend fun getAllUsers(): Flow<List<User>>

}


//class UserRepository @Inject constructor(private val userDao: UserDao) {
//    suspend fun insertUserData(user: User) = userDao.insertUser(user)
//    suspend fun updateUserData(user: User) = userDao.updateUser(user)
//    suspend fun deleteUserData(user: User) = userDao.deleteUser(user)
//    val users: Flow<List<User>> = userDao.getAllUsers()
//
//}