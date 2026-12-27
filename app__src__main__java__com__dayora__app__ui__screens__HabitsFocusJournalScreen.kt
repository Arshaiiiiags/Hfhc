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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayora.app.data.local.EventType
import com.dayora.app.data.local.HabitEntity
import com.dayora.app.data.local.ImportantEventEntity
import com.dayora.app.data.local.JournalEntryEntity
import com.dayora.app.ui.components.AnimatedProgressRing
import com.dayora.app.ui.components.GlassCard
import com.dayora.app.ui.theme.LocalDayoraPalette
import com.dayora.app.ui.theme.LocalIsPersian
import com.dayora.app.ui.viewmodel.DayoraUiState
import com.dayora.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate

@Composable
fun HabitsFocusJournalScreen(state: DayoraUiState, vm: MainViewModel) {
    val palette = LocalDayoraPalette.current
    val isFa = LocalIsPersian.current
    var tab by remember { mutableStateOf("HABITS") } // HABITS, FOCUS, JOURNAL, EVENTS
    val todayIso = LocalDate.now().toString()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Text(if (isFa) "زندگی و تمرکز" else "Habits, Focus & Journal", color = palette.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "HABITS" to (if (isFa) "عادت‌ها" else "Habits"),
                    "FOCUS" to (if (isFa) "تمرکز" else "Focus"),
                    "JOURNAL" to (if (isFa) "یادداشت" else "Journal"),
                    "EVENTS" to (if (isFa) "رویدادها" else "Events")
                ).forEach { (id, lbl) ->
                    FilterChip(selected = tab == id, onClick = { tab = id }, label = { Text(lbl) })
                }
            }
        }

        when (tab) {
            "HABITS" -> {
                item {
                    var newHabit by remember { mutableStateOf("") }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newHabit,
                            onValueChange = { newHabit = it },
                            placeholder = { Text(if (isFa) "عادت جدید..." else "New habit...") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Button(onClick = {
                            if (newHabit.isNotBlank()) {
                                vm.saveHabit(HabitEntity(title = newHabit.trim()))
                                newHabit = ""
                            }
                        }) { Text(if (isFa) "افزودن" else "Add") }
                    }
                }
                items(state.habits, key = { it.id }) { habit ->
                    val doneToday = state.habitLogs.any { it.habitId == habit.id && it.dateIso == todayIso && it.isCompleted }
                    val streak = vm.computeHabitStreak(habit.id)
                    GlassCard {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { vm.toggleHabitToday(habit.id, todayIso) }) {
                                Icon(
                                    if (doneToday) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    null,
                                    tint = if (doneToday) palette.success else palette.primary
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(habit.title, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text(if (isFa) "زنجیره: $streak روز" else "Streak: $streak day(s)", color = palette.accent, fontSize = 12.sp)
                            }
                            IconButton(onClick = { vm.deleteHabit(habit) }) {
                                Icon(Icons.Default.Delete, null, tint = palette.danger)
                            }
                        }
                    }
                }
            }

            "FOCUS" -> {
                item {
                    var mode by remember { mutableStateOf("WORK") }
                    val totalSeconds = when (mode) {
                        "WORK" -> state.prefs.focusWorkMinutes * 60
                        "SHORT" -> state.prefs.focusShortBreakMinutes * 60
                        else -> state.prefs.focusLongBreakMinutes * 60
                    }
                    var remaining by remember(mode, totalSeconds) { mutableIntStateOf(totalSeconds) }
                    var running by remember { mutableStateOf(false) }

                    LaunchedEffect(running, remaining) {
                        if (running && remaining > 0) {
                            delay(1000L)
                            remaining--
                        } else if (running && remaining == 0) {
                            running = false
                            vm.logFocusSession(totalSeconds / 60, mode)
                        }
                    }

                    GlassCard(accentBorder = true) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = mode == "WORK", onClick = { running = false; mode = "WORK" }, label = { Text(if (isFa) "کار" else "Work") })
                            FilterChip(selected = mode == "SHORT", onClick = { running = false; mode = "SHORT" }, label = { Text(if (isFa) "استراحت کوتاه" else "Short Break") })
                            FilterChip(selected = mode == "LONG", onClick = { running = false; mode = "LONG" }, label = { Text(if (isFa) "استراحت طولانی" else "Long Break") })
                        }
                        Spacer(Modifier.height(16.dp))
                        val mm = remaining / 60
                        val ss = remaining % 60
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            AnimatedProgressRing(
                                progress = if (totalSeconds == 0) 0f else remaining.toFloat() / totalSeconds,
                                size = 148.dp,
                                strokeWidth = 12.dp,
                                label = "%02d:%02d".format(mm, ss)
                            )
                            Spacer(Modifier.height(16.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Button(onClick = { running = !running }) {
                                    Text(if (running) (if (isFa) "توقف" else "Pause") else (if (isFa) "شروع" else "Start"))
                                }
                                Button(onClick = { running = false; remaining = totalSeconds }) {
                                    Text(if (isFa) "بازنشانی" else "Reset")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                if (isFa) "جلسات تکمیل‌شده: ${state.focusSessions.size}" else "Completed sessions: ${state.focusSessions.size}",
                                color = palette.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            "JOURNAL" -> {
                item {
                    var title by remember { mutableStateOf("") }
                    var content by remember { mutableStateOf("") }
                    GlassCard {
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (isFa) "عنوان یادداشت" else "Entry title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text(if (isFa) "امروز چطور گذشت؟" else "Write your thoughts...") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = {
                            if (title.isNotBlank() || content.isNotBlank()) {
                                vm.saveJournal(JournalEntryEntity(dateIso = todayIso, title = title.ifBlank { todayIso }, content = content.trim()))
                                title = ""; content = ""
                            }
                        }) { Text(if (isFa) "ذخیره یادداشت" else "Save Entry") }
                    }
                }
                items(state.journalEntries, key = { it.id }) { entry ->
                    GlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(entry.title, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text(entry.dateIso, color = palette.accent, fontSize = 11.sp)
                                Text(entry.content, color = palette.textSecondary, fontSize = 13.sp)
                            }
                            IconButton(onClick = { vm.deleteJournal(entry) }) {
                                Icon(Icons.Default.Delete, null, tint = palette.danger)
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    var title by remember { mutableStateOf("") }
                    var dateIso by remember { mutableStateOf(todayIso) }
                    var type by remember { mutableStateOf(EventType.EXAM) }
                    GlassCard {
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (isFa) "عنوان رویداد" else "Event title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = dateIso, onValueChange = { dateIso = it }, label = { Text("YYYY-MM-DD") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                        Spacer(Modifier.height(6.dp))
                        Button(onClick = {
                            if (title.isNotBlank()) {
                                vm.saveEvent(ImportantEventEntity(title = title.trim(), dateIso = dateIso.trim(), type = type))
                                title = ""
                            }
                        }) { Text(if (isFa) "ثبت رویداد" else "Save Event") }
                    }
                }
                items(state.events, key = { it.id }) { event ->
                    GlassCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(event.title, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                Text("${if (isFa) event.type.labelFa else event.type.labelEn} • ${event.dateIso}", color = palette.secondary, fontSize = 12.sp)
                            }
                            IconButton(onClick = { vm.deleteEvent(event) }) {
                                Icon(Icons.Default.Delete, null, tint = palette.danger)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
