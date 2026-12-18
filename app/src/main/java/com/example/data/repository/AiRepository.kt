package com.example.data.repository

import com.example.model.AiGenerationRequest
import com.example.model.AiGenerationResult

/**
 * Single abstraction for all AI content generation features.
 * Currently backed by [PlaceholderAiRepository] because Firebase AI Logic was declined.
 * When Firebase is enabled, swap in a FirebaseAiRepository using `Firebase.ai`.
 */
interface AiRepository {
    val isLiveAiConnected: Boolean
    suspend fun generate(request: AiGenerationRequest): Result<AiGenerationResult>
}
