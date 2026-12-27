package com.dayora.app.core.backup

import com.dayora.app.data.local.DayoraDatabase
import com.dayora.app.data.local.FocusSessionEntity
import com.dayora.app.data.local.GoalEntity
import com.dayora.app.data.local.HabitEntity
import com.dayora.app.data.local.HabitLogEntity
import com.dayora.app.data.local.ImportantEventEntity
import com.dayora.app.data.local.JournalEntryEntity
import com.dayora.app.data.local.MilestoneEntity
import com.dayora.app.data.local.TaskEntity
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class DayoraBackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val tasks: List<TaskEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val milestones: List<MilestoneEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitLogs: List<HabitLogEntity> = emptyList(),
    val focusSessions: List<FocusSessionEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val events: List<ImportantEventEntity> = emptyList()
)

class BackupManager(private val db: DayoraDatabase) {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    suspend fun exportJson(): String {
        val payload = DayoraBackupPayload(
            tasks = db.taskDao().getAllOnce(),
            goals = db.goalDao().getAllOnce(),
            milestones = db.goalDao().getAllMilestonesOnce(),
            habits = db.habitDao().getHabitsOnce(),
            habitLogs = db.habitDao().getLogsOnce(),
            focusSessions = db.focusDao().getAllOnce(),
            journalEntries = db.journalDao().getAllOnce(),
            events = db.eventDao().getAllOnce()
        )
        return json.encodeToString(payload)
    }

    suspend fun importJson(rawJson: String): Result<Int> = runCatching {
        val payload = json.decodeFromString<DayoraBackupPayload>(rawJson)
        db.taskDao().upsertAll(payload.tasks)
        db.goalDao().upsertGoals(payload.goals)
        db.goalDao().upsertMilestones(payload.milestones)
        db.habitDao().upsertHabits(payload.habits)
        db.habitDao().upsertLogs(payload.habitLogs)
        db.focusDao().insertAll(payload.focusSessions)
        db.journalDao().upsertAll(payload.journalEntries)
        db.eventDao().upsertAll(payload.events)
        payload.tasks.size + payload.goals.size + payload.habits.size +
            payload.journalEntries.size + payload.events.size
    }
}
