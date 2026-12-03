package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ChatRole {
    USER,
    ASSISTANT,
    DEVICE_ACTION
}

enum class PromptMode(val label: String, val badge: String) {
    SMART_CHAT("Smart Chat", "CHAT"),
    STUDY("Study", "STUDY"),
    CODE("Code", "CODE"),
    WRITE("Write", "WRITE")
}

@Entity(tableName = "chat_sessions")
data class ChatSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val mode: String = PromptMode.SMART_CHAT.name,
    val lastPreview: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "chat_messages",
    foreignKeys = [
        ForeignKey(
            entity = ChatSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["sessionId"])]
)
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val role: String,
    val content: String,
    val actionLabel: String? = null,
    val isSampleOutput: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
