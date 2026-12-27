package com.dayora.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayora.app.core.calendar.JalaliDate
import com.dayora.app.data.local.GoalLevel
import com.dayora.app.ui.components.AnimatedProgressRing
import com.dayora.app.ui.components.GlassCard
import com.dayora.app.ui.components.SectionHeader
import com.dayora.app.ui.navigation.DayoraRoute
import com.dayora.app.ui.theme.LocalDayoraPalette
import com.dayora.app.ui.theme.LocalIsPersian
import com.dayora.app.ui.viewmodel.DayoraUiState
import com.dayora.app.ui.viewmodel.MainViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    state: DayoraUiState,
    vm: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val palette = LocalDayoraPalette.current
    val isFa = LocalIsPersian.current
    val today = LocalDate.now()
    val todayIso = today.toString()
    val jalaliToday = JalaliDate.today()
    val currentTime = LocalTime.now().format(
        DateTimeFormatter.ofPattern(if (state.prefs.use24HourFormat) "HH:mm" else "hh:mm a")
    )

    val todayTasks = state.tasks.filter { it.dateIso == todayIso }
    val completedCount = todayTasks.count { it.isCompleted }
    val remainingCount = todayTasks.size - completedCount
    val progress = if (todayTasks.isEmpty()) 0f else completedCount.toFloat() / todayTasks.size
    val dailyGoals = state.goals.filter { it.level == GoalLevel.DAILY && !it.isCompleted }
    val activeGoals = state.goals.filter { !it.isCompleted }
    val upcomingEvents = state.events.filter { it.dateIso >= todayIso }.take(3)

    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> if (isFa) "صبح بخیر" else "Good morning"
        in 12..17 -> if (isFa) "عصر بخیر" else "Good afternoon"
        else -> if (isFa) "شب بخیر" else "Good evening"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("$greeting, ${state.prefs.userName}", color = palette.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(jalaliToday.format(isFa), color = palette.primary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text(today.format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy")), color = palette.textSecondary, fontSize = 12.sp)
                }
                Text(currentTime, color = palette.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Black)
            }
        }

        // Global Search Bar
        item {
            OutlinedTextField(
                value = state.globalSearchQuery,
                onValueChange = { vm.setSearchQuery(it) },
                placeholder = { Text(if (isFa) "جستجو در کارها، اهداف، عادت‌ها، یادداشت‌ها..." else "Search tasks, goals, habits, notes...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        if (state.globalSearchQuery.isNotBlank()) {
            val q = state.globalSearchQuery.trim()
            val taskHits = state.tasks.filter { it.title.contains(q, true) || it.description.contains(q, true) }
            val goalHits = state.goals.filter { it.title.contains(q, true) }
            val journalHits = state.journalEntries.filter { it.title.contains(q, true) || it.content.contains(q, true) }
            item {
                GlassCard(accentBorder = true) {
                    Text(
                        if (isFa) "نتایج جستجو (${taskHits.size + goalHits.size + journalHits.size})"
                        else "Search Results (${taskHits.size + goalHits.size + journalHits.size})",
                        color = palette.primary,
                        fontWeight = FontWeight.Bold
                    )
                    taskHits.take(4).forEach { Text("• [Task] ${it.title}", color = palette.textPrimary, fontSize = 13.sp) }
                    goalHits.take(3).forEach { Text("• [Goal] ${it.title}", color = palette.textPrimary, fontSize = 13.sp) }
                    journalHits.take(3).forEach { Text("• [Journal] ${it.title}", color = palette.textPrimary, fontSize = 13.sp) }
                }
            }
        }

        // Premium MY DAY Card
        item {
            GlassCard(accentBorder = true) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (isFa) "روز من • MY DAY" else "MY DAY",
                            color = palette.primary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            if (isFa) "$completedCount انجام‌شده • $remainingCount باقی‌مانده"
                            else "$completedCount completed • $remainingCount remaining",
                            color = palette.textPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (isFa) "کل کارها: ${todayTasks.size}  |  اهداف روزانه: ${dailyGoals.size}"
                            else "Total tasks: ${todayTasks.size}  |  Daily goals: ${dailyGoals.size}",
                            color = palette.textSecondary,
                            fontSize = 12.sp
                        )
                        val goalAvg = if (dailyGoals.isEmpty()) 0f else dailyGoals.map { it.progressPercent }.average().toFloat() / 100f
                        LinearProgressIndicator(
                            progress = { goalAvg },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = palette.secondary,
                            trackColor = palette.surfaceVariant
                        )
                    }
                    Spacer(Modifier.padding(horizontal = 6.dp))
                    AnimatedProgressRing(progress = progress, size = 86.dp, strokeWidth = 9.dp)
                }
            }
        }

        // Offline Smart Suggestions
        if (state.suggestions.isNotEmpty()) {
            item {
                SectionHeader(if (isFa) "پیشنهاد هوشمند آفلاین" else "Smart Suggestions")
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.suggestions.forEach { s ->
                        GlassCard {
                            Text(if (isFa) s.titleFa else s.titleEn, color = palette.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(if (isFa) s.detailFa else s.detailEn, color = palette.textSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Today's Tasks
        item {
            SectionHeader(
                title = if (isFa) "کارهای امروز" else "Today's Tasks",
                actionText = if (isFa) "مشاهده همه" else "See all",
                onAction = { onNavigate(DayoraRoute.Tasks.route) }
            )
        }
        items(todayTasks.take(5), key = { it.id }) { task ->
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = { vm.toggleTaskCompletion(task) }) {
                        Icon(
                            if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = if (task.isCompleted) palette.success else palette.primary
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(task.title, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${if (isFa) task.category.labelFa else task.category.labelEn} • ${task.startTime.ifBlank { task.priority.labelEn }}",
                            color = palette.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Active Goals
        item {
            SectionHeader(
                title = if (isFa) "اهداف فعال (${activeGoals.size})" else "Active Goals (${activeGoals.size})",
                actionText = if (isFa) "اهداف" else "Goals",
                onAction = { onNavigate(DayoraRoute.Goals.route) }
            )
        }
        items(activeGoals.take(3), key = { "g_${it.id}" }) { goal ->
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    AnimatedProgressRing(progress = goal.progressPercent / 100f, size = 48.dp, strokeWidth = 5.dp)
                    Column {
                        Text(goal.title, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                        Text("${if (isFa) goal.level.labelFa else goal.level.labelEn} • ${goal.deadlineIso}", color = palette.textSecondary, fontSize = 11.sp)
                    }
                }
            }
        }

        // Upcoming Events
        if (upcomingEvents.isNotEmpty()) {
            item {
                SectionHeader(if (isFa) "رویدادهای پیش رو" else "Upcoming Events")
            }
            items(upcomingEvents, key = { "e_${it.id}" }) { event ->
                GlassCard {
                    Text(event.title, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                    Text("${if (isFa) event.type.labelFa else event.type.labelEn} • ${event.dateIso}", color = palette.secondary, fontSize = 12.sp)
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}
