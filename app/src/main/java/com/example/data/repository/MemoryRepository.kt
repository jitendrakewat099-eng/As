package com.example.data.repository

import com.example.data.local.MemoryCategory
import com.example.data.local.MemoryDao
import com.example.data.local.MemoryEntity
import kotlinx.coroutines.flow.Flow

data class DetectedMemory(
    val category: MemoryCategory,
    val title: String,
    val content: String
)

class MemoryRepository(private val memoryDao: MemoryDao) {
    val allMemories: Flow<List<MemoryEntity>> = memoryDao.observeAllMemories()

    suspend fun getSnapshot(): List<MemoryEntity> = memoryDao.getAllMemoriesSnapshot()

    suspend fun addMemory(
        category: MemoryCategory,
        title: String,
        content: String
    ): Long {
        val now = System.currentTimeMillis()
        return memoryDao.insertMemory(
            MemoryEntity(
                category = category.name,
                title = title.trim(),
                content = content.trim(),
                createdAt = now,
                updatedAt = now
            )
        )
    }

    suspend fun updateMemory(memory: MemoryEntity, newCategory: MemoryCategory, newTitle: String, newContent: String) {
        memoryDao.updateMemory(
            memory.copy(
                category = newCategory.name,
                title = newTitle.trim(),
                content = newContent.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteMemory(memory: MemoryEntity) {
        memoryDao.deleteMemory(memory)
    }

    suspend fun clearAll() {
        memoryDao.clearAllMemories()
    }

    fun buildContextString(memories: List<MemoryEntity>): String {
        if (memories.isEmpty()) return ""
        return memories.take(12).joinToString(separator = "\n") { mem ->
            "- [${mem.category}] ${mem.title}: ${mem.content}"
        }
    }

    /**
     * Detects explicit personal details or "remember that..." statements in English, Hinglish, or Hindi
     * so AABHA can persist helpful context automatically.
     */
    fun detectMemoryInPrompt(prompt: String): DetectedMemory? {
        val trimmed = prompt.trim()
        val lower = trimmed.lowercase()

        val nameEnglish = Regex("(?:my name is|call me|i am)\\s+([A-Za-z][A-Za-z\\s]{1,24})", RegexOption.IGNORE_CASE)
            .find(trimmed)
        if (nameEnglish != null) {
            val extractedName = nameEnglish.groupValues[1].trim().split(Regex("\\s+")).take(2).joinToString(" ")
            return DetectedMemory(
                category = MemoryCategory.IDENTITY,
                title = "User Name",
                content = extractedName
            )
        }

        val nameHindi = Regex("(?:मेरा नाम|मुझे)\\s+([^\\s,।?!]{2,24})(?:\\s+है|\\s+कहते|\\s+बोलो)?")
            .find(trimmed)
        if (nameHindi != null) {
            return DetectedMemory(
                category = MemoryCategory.IDENTITY,
                title = "User Name",
                content = nameHindi.groupValues[1].trim()
            )
        }

        val rememberPrefix = listOf(
            "remember that ",
            "remember ",
            "note that ",
            "save this: ",
            "याद रखना ",
            "याद रखो ",
            "नोट कर लो "
        ).firstOrNull { lower.startsWith(it) || trimmed.startsWith(it) }

        if (rememberPrefix != null) {
            val detail = trimmed.substring(rememberPrefix.length).trim()
            if (detail.length >= 4) {
                val category = when {
                    listOf("study", "exam", "learn", "course", "पढ़ाई", "परीक्षा").any { it in lower } -> MemoryCategory.STUDY
                    listOf("prefer", "like", "favorite", "पसंद").any { it in lower } -> MemoryCategory.PREFERENCE
                    else -> MemoryCategory.NOTE
                }
                val title = detail.split(Regex("\\s+")).take(4).joinToString(" ")
                return DetectedMemory(category = category, title = title, content = detail)
            }
        }

        val studyingMatch = Regex("(?:i am studying|studying|preparing for|learning)\\s+([^.!?]{3,50})", RegexOption.IGNORE_CASE)
            .find(trimmed)
        if (studyingMatch != null) {
            val topic = studyingMatch.groupValues[1].trim()
            return DetectedMemory(
                category = MemoryCategory.STUDY,
                title = "Study Focus",
                content = topic
            )
        }

        return null
    }
}
