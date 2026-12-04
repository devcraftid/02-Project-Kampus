package id.usahacerdas.app.core.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.OutputStream

object ExportUtils {

    suspend fun exportToCsv(context: Context, title: String, headers: List<String>, data: List<List<String>>) {
        withContext(Dispatchers.IO) {
            try {
                val fileName = "${title.replace(" ", "_")}_${System.currentTimeMillis()}.csv"
                val outputStream = getOutputStream(context, fileName, "text/csv")
                
                if (outputStream != null) {
                    val writer = outputStream.bufferedWriter()
                    
                    // Write BOM for Excel compatibility
                    writer.write("\uFEFF")
                    
                    // Write Headers
                    writer.write(headers.joinToString(","))
                    writer.newLine()
                    
                    // Write Data
                    for (row in data) {
                        val rowString = row.joinToString(",") { "\"$it\"" }
                        writer.write(rowString)
                        writer.newLine()
                    }
                    
                    writer.flush()
                    writer.close()
                    
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Berhasil mengekspor CSV ke folder Downloads", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Gagal mengekspor CSV: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    suspend fun exportToPdf(context: Context, title: String, content: List<String>) {
        withContext(Dispatchers.IO) {
            try {
                val fileName = "${title.replace(" ", "_")}_${System.currentTimeMillis()}.pdf"
                val outputStream = getOutputStream(context, fileName, "application/pdf")
                
                if (outputStream != null) {
                    val pdfDocument = PdfDocument()
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
                    val page = pdfDocument.startPage(pageInfo)
                    
                    val canvas: Canvas = page.canvas
                    val paint = Paint()
                    paint.color = Color.BLACK
                    paint.textSize = 14f
                    
                    var yPosition = 50f
                    
                    // Draw Title
                    paint.textSize = 20f
                    paint.isFakeBoldText = true
                    canvas.drawText(title, 50f, yPosition, paint)
                    yPosition += 40f
                    
                    paint.textSize = 14f
                    paint.isFakeBoldText = false
                    
                    // Draw Content
                    for (line in content) {
                        canvas.drawText(line, 50f, yPosition, paint)
                        yPosition += 25f
                        
                        // Handle page break manually if needed (simplified for mock)
                        if (yPosition > 800f) {
                            break 
                        }
                    }
                    
                    pdfDocument.finishPage(page)
                    pdfDocument.writeTo(outputStream)
                    pdfDocument.close()
                    outputStream.close()
                    
                    withContext(Dispatchers.Main) {
                        Toast.makeText(context, "Berhasil mengekspor PDF ke folder Downloads", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Gagal mengekspor PDF: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun getOutputStream(context: Context, fileName: String, mimeType: String): OutputStream? {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
        }

        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        return if (uri != null) {
            resolver.openOutputStream(uri)
        } else {
            null
        }
    }
}
