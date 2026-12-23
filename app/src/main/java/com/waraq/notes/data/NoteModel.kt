package com.waraq.notes.data

import androidx.compose.ui.graphics.Color
import com.waraq.notes.ui.theme.NoteTintPalette
import com.waraq.notes.ui.theme.NoteTints
import java.util.UUID

enum class AppSection(val titleAr: String) {
    NOTES("المذكرات"),
    PINNED("المثبتة"),
    CHECKLISTS("المهام"),
    ARCHIVE("الأرشيف")
}

enum class NoteCategory(val labelAr: String) {
    ALL("الكل"),
    PERSONAL("شخصي"),
    WORK("العمل"),
    IDEAS("أفكار"),
    READING("قراءة"),
    TASKS("مهام")
}

enum class NoteTint(val labelAr: String, val palette: NoteTintPalette) {
    CLASSIC("ورق أبيض", NoteTints.Classic),
    WARM_SAND("رملي دافئ", NoteTints.WarmSand),
    SOFT_SAGE("نعناعي هادئ", NoteTints.SoftSage),
    MIST_BLUE("سماوي خافت", NoteTints.MistBlue),
    BLUSH_CLAY("طيني ناعم", NoteTints.BlushClay),
    OLIVE_MIST("زيتي لطيف", NoteTints.OliveMist);

    fun background(isDark: Boolean): Color =
        if (isDark) palette.darkBackground else palette.lightBackground

    fun border(isDark: Boolean): Color =
        if (isDark) palette.darkBorder else palette.lightBorder
}

data class ChecklistItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isDone: Boolean = false
)

data class Note(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val content: String,
    val category: NoteCategory = NoteCategory.PERSONAL,
    val tint: NoteTint = NoteTint.CLASSIC,
    val checklist: List<ChecklistItem> = emptyList(),
    val tags: List<String> = emptyList(),
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val updatedAtMillis: Long = System.currentTimeMillis()
) {
    val completedCount: Int get() = checklist.count { it.isDone }
    val hasChecklist: Boolean get() = checklist.isNotEmpty()
    val wordCount: Int
        get() = listOf(title, content)
            .joinToString(" ")
            .trim()
            .split(Regex("\\s+"))
            .count { it.isNotBlank() }
}
