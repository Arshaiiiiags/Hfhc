package com.dayora.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dayora.app.core.notifications.ReminderScheduler
import com.dayora.app.core.preferences.UserPreferences
import com.dayora.app.core.preferences.UserPreferencesRepository
import com.dayora.app.core.suggestions.SmartSuggestion
import com.dayora.app.core.suggestions.SmartSuggestionEngine
import com.dayora.app.data.local.DayoraDatabase
import com.dayora.app.data.local.FocusSessionEntity
import com.dayora.app.data.local.GoalEntity
import com.dayora.app.data.local.HabitEntity
import com.dayora.app.data.local.HabitLogEntity
import com.dayora.app.data.local.ImportantEventEntity
import com.dayora.app.data.local.JournalEntryEntity
import com.dayora.app.data.local.MilestoneEntity
import com.dayora.app.data.local.TaskEntity
import com.dayora.app.data.local.RecurrenceType
import com.dayora.app.data.repository.DayoraRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DayoraUiState(
    val prefs: UserPreferences = UserPreferences(),
    val selectedDateIso: String = LocalDate.now().toString(),
    val tasks: List<TaskEntity> = emptyList(),
    val goals: List<GoalEntity> = emptyList(),
    val milestones: List<MilestoneEntity> = emptyList(),
    val habits: List<HabitEntity> = emptyList(),
    val habitLogs: List<HabitLogEntity> = emptyList(),
    val focusSessions: List<FocusSessionEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val events: List<ImportantEventEntity> = emptyList(),
    val suggestions: List<SmartSuggestion> = emptyList(),
    val globalSearchQuery: String = "",
    val statusMessage: String? = null
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = DayoraDatabase.getInstance(application)
    private val repo = DayoraRepository(db)
    private val prefsRepo = UserPreferencesRepository(application)

    private val selectedDate = MutableStateFlow(LocalDate.now().toString())
    private val searchQuery = MutableStateFlow("")
    private val statusMsg = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DayoraUiState> = combine(
        prefsRepo.preferencesFlow,
        selectedDate,
        repo.tasks,
        repo.goals,
        repo.milestones
    ) { prefs, dateIso, tasks, goals, milestones ->
        DayoraUiState(
            prefs = prefs,
            selectedDateIso = dateIso,
            tasks = tasks,
            goals = goals,
            milestones = milestones,
            suggestions = SmartSuggestionEngine.generate(tasks, LocalDate.now().toString())
        )
    }.combine(
        combine(repo.habits, repo.habitLogs, repo.focusSessions, repo.journalEntries, repo.events) { h, hl, f, j, e ->
            Triple(Pair(h, hl), f, Pair(j, e))
        }
    ) { state, extra ->
        state.copy(
            habits = extra.first.first,
            habitLogs = extra.first.second,
            focusSessions = extra.second,
            journalEntries = extra.third.first,
            events = extra.third.second
        )
    }.combine(combine(searchQuery, statusMsg) { q, m -> q to m }) { state, (q, m) ->
        state.copy(globalSearchQuery = q, statusMessage = m)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DayoraUiState())

    fun selectDate(dateIso: String) { selectedDate.value = dateIso }
    fun setSearchQuery(query: String) { searchQuery.value = query }
    fun clearStatusMessage() { statusMsg.value = null }

    fun completeOnboarding(name: String, styleId: String, lang: String, persianCal: Boolean) {
        viewModelScope.launch {
            prefsRepo.completeOnboarding(name, styleId, lang, persianCal)
        }
    }

    fun updateUserName(name: String) = viewModelScope.launch { prefsRepo.updateUserName(name) }
    fun selectTheme(id: String) = viewModelScope.launch { prefsRepo.selectTheme(id) }
    fun saveCustomTheme(p: Long, s: Long, bg: Long, sf: Long) = viewModelScope.launch {
        prefsRepo.saveCustomTheme(p, s, bg, sf)
    }
    fun setVisualStyle(id: String) = viewModelScope.launch { prefsRepo.setVisualStyle(id) }
    fun setLanguage(code: String) = viewModelScope.launch { prefsRepo.setLanguage(code) }
    fun setPersianCalendar(enabled: Boolean) = viewModelScope.launch { prefsRepo.setPersianCalendar(enabled) }
    fun setStartWeekOnSaturday(enabled: Boolean) = viewModelScope.launch { prefsRepo.setStartWeekOnSaturday(enabled) }
    fun setUse24Hour(enabled: Boolean) = viewModelScope.launch { prefsRepo.setUse24Hour(enabled) }
    fun setAnimationsEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setAnimationsEnabled(enabled) }
    fun setNotificationsEnabled(enabled: Boolean) = viewModelScope.launch { prefsRepo.setNotificationsEnabled(enabled) }
    fun setFocusDurations(w: Int, s: Int, l: Int) = viewModelScope.launch { prefsRepo.setFocusDurations(w, s, l) }

    fun saveTask(task: TaskEntity) {
        viewModelScope.launch {
            val id = repo.saveTask(task)
            if (uiState.value.prefs.notificationsEnabled && task.reminderMinutesBefore != null && !task.isCompleted) {
                ReminderScheduler.scheduleReminder(
                    context = getApplication(),
                    uniqueKey = "task_$id",
                    title = task.title,
                    message = if (task.startTime.isNotBlank()) "Scheduled at ${task.startTime}" else "Task reminder",
                    delayMillis = (task.reminderMinutesBefore * 60_000L).coerceAtLeast(60_000L),
                    notificationId = id.toInt()
                )
            }
            if (task.goalId != null) recalcGoalProgress(task.goalId)
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            val completed = !task.isCompleted
            repo.saveTask(
                task.copy(
                    isCompleted = completed,
                    progressPercent = if (completed) 100 else 0
                )
            )
            // Schedule next instance for recurring tasks when completed
            if (completed && task.recurrence != RecurrenceType.NONE) {
                val baseDate = runCatching { LocalDate.parse(task.dateIso) }.getOrDefault(LocalDate.now())
                val nextDate = when (task.recurrence) {
                    RecurrenceType.DAILY -> baseDate.plusDays(1)
                    RecurrenceType.WEEKLY -> baseDate.plusWeeks(1)
                    RecurrenceType.MONTHLY -> baseDate.plusMonths(1)
                    RecurrenceType.CUSTOM -> baseDate.plusDays(task.customRecurrenceDays.coerceAtLeast(1).toLong())
                    RecurrenceType.NONE -> baseDate
                }
                repo.saveTask(
                    task.copy(
                        id = 0,
                        dateIso = nextDate.toString(),
                        isCompleted = false,
                        progressPercent = 0,
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            if (task.goalId != null) recalcGoalProgress(task.goalId)
        }
    }

    fun duplicateTask(task: TaskEntity) = viewModelScope.launch {
        repo.saveTask(task.copy(id = 0, isCompleted = false, progressPercent = 0, createdAt = System.currentTimeMillis()))
    }

    fun rescheduleTask(task: TaskEntity, newDateIso: String) = viewModelScope.launch {
        repo.saveTask(task.copy(dateIso = newDateIso))
    }

    fun deleteTask(task: TaskEntity) = viewModelScope.launch {
        repo.deleteTask(task)
        ReminderScheduler.cancelReminder(getApplication(), "task_${task.id}")
        if (task.goalId != null) recalcGoalProgress(task.goalId)
    }

    fun saveGoal(goal: GoalEntity) = viewModelScope.launch { repo.saveGoal(goal) }
    fun deleteGoal(goal: GoalEntity) = viewModelScope.launch { repo.deleteGoal(goal) }

    fun saveMilestone(milestone: MilestoneEntity) = viewModelScope.launch {
        repo.saveMilestone(milestone)
        recalcGoalProgress(milestone.goalId)
    }

    fun toggleMilestone(milestone: MilestoneEntity) = viewModelScope.launch {
        repo.saveMilestone(milestone.copy(isCompleted = !milestone.isCompleted))
        recalcGoalProgress(milestone.goalId)
    }

    fun deleteMilestone(milestone: MilestoneEntity) = viewModelScope.launch {
        repo.deleteMilestone(milestone)
        recalcGoalProgress(milestone.goalId)
    }

    private suspend fun recalcGoalProgress(goalId: Long) {
        val state = uiState.value
        val goal = state.goals.firstOrNull { it.id == goalId } ?: return
        val ms = state.milestones.filter { it.goalId == goalId }
        val linkedTasks = state.tasks.filter { it.goalId == goalId }
        val total = ms.size + linkedTasks.size
        if (total == 0) return
        val done = ms.count { it.isCompleted } + linkedTasks.count { it.isCompleted }
        val pct = (done * 100) / total
        repo.saveGoal(goal.copy(progressPercent = pct, isCompleted = pct >= 100))
    }

    fun saveHabit(habit: HabitEntity) = viewModelScope.launch { repo.saveHabit(habit) }
    fun deleteHabit(habit: HabitEntity) = viewModelScope.launch { repo.deleteHabit(habit) }
    fun toggleHabitToday(habitId: Long, dateIso: String) = viewModelScope.launch {
        val exists = uiState.value.habitLogs.any { it.habitId == habitId && it.dateIso == dateIso && it.isCompleted }
        repo.toggleHabitLog(habitId, dateIso, !exists)
    }

    fun computeHabitStreak(habitId: Long): Int {
        val doneDates = uiState.value.habitLogs
            .filter { it.habitId == habitId && it.isCompleted }
            .map { it.dateIso }
            .toSet()
        var streak = 0
        var d = LocalDate.now()
        while (doneDates.contains(d.toString())) {
            streak++
            d = d.minusDays(1)
        }
        return streak
    }

    fun logFocusSession(durationMinutes: Int, mode: String) = viewModelScope.launch {
        repo.logFocusSession(
            FocusSessionEntity(
                durationMinutes = durationMinutes,
                mode = mode,
                dateIso = LocalDate.now().toString()
            )
        )
    }

    fun saveJournal(entry: JournalEntryEntity) = viewModelScope.launch { repo.saveJournal(entry) }
    fun deleteJournal(entry: JournalEntryEntity) = viewModelScope.launch { repo.deleteJournal(entry) }

    fun saveEvent(event: ImportantEventEntity) = viewModelScope.launch { repo.saveEvent(event) }
    fun deleteEvent(event: ImportantEventEntity) = viewModelScope.launch { repo.deleteEvent(event) }

    suspend fun exportBackupJson(): String = repo.exportBackupJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            repo.importBackupJson(rawJson)
                .onSuccess { count -> statusMsg.value = "Restored $count records successfully." }
                .onFailure { statusMsg.value = "Restore failed: invalid backup JSON." }
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repo.clearAllData()
            statusMsg.value = "All local data cleared."
        }
    }
}
