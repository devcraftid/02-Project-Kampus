package com.vehicare.app.utils

import android.content.Context
import android.net.Uri
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.io.InputStreamReader

object BackupUtil {

    private val filesToBackup = listOf(
        "kendaraan.json", "pajak.json", "stnk.json", 
        "servis.json", "bbm.json", "pengeluaran.json", "reminder.json", "sim.json"
    )

    fun exportDataToJson(context: Context): File? {
        try {
            val rootObj = JsonObject()
            val gson = Gson()

            for (fileName in filesToBackup) {
                val file = File(context.filesDir, fileName)
                if (file.exists()) {
                    FileReader(file).use { reader ->
                        val element = JsonParser.parseReader(reader)
                        rootObj.add(fileName.replace(".json", ""), element)
                    }
                }
            }

            val backupFile = File(context.cacheDir, "vehicare_backup.json")
            FileWriter(backupFile).use { writer ->
                gson.toJson(rootObj, writer)
            }
            return backupFile
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun importDataFromJson(context: Context, uri: Uri): Boolean {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                InputStreamReader(inputStream).use { reader ->
                    val rootObj = JsonParser.parseReader(reader).asJsonObject
                    val gson = Gson()

                    for (fileName in filesToBackup) {
                        val key = fileName.replace(".json", "")
                        if (rootObj.has(key)) {
                            val element = rootObj.get(key)
                            val file = File(context.filesDir, fileName)
                            FileWriter(file).use { writer ->
                                gson.toJson(element, writer)
                            }
                        }
                    }
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
