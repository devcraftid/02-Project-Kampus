package id.usahacerdas.app.domain.repository

import id.usahacerdas.app.core.utils.Resource
import kotlinx.coroutines.flow.Flow

interface AiRepository {
    fun askBusinessAi(prompt: String, contextData: String): Flow<Resource<String>>
}
