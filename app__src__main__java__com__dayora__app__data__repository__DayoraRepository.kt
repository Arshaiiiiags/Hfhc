package com.dayora.app.data.repository

import com.dayora.app.core.backup.BackupManager
import com.dayora.app.data.local.DayoraDatabase
import com.dayora.app.data.local.FocusSessionEntity
import com.dayora.app.data.local.GoalEntity
import com.dayora.app.data.local.HabitEntity
import com.dayora.app.data.local.HabitLogEntity
import com.dayora.app.data.local.ImportantEventEntity
import com.dayora.app.data.local.JournalEntryEntity
import com.dayora.app.data.local.MilestoneEntity
import com.dayora.app.data.local.TaskEntity
import kotlinx.coroutines.flow.Flow

class DayoraRepository(private val db: DayoraDatabase) {
    private val backupManager = BackupManager(db)

    val tasks: Flow<List<TaskEntity>> = db.taskDao().observeAll()
    val goals: Flow<List<GoalEntity>> = db.goalDao().observeAll()
    val milestones: Flow<List<MilestoneEntity>> = db.goalDao().observeAllMilestones()
    val habits: Flow<List<HabitEntity>> = db.habitDao().observeHabits()
    val habitLogs: Flow<List<HabitLogEntity>> = db.habitDao().observeLogs()
    val focusSessions: Flow<List<FocusSessionEntity>> = db.focusDao().observeAll()
    val journalEntries: Flow<List<JournalEntryEntity>> = db.journalDao().observeAll()
    val events: Flow<List<ImportantEventEntity>> = db.eventDao().observeAll()

    suspend fun saveTask(task: TaskEntity): Long = db.taskDao().upsert(task)
    suspend fun deleteTask(task: TaskEntity) = db.taskDao().delete(task)

    suspend fun saveGoal(goal: GoalEntity): Long = db.goalDao().upsertGoal(goal)
    suspend fun deleteGoal(goal: GoalEntity) = db.goalDao().deleteGoal(goal)
    suspend fun saveMilestone(milestone: MilestoneEntity): Long = db.goalDao().upsertMilestone(milestone)
    suspend fun deleteMilestone(milestone: MilestoneEntity) = db.goalDao().deleteMilestone(milestone)

    suspend fun saveHabit(habit: HabitEntity): Long = db.habitDao().upsertHabit(habit)
    suspend fun deleteHabit(habit: HabitEntity) = db.habitDao().deleteHabit(habit)
    suspend fun toggleHabitLog(habitId: Long, dateIso: String, completed: Boolean) {
        if (completed) {
            db.habitDao().upsertLog(HabitLogEntity(habitId, dateIso, true))
        } else {
            db.habitDao().deleteLog(habitId, dateIso)
        }
    }

    suspend fun logFocusSession(session: FocusSessionEntity) = db.focusDao().insert(session)

    suspend fun saveJournal(entry: JournalEntryEntity): Long = db.journalDao().upsert(entry)
    suspend fun deleteJournal(entry: JournalEntryEntity) = db.journalDao().delete(entry)

    suspend fun saveEvent(event: ImportantEventEntity): Long = db.eventDao().upsert(event)
    suspend fun deleteEvent(event: ImportantEventEntity) = db.eventDao().delete(event)

    suspend fun exportBackupJson(): String = backupManager.exportJson()
    suspend fun importBackupJson(rawJson: String): Result<Int> = backupManager.importJson(rawJson)

    suspend fun clearAllData() {
        db.taskDao().clearAll()
        db.goalDao().clearMilestones()
        db.goalDao().clearGoals()
        db.habitDao().clearLogs()
        db.habitDao().clearHabits()
        db.focusDao().clearAll()
        db.journalDao().clearAll()
        db.eventDao().clearAll()
    }
}
