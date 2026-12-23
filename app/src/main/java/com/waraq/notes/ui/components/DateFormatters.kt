package com.waraq.notes.ui.components

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatRelativeArabicTime(timestampMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
    val diffMs = (nowMillis - timestampMillis).coerceAtLeast(0L)
    val minutes = diffMs / 60_000L
    val hours = minutes / 60L
    val days = hours / 24L

    return when {
        minutes < 1 -> "الآن"
        minutes == 1L -> "منذ دقيقة"
        minutes == 2L -> "منذ دقيقتين"
        minutes in 3..10 -> "منذ $minutes دقائق"
        minutes < 60 -> "منذ $minutes دقيقة"
        hours == 1L -> "منذ ساعة"
        hours == 2L -> "منذ ساعتين"
        hours in 3..10 -> "منذ $hours ساعات"
        hours < 24 -> "منذ $hours ساعة"
        days == 1L -> "أمس"
        days == 2L -> "منذ يومين"
        days in 3..6 -> "منذ $days أيام"
        else -> SimpleDateFormat("d MMM", Locale("ar")).format(Date(timestampMillis))
    }
}

fun formatEditorDateArabic(timestampMillis: Long): String =
    SimpleDateFormat("EEEE، d MMMM · hh:mm a", Locale("ar")).format(Date(timestampMillis))
