package id.usahacerdas.app.data.repository

import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.repository.AiRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

import com.google.ai.client.generativeai.GenerativeModel
import id.usahacerdas.app.BuildConfig

class AiRepositoryImpl @Inject constructor() : AiRepository {
    
    override fun askBusinessAi(prompt: String, contextData: String): Flow<Resource<String>> = flow {
        emit(Resource.Loading())
        try {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isBlank()) {
                emit(Resource.Error("API Key Gemini belum diatur di local.properties"))
                return@flow
            }

            val generativeModel = GenerativeModel(
                modelName = "gemini-2.5-flash",
                apiKey = apiKey
            )

            val systemPrompt = "Kamu adalah Asisten AI UsahaCerdas, sebuah sistem pintar untuk aplikasi kasir (POS) UMKM. Tugasmu adalah menganalisis data, memberi saran promosi, dan menjawab pertanyaan terkait bisnis. Berikan jawaban singkat, ramah, dan profesional dalam bahasa Indonesia.\n\n"
            val fullPrompt = systemPrompt + "Konteks Data Saat Ini:\n$contextData\n\nPertanyaan User: $prompt"
            val response = generativeModel.generateContent(fullPrompt)
            
            val responseText = response.text
            if (responseText != null) {
                emit(Resource.Success(responseText))
            } else {
                emit(Resource.Error("Respon AI kosong"))
            }
        } catch (e: Exception) {
            emit(Resource.Error("Gagal terhubung ke AI: ${e.message}"))
        }
    }
}
