package com.smartlife.app.ui.ai

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartlife.app.data.model.ChatMessage
import kotlinx.coroutines.launch

class AiViewModel : ViewModel() {

    // Groq API Key
    private val apiKey = "YOUR_GROQ_API_KEY_HERE"
    
    private val _messages = MutableLiveData<List<ChatMessage>>(emptyList())
    val messages: LiveData<List<ChatMessage>> = _messages

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    fun sendMessage(text: String) {
        val userMsg = ChatMessage(text = text, isFromUser = true)
        addMessage(userMsg)

        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val responseText = fetchGroqResponse(text)
                addMessage(ChatMessage(text = responseText, isFromUser = false))
            } catch (e: Exception) {
                _error.value = "Gagal menghubungi AI: ${e.message}"
                val errorMsg = if (e.message?.contains("API key", ignoreCase = true) == true || e.message?.contains("401", ignoreCase = true) == true) {
                    "Maaf, sepertinya API Key Groq salah. Silakan periksa kunci Anda."
                } else {
                    "Terjadi kesalahan: ${e.message}"
                }
                addMessage(ChatMessage(text = errorMsg, isFromUser = false))
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun fetchGroqResponse(prompt: String): String = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val url = java.net.URL("https://api.groq.com/openai/v1/chat/completions")
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.connectTimeout = 15000
            connection.readTimeout = 30000
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("Authorization", "Bearer $apiKey")
            connection.doOutput = true

            val escapedPrompt = prompt.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n")
            val systemPrompt = "Kamu adalah asisten pintar bernama SmartLife AI. Jawablah dengan singkat, ramah, dan dalam bahasa Indonesia."
            
            val jsonInputString = """
                {
                  "model": "llama-3.1-8b-instant",
                  "messages": [
                    {
                      "role": "system",
                      "content": "$systemPrompt"
                    },
                    {
                      "role": "user",
                      "content": "$escapedPrompt"
                    }
                  ]
                }
            """.trimIndent()

            connection.outputStream.use { os ->
                val input = jsonInputString.toByteArray(Charsets.UTF_8)
                os.write(input, 0, input.size)
            }

            val responseCode = connection.responseCode
            if (responseCode == java.net.HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                val jsonResponse = org.json.JSONObject(response)
                return@withContext jsonResponse.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")
            } else {
                val errorResponse = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "HTTP $responseCode"
                throw Exception("[$responseCode] $errorResponse")
            }
        } catch (e: Exception) {
            throw Exception(e.message)
        }
    }

    private fun addMessage(msg: ChatMessage) {
        val current = _messages.value?.toMutableList() ?: mutableListOf()
        current.add(msg)
        _messages.value = current
    }
}
