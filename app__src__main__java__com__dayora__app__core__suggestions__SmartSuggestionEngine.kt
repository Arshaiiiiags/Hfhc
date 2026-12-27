package com.dayora.app.core.suggestions

import com.dayora.app.data.local.TaskEntity
import com.dayora.app.data.local.TaskPriority

data class SmartSuggestion(
    val titleEn: String,
    val titleFa: String,
    val detailEn: String,
    val detailFa: String,
    val relatedTaskId: Long? = null
)

/**
 * Fully offline scheduling suggestion engine driven by priority, deadlines, and open slots.
 */
object SmartSuggestionEngine {
    fun generate(tasks: List<TaskEntity>, todayIso: String): List<SmartSuggestion> {
        val pending = tasks.filter { !it.isCompleted }
        val suggestions = mutableListOf<SmartSuggestion>()

        val urgentToday = pending.filter {
            it.priority == TaskPriority.URGENT && it.dateIso <= todayIso
        }
        urgentToday.firstOrNull()?.let { task ->
            suggestions.add(
                SmartSuggestion(
                    titleEn = "Tackle urgent task first",
                    titleFa = "کار فوری را در اولویت بگذارید",
                    detailEn = "\"${task.title}\" is urgent. Block your next 45-minute focus session.",
                    detailFa = "«${task.title}» فوری است. یک جلسه تمرکز ۴۵ دقیقه‌ای اختصاص دهید.",
                    relatedTaskId = task.id
                )
            )
        }

        val overdue = pending.filter { it.dateIso < todayIso }
        if (overdue.isNotEmpty()) {
            suggestions.add(
                SmartSuggestion(
                    titleEn = "${overdue.size} overdue task(s)",
                    titleFa = "${overdue.size} کار عقب‌افتاده",
                    detailEn = "Consider rescheduling them to today or breaking them into smaller steps.",
                    detailFa = "پیشنهاد می‌شود آنها را به امروز منتقل کنید یا به قدم‌های کوچک‌تر تقسیم کنید."
                )
            )
        }

        val todayTasks = pending.filter { it.dateIso == todayIso }
        if (todayTasks.size >= 6) {
            suggestions.add(
                SmartSuggestion(
                    titleEn = "Heavy day ahead",
                    titleFa = "روز شلوغی در پیش است",
                    detailEn = "You have ${todayTasks.size} pending tasks today. Move low-priority items to tomorrow.",
                    detailFa = "${todayTasks.size} کار برای امروز باقی مانده است. کارهای کم‌اهمیت را به فردا منتقل کنید."
                )
            )
        } else if (todayTasks.isEmpty()) {
            suggestions.add(
                SmartSuggestion(
                    titleEn = "Clear schedule today",
                    titleFa = "برنامه امروز آزاد است",
                    detailEn = "Great time to advance a weekly goal or complete a deep focus session.",
                    detailFa = "زمان مناسبی برای پیشرفت در اهداف هفتگی یا یک جلسه تمرکز عمیق است."
                )
            )
        }

        return suggestions
    }
}
