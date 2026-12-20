package com.ayub.khosa.facerecognitionapplication.domain.model



import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import org.opencv.core.Mat

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "first_name") val name: String,
    @ColumnInfo(name = "last_name") val facesMat: Mat
)