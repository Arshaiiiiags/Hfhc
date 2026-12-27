package com.dayora.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
enum class TaskPriority(val labelEn: String, val labelFa: String, val sortWeight: Int) {
    LOW("Low", "کم", 1),
    NORMAL("Normal", "عادی", 2),
    HIGH("High", "بالا", 3),
    URGENT("Urgent", "فوری", 4)
}

@Serializable
enum class TaskCategory(val labelEn: String, val labelFa: String) {
    UNIVERSITY("University", "دانشگاه"),
    WORK("Work", "کار"),
    PERSONAL("Personal", "شخصی"),
    EXERCISE("Exercise & Activities", "ورزش و فعالیت"),
    FAMILY("Family", "خانواده"),
    SHOPPING("Shopping", "خرید"),
    ENTERTAINMENT("Entertainment", "سرگرمی"),
    OTHER("Other", "سایر")
}

@Serializable
enum class RecurrenceType(val labelEn: String, val labelFa: String) {
    NONE("Once", "یکبار"),
    DAILY("Daily", "روزانه"),
    WEEKLY("Weekly", "هفتگی"),
    MONTHLY("Monthly", "ماهانه"),
    CUSTOM("Custom", "سفارشی")
}

@Serializable
enum class GoalLevel(val labelEn: String, val labelFa: String) {
    DAILY("Daily", "روزانه"),
    WEEKLY("Weekly", "هفتگی"),
    MONTHLY("Monthly", "ماهانه"),
    YEARLY("Yearly", "سالانه")
}

@Serializable
enum class EventType(val labelEn: String, val labelFa: String) {
    BIRTHDAY("Birthday", "تولد"),
    ANNIVERSARY("Anniversary", "سالگرد"),
    EXAM("Exam", "امتحان"),
    DEADLINE("University Deadline", "مهلت دانشگاهی"),
    PERSONAL("Personal Event", "رویداد شخصی")
}

@Serializable
@Entity(
    tableName = "tasks",
    indices = [Index("dateIso"), Index("goalId")]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val dateIso: String,
    val startTime: String = "",
    val endTime: String = "",
    val priority: TaskPriority = TaskPriority.NORMAL,
    val category: TaskCategory = TaskCategory.PERSONAL,
    val recurrence: RecurrenceType = RecurrenceType.NONE,
    val customRecurrenceDays: Int = 0,
    val reminderMinutesBefore: Int? = null,
    val isCompleted: Boolean = false,
    val progressPercent: Int = 0,
    val goalId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val level: GoalLevel = GoalLevel.DAILY,
    val startDateIso: String,
    val deadlineIso: String,
    val progressPercent: Int = 0,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "milestones",
    foreignKeys = [
        ForeignKey(
            entity = GoalEntity::class,
            parentColumns = ["id"],
            childColumns = ["goalId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("goalId")]
)
data class MilestoneEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goalId: Long,
    val title: String,
    val isCompleted: Boolean = false
)

@Serializable
@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "Personal",
    val targetDaysPerWeek: Int = 7,
    val reminderTime: String = "",
    val colorHex: Long = 0xFFA855F7,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "habit_logs",
    primaryKeys = ["habitId", "dateIso"],
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class HabitLogEntity(
    val habitId: Long,
    val dateIso: String,
    val isCompleted: Boolean = true
)

@Serializable
@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val durationMinutes: Int,
    val mode: String = "WORK",
    val dateIso: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "journal_entries", indices = [Index("dateIso")])
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateIso: String,
    val title: String,
    val content: String,
    val mood: String = "Calm",
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(tableName = "important_events", indices = [Index("dateIso")])
data class ImportantEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateIso: String,
    val type: EventType = EventType.PERSONAL,
    val notes: String = "",
    val reminderEnabled: Boolean = true
)
