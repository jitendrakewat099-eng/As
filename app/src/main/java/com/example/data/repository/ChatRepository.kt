package com.example.data.repository

import com.example.data.local.ChatDao
import com.example.data.local.ChatMessageEntity
import com.example.data.local.ChatRole
import com.example.data.local.ChatSessionEntity
import com.example.data.local.PromptMode
import kotlinx.coroutines.flow.Flow

class ChatRepository(private val chatDao: ChatDao) {
    val sessions: Flow<List<ChatSessionEntity>> = chatDao.observeSessions()

    fun observeMessages(sessionId: Long): Flow<List<ChatMessageEntity>> =
        chatDao.observeMessagesForSession(sessionId)

    suspend fun getMessagesSnapshot(sessionId: Long): List<ChatMessageEntity> =
        chatDao.getMessagesSnapshot(sessionId)

    suspend fun createSession(title: String, mode: PromptMode): Long {
        return chatDao.insertSession(
            ChatSessionEntity(
                title = title.take(48).ifBlank { "New Conversation" },
                mode = mode.name,
                lastPreview = "",
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun appendMessage(
        sessionId: Long,
        role: ChatRole,
        content: String,
        actionLabel: String? = null,
        isSampleOutput: Boolean = false
    ): Long {
        val now = System.currentTimeMillis()
        val id = chatDao.insertMessage(
            ChatMessageEntity(
                sessionId = sessionId,
                role = role.name,
                content = content,
                actionLabel = actionLabel,
                isSampleOutput = isSampleOutput,
                createdAt = now
            )
        )
        val existing = chatDao.getSessionById(sessionId)
        if (existing != null) {
            val updatedTitle = if (existing.title == "New Conversation" && role == ChatRole.USER) {
                content.trim().take(36)
            } else {
                existing.title
            }
            chatDao.updateSession(
                existing.copy(
                    title = updatedTitle,
                    lastPreview = content.replace('\n', ' ').take(90),
                    updatedAt = now
                )
            )
        }
        return id
    }

    suspend fun updateSessionMode(sessionId: Long, mode: PromptMode) {
        val existing = chatDao.getSessionById(sessionId) ?: return
        chatDao.updateSession(existing.copy(mode = mode.name))
    }

    suspend fun deleteSession(sessionId: Long) {
        chatDao.deleteSession(sessionId)
    }

    suspend fun clearAllSessions() {
        chatDao.clearAllSessions()
    }
}
