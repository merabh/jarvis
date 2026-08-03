package com.example.modules

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.db.KnowledgeEntity
import com.example.db.KnowledgeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

class KnowledgeManager(
    private val context: Context,
    private val knowledgeRepository: KnowledgeRepository
) {

    suspend fun importDocument(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val fileName = getFileName(uri)
            if (fileName == null) return@withContext false

            val text = readTextFromUri(uri)
            if (text.isBlank()) return@withContext false

            val chunks = splitIntoChunks(text, fileName, uri.toString())
            if (chunks.isNotEmpty()) {
                knowledgeRepository.insertChunks(chunks)
                return@withContext true
            }
            return@withContext false
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext false
        }
    }

    private fun getFileName(uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            try {
                if (cursor != null && cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index != -1) {
                        result = cursor.getString(index)
                    }
                }
            } finally {
                cursor?.close()
            }
        }
        if (result == null) {
            result = uri.path
            val cut = result?.lastIndexOf('/') ?: -1
            if (cut != -1) {
                result = result?.substring(cut + 1)
            }
        }
        return result
    }

    private fun readTextFromUri(uri: Uri): String {
        val stringBuilder = java.lang.StringBuilder()
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BufferedReader(InputStreamReader(inputStream)).use { reader ->
                var line: String? = reader.readLine()
                while (line != null) {
                    stringBuilder.append(line).append("\n")
                    line = reader.readLine()
                }
            }
        }
        return stringBuilder.toString()
    }

    // Split text into chunks of approx 500 characters
    private fun splitIntoChunks(text: String, fileName: String, sourcePath: String): List<KnowledgeEntity> {
        val maxChunkSize = 500
        val words = text.split(Regex("\\s+"))
        val chunks = mutableListOf<KnowledgeEntity>()
        
        var currentChunk = StringBuilder()
        
        for (word in words) {
            if (currentChunk.length + word.length > maxChunkSize) {
                chunks.add(
                    KnowledgeEntity(
                        fileName = fileName,
                        contentChunk = currentChunk.toString().trim(),
                        category = "Document",
                        sourcePath = sourcePath
                    )
                )
                currentChunk = StringBuilder()
            }
            currentChunk.append(word).append(" ")
        }
        
        if (currentChunk.isNotEmpty()) {
             chunks.add(
                KnowledgeEntity(
                    fileName = fileName,
                    contentChunk = currentChunk.toString().trim(),
                    category = "Document",
                    sourcePath = sourcePath
                )
            )
        }
        
        return chunks
    }
}
