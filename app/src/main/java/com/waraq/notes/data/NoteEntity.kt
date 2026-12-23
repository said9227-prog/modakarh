package com.waraq.notes.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val content: String,
    val category: String,
    val tint: String,
    val checklist: List<ChecklistItem>,
    val tags: List<String>,
    val isPinned: Boolean,
    val isArchived: Boolean,
    val updatedAtMillis: Long
)

fun NoteEntity.toDomain(): Note = Note(
    id = id,
    title = title,
    content = content,
    category = runCatching { NoteCategory.valueOf(category) }.getOrDefault(NoteCategory.PERSONAL),
    tint = runCatching { NoteTint.valueOf(tint) }.getOrDefault(NoteTint.CLASSIC),
    checklist = checklist,
    tags = tags,
    isPinned = isPinned,
    isArchived = isArchived,
    updatedAtMillis = updatedAtMillis
)

fun Note.toEntity(): NoteEntity = NoteEntity(
    id = id,
    title = title,
    content = content,
    category = category.name,
    tint = tint.name,
    checklist = checklist,
    tags = tags,
    isPinned = isPinned,
    isArchived = isArchived,
    updatedAtMillis = updatedAtMillis
)

/**
 * Lightweight zero-dependency Room TypeConverters using safe unit/record separators.
 */
class NoteConverters {
    private val itemSep = "\u001E"
    private val fieldSep = "\u001F"

    @TypeConverter
    fun fromChecklist(items: List<ChecklistItem>): String =
        items.joinToString(itemSep) { item ->
            listOf(
                escape(item.id),
                if (item.isDone) "1" else "0",
                escape(item.text)
            ).joinToString(fieldSep)
        }

    @TypeConverter
    fun toChecklist(raw: String): List<ChecklistItem> {
        if (raw.isBlank()) return emptyList()
        return raw.split(itemSep).mapNotNull { entry ->
            val parts = entry.split(fieldSep, limit = 3)
            if (parts.size < 3) return@mapNotNull null
            ChecklistItem(
                id = unescape(parts[0]),
                isDone = parts[1] == "1",
                text = unescape(parts[2])
            )
        }
    }

    @TypeConverter
    fun fromTags(tags: List<String>): String =
        tags.joinToString(itemSep) { escape(it) }

    @TypeConverter
    fun toTags(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return raw.split(itemSep).map { unescape(it) }.filter { it.isNotBlank() }
    }

    private fun escape(value: String): String =
        value.replace("\\", "\\\\")
            .replace(itemSep, "\\e")
            .replace(fieldSep, "\\f")

    private fun unescape(value: String): String =
        value.replace("\\f", fieldSep)
            .replace("\\e", itemSep)
            .replace("\\\\", "\\")
}
