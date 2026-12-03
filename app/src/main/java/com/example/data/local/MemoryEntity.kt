package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MemoryCategory(val label: String, val hindiLabel: String) {
    IDENTITY("Identity", "पहचान"),
    PREFERENCE("Preference", "पसंद"),
    STUDY("Study", "अध्ययन"),
    NOTE("Note", "नोट")
}

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String = MemoryCategory.NOTE.name,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
