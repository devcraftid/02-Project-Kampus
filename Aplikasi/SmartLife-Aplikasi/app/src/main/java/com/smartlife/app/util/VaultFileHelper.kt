package com.smartlife.app.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object VaultFileHelper {

    fun getVaultDirectory(context: Context): File {
        val dir = File(context.filesDir, "vault_media")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun getVaultFile(context: Context, fileName: String): File {
        return File(getVaultDirectory(context), fileName)
    }

    fun copyUriToVault(context: Context, uri: Uri, prefix: String = "vault_"): Pair<String, String>? {
        try {
            val originalName = getFileNameFromUri(context, uri) ?: "unknown_file"
            val extension = originalName.substringAfterLast('.', "")
            val uniqueFileName = "${prefix}${UUID.randomUUID()}.$extension"
            
            val destFile = getVaultFile(context, uniqueFileName)
            
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            return Pair(uniqueFileName, originalName)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun getFileNameFromUri(context: Context, uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) {
                        result = cursor.getString(index)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path?.substringAfterLast('/')
        }
        return result
    }
}
