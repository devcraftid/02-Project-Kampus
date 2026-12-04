package com.smartlife.app.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object ImageUtils {
    /**
     * Copies the content from the given URI to the app's internal storage
     * and returns the absolute path as a file:// URI string.
     */
    fun saveImageToLocal(context: Context, uri: Uri, prefix: String): String {
        val fileName = "${prefix}_${System.currentTimeMillis()}.jpg"
        val file = File(context.filesDir, fileName)
        
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            val outputStream = FileOutputStream(file)
            
            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            return "file://${file.absolutePath}"
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
}
