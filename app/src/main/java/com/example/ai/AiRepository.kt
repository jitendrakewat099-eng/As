package com.example.ai

import com.example.data.local.ChatMessageEntity
import com.example.data.local.PromptMode
import kotlinx.coroutines.flow.Flow

data class AiStreamUpdate(
    val partialText: String,
    val isComplete: Boolean,
    val isSampleResponse: Boolean
)

/**
 * Single AI inference abstraction for AABHA AI.
 * Currently backed by PlaceholderAiRepository because Firebase setup was declined;
 * swap with FirebaseAiLogicRepository when Firebase AI Logic is enabled.
 */
interface AiRepository {
    val isSampleMode: Boolean

    fun streamReply(
        prompt: String,
        mode: PromptMode,
        history: List<ChatMessageEntity>,
        memoryContext: String,
        userName: String
    ): Flow<AiStreamUpdate>
}
