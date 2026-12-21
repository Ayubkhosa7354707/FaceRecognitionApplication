package com.ayub.khosa.facerecognitionapplication.data.local





import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert
import com.ayub.khosa.facerecognitionapplication.domain.model.User
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>


    @Upsert
    suspend fun upsertUser(user: User)

    @Query("SELECT * FROM users WHERE name = :name LIMIT 1")
    suspend fun finduserByname(name: String): User?
 
    @Delete
    suspend fun deleteUser(user: User)
}