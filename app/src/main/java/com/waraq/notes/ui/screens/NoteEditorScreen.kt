package com.waraq.notes.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AddTask
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.waraq.notes.data.ChecklistItem
import com.waraq.notes.data.Note
import com.waraq.notes.data.NoteCategory
import com.waraq.notes.data.NoteTint
import com.waraq.notes.ui.components.formatEditorDateArabic
import com.waraq.notes.ui.theme.LocalIsDarkTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NoteEditorScreen(
    initialNote: Note,
    isExistingNote: Boolean,
    onSaveAndClose: (Note) -> Unit,
    onDeleteAndClose: (Note) -> Unit
) {
    var title by remember(initialNote.id) { mutableStateOf(initialNote.title) }
    var content by remember(initialNote.id) { mutableStateOf(initialNote.content) }
    var category by remember(initialNote.id) { mutableStateOf(initialNote.category) }
    var tint by remember(initialNote.id) { mutableStateOf(initialNote.tint) }
    var checklist by remember(initialNote.id) { mutableStateOf(initialNote.checklist) }
    var tags by remember(initialNote.id) { mutableStateOf(initialNote.tags) }
    var isPinned by remember(initialNote.id) { mutableStateOf(initialNote.isPinned) }
    var isArchived by remember(initialNote.id) { mutableStateOf(initialNote.isArchived) }
    var newTaskText by remember { mutableStateOf("") }
    var newTagText by remember { mutableStateOf("") }
    var showTaskInput by remember { mutableStateOf(initialNote.checklist.isNotEmpty()) }

    val isDark = LocalIsDarkTheme.current
    val animatedBg by animateColorAsState(
        targetValue = tint.background(isDark),
        animationSpec = tween(280),
        label = "editorBg"
    )
    val borderTint = tint.border(isDark)

    fun currentNote(): Note = initialNote.copy(
        title = title.trim(),
        content = content.trim(),
        category = category,
        tint = tint,
        checklist = checklist.filter { it.text.isNotBlank() },
        tags = tags.filter { it.isNotBlank() },
        isPinned = isPinned,
        isArchived = isArchived
    )

    BackHandler {
        onSaveAndClose(currentNote())
    }

    val liveWordCount = remember(title, content) {
        "$title $content"
            .trim()
            .split(Regex("\\s+"))
            .count { it.isNotBlank() }
    }

    Surface(
        color = animatedBg,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Minimal Editorial Top Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { onSaveAndClose(currentNote()) }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "حفظ والعودة",
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(
                            imageVector = if (isPinned) Icons.Rounded.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "تثبيت",
                            tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { isArchived = !isArchived }) {
                        Icon(
                            imageVector = if (isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                            contentDescription = "أرشفة",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isExistingNote) {
                        IconButton(onClick = { onDeleteAndClose(initialNote) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "حذف",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { onSaveAndClose(currentNote()) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "حفظ",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }

            // Scrollable Distraction-Free Canvas
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp)
            ) {
                // Metadata line: timestamp + category chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatEditorDateArabic(initialNote.updatedAtMillis),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    Text(
                        text = "$liveWordCount كلمة",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Category selector strip
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(NoteCategory.entries.filter { it != NoteCategory.ALL }) { cat ->
                        val selected = cat == category
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f)
                                )
                                .clickable { category = cat }
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = cat.labelAr,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Title field
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (title.isEmpty()) {
                        Text(
                            text = "عنوان المذكرة…",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        )
                    }
                    BasicTextField(
                        value = title,
                        onValueChange = { title = it },
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Body content field
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (content.isEmpty()) {
                        Text(
                            text = "ابدأ الكتابة بحرية…",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        )
                    }
                    BasicTextField(
                        value = content,
                        onValueChange = { content = it },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )
                }

                // Inline Checklist Builder
                if (checklist.isNotEmpty() || showTaskInput) {
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = borderTint)
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "قائمة المهام (${checklist.count { it.isDone }}/${checklist.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    checklist.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(
                                        if (item.isDone) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                                    )
                                    .border(
                                        1.2.dp,
                                        if (item.isDone) MaterialTheme.colorScheme.secondary
                                        else MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(7.dp)
                                    )
                                    .clickable {
                                        checklist = checklist.map {
                                            if (it.id == item.id) it.copy(isDone = !it.isDone) else it
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (item.isDone) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None
                                ),
                                color = if (item.isDone) MaterialTheme.colorScheme.outlineVariant
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { checklist = checklist.filterNot { it.id == item.id } },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "إزالة المهمة",
                                    tint = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // Add new task input row
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.04f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (newTaskText.isEmpty()) {
                                Text(
                                    text = "أضف مهمة جديدة…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                            BasicTextField(
                                value = newTaskText,
                                onValueChange = { newTaskText = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(onDone = {
                                    if (newTaskText.isNotBlank()) {
                                        checklist = checklist + ChecklistItem(text = newTaskText.trim())
                                        newTaskText = ""
                                    }
                                }),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        IconButton(
                            onClick = {
                                if (newTaskText.isNotBlank()) {
                                    checklist = checklist + ChecklistItem(text = newTaskText.trim())
                                    newTaskText = ""
                                }
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "إضافة",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Tags Section
                Spacer(modifier = Modifier.height(24.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tags.forEach { tag ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f))
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#$tag",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "حذف الوسم",
                                tint = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { tags = tags.filterNot { it == tag } }
                            )
                        }
                    }

                    // Compact inline tag adder
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, borderTint, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = newTagText,
                            onValueChange = { newTagText = it },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = {
                                val cleaned = newTagText.trim().removePrefix("#")
                                if (cleaned.isNotBlank() && cleaned !in tags) {
                                    tags = tags + cleaned
                                }
                                newTagText = ""
                            }),
                            modifier = Modifier.width(84.dp),
                            decorationBox = { inner ->
                                if (newTagText.isEmpty()) {
                                    Text(
                                        text = "+ وسم",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.outlineVariant
                                    )
                                }
                                inner()
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }

            // Bottom Stationery Bar: Tint Swatches + Checklist Toggle
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(animatedBg)
            ) {
                HorizontalDivider(color = borderTint)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        NoteTint.entries.forEach { option ->
                            val selected = option == tint
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(option.background(isDark))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                        else option.border(isDark),
                                        shape = CircleShape
                                    )
                                    .clickable { tint = option },
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (showTaskInput) MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.06f)
                            )
                            .clickable { showTaskInput = !showTaskInput }
                            .padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddTask,
                            contentDescription = "مهام",
                            tint = if (showTaskInput) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "مهام",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (showTaskInput) MaterialTheme.colorScheme.secondary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
