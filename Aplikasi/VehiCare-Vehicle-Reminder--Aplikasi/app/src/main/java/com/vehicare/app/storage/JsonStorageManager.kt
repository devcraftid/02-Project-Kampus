package com.vehicare.app.storage

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.File
import java.io.FileReader
import java.io.FileWriter

class JsonStorageManager(private val context: Context) {
    @PublishedApi internal val gson = Gson()

    @PublishedApi internal fun getFile(fileName: String): File {
        return File(context.filesDir, fileName)
    }

    fun <T> saveData(fileName: String, dataList: List<T>) {
        val file = getFile(fileName)
        val jsonString = gson.toJson(dataList)
        FileWriter(file).use { writer ->
            writer.write(jsonString)
        }
    }

    inline fun <reified T> loadData(fileName: String): MutableList<T> {
        val file = getFile(fileName)
        if (!file.exists()) return mutableListOf()

        return try {
            FileReader(file).use { reader ->
                val type = object : TypeToken<MutableList<T>>() {}.type
                gson.fromJson(reader, type) ?: mutableListOf()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            mutableListOf()
        }
    }

    fun clearAllData() {
        val files = listOf(
            "kendaraan.json", "pajak.json", "stnk.json", 
            "servis.json", "bbm.json", "pengeluaran.json", "reminder.json", "sim.json"
        )
        files.forEach {
            val file = getFile(it)
            if (file.exists()) file.delete()
        }
    }
}
