package com.ayub.khosa.facerecognitionapplication.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.opencv.core.CvType
import org.opencv.core.Mat

class Converters {

    @TypeConverter
    fun fromString(value: String): ArrayList<String> {
        val listType = object : TypeToken<ArrayList<String>>() {

        }.type
        return Gson().fromJson(value, listType)
    }

    @TypeConverter
    fun fromArrayList(list: ArrayList<String>): String {
        val gson = Gson()
        return gson.toJson(list)
    }

    @TypeConverter
    fun fromMat(mat: Mat?): String? {
        if (mat == null || mat.empty()) return null
        val total = (mat.total() * mat.channels()).toInt()
        val depth = mat.depth()
        val doubleList: List<Double> = when (depth) {
            CvType.CV_8U, CvType.CV_8S -> {
                val arr = ByteArray(total)
                mat.get(0, 0, arr)
                arr.map { it.toDouble() }
            }
            CvType.CV_16U, CvType.CV_16S -> {
                val arr = ShortArray(total)
                mat.get(0, 0, arr)
                arr.map { it.toDouble() }
            }
            CvType.CV_32S -> {
                val arr = IntArray(total)
                mat.get(0, 0, arr)
                arr.map { it.toDouble() }
            }
            CvType.CV_32F -> {
                val arr = FloatArray(total)
                mat.get(0, 0, arr)
                arr.map { it.toDouble() }
            }
            CvType.CV_64F -> {
                val arr = DoubleArray(total)
                mat.get(0, 0, arr)
                arr.map { it }
            }
            else -> {
                val arr = FloatArray(total)
                mat.get(0, 0, arr)
                arr.map { it.toDouble() }
            }
        }
        val serialized = SerializedMat(
            rows = mat.rows(),
            cols = mat.cols(),
            type = mat.type(),
            data = doubleList
        )
        return Gson().toJson(serialized)
    }

    @TypeConverter
    fun toMat(json: String?): Mat? {
        if (json.isNullOrEmpty()) return null
        try {
            val typeToken = object : TypeToken<SerializedMat>() {}.type
            val serialized: SerializedMat = Gson().fromJson(json, typeToken) ?: return null
            val mat = Mat(serialized.rows, serialized.cols, serialized.type)
            val depth = mat.depth()
            when (depth) {
                CvType.CV_8U, CvType.CV_8S -> {
                    val arr = ByteArray(serialized.data.size) { serialized.data[it].toInt().toByte() }
                    mat.put(0, 0, arr)
                }
                CvType.CV_16U, CvType.CV_16S -> {
                    val arr = ShortArray(serialized.data.size) { serialized.data[it].toInt().toShort() }
                    mat.put(0, 0, arr)
                }
                CvType.CV_32S -> {
                    val arr = IntArray(serialized.data.size) { serialized.data[it].toInt() }
                    mat.put(0, 0, arr)
                }
                CvType.CV_32F -> {
                    val arr = FloatArray(serialized.data.size) { serialized.data[it].toFloat() }
                    mat.put(0, 0, arr)
                }
                CvType.CV_64F -> {
                    val arr = DoubleArray(serialized.data.size) { serialized.data[it] }
                    mat.put(0, 0, *arr)
                }
                else -> {
                    val arr = FloatArray(serialized.data.size) { serialized.data[it].toFloat() }
                    mat.put(0, 0, arr)
                }
            }
            return mat
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    data class SerializedMat(
        val rows: Int,
        val cols: Int,
        val type: Int,
        val data: List<Double>
    )
}