package com.ayub.khosa.facerecognitionapplication.di



import android.content.Context
import androidx.room.Room
import com.ayub.khosa.facerecognitionapplication.domain.repository.UserRepository
import com.ayub.khosa.facerecognitionapplication.domain.usecases.AuthUseCases
import com.ayub.khosa.facerecognitionapplication.domain.usecases.DeleteMessageToFirebase
import com.ayub.khosa.facerecognitionapplication.domain.usecases.GetAllMessageToFirebase
import com.ayub.khosa.facerecognitionapplication.domain.usecases.InsertMessageToFirebase
import com.ayub.khosa.facerecognitionapplication.domain.usecases.UpdateMessageToFirebase
import com.ayub.khosa.facerecognitionapplication.data.local.UserDao
import com.ayub.khosa.facerecognitionapplication.data.local.UserDatabase
import com.ayub.khosa.facerecognitionapplication.data.repository.UserRepositoryImpl
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModule {


    @Provides
    @Singleton
    fun provideContext(@ApplicationContext appContext: Context): Context {
        return appContext
    }

    @Provides
    @Singleton
    fun provideUserDao(db: UserDatabase): UserDao = db.userDao()

    @Provides
    @Singleton
    fun provideUserDatabase( @ApplicationContext appContext: Context): UserDatabase =
        Room.databaseBuilder(appContext,
            UserDatabase::class.java,
            "user_db.db")
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides
    @Singleton
    fun provideUserRepository(userDao: UserDao): UserRepository = UserRepositoryImpl(userDao)

    @Provides
    @Singleton
    fun provideAuthUseCases(repository: UserRepository): AuthUseCases {
        return AuthUseCases(
            insertMessageToFirebase = InsertMessageToFirebase(repository),
            updateMessageToFirebase = UpdateMessageToFirebase(repository),
            deleteMessageToFirebase = DeleteMessageToFirebase(repository),
            getAllMessageToFirebase = GetAllMessageToFirebase(repository)
        )
    }

}