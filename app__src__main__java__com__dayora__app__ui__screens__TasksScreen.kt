package com.dayora.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayora.app.data.local.RecurrenceType
import com.dayora.app.data.local.TaskCategory
import com.dayora.app.data.local.TaskEntity
import com.dayora.app.data.local.TaskPriority
import com.dayora.app.ui.components.GlassCard
import com.dayora.app.ui.theme.LocalDayoraPalette
import com.dayora.app.ui.theme.LocalIsPersian
import com.dayora.app.ui.viewmodel.DayoraUiState
import com.dayora.app.ui.viewmodel.MainViewModel
import java.time.LocalDate

@Composable
fun TasksScreen(state: DayoraUiState, vm: MainViewModel) {
    val palette = LocalDayoraPalette.current
    val isFa = LocalIsPersian.current
    var search by remember { mutableStateOf("") }
    var filterCategory by remember { mutableStateOf<TaskCategory?>(null) }
    var sortByPriority by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filtered = state.tasks
        .filter { search.isBlank() || it.title.contains(search, true) || it.description.contains(search, true) }
        .filter { filterCategory == null || it.category == filterCategory }
        .let { list ->
            if (sortByPriority) list.sortedByDescending { it.priority.sortWeight }
            else list.sortedWith(compareBy<TaskEntity> { it.isCompleted }.thenBy { it.dateIso })
        }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = palette.primary
            ) { Icon(Icons.Default.Add, contentDescription = "Add task", tint = palette.background) }
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Spacer(Modifier.height(12.dp))
                Text(if (isFa) "مدیریت کارها" else "Tasks", color = palette.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black)
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(if (isFa) "جستجوی کار..." else "Search tasks...") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = sortByPriority,
                            onClick = { sortByPriority = !sortByPriority },
                            label = { Text(if (isFa) "مرتب‌سازی اولویت" else "Sort: Priority") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = filterCategory == null,
                            onClick = { filterCategory = null },
                            label = { Text(if (isFa) "همه" else "All") }
                        )
                    }
                    items(TaskCategory.entries) { cat ->
                        FilterChip(
                            selected = filterCategory == cat,
                            onClick = { filterCategory = cat },
                            label = { Text(if (isFa) cat.labelFa else cat.labelEn) }
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { task ->
                val checkTint by animateColorAsState(
                    targetValue = if (task.isCompleted) palette.success else palette.primary,
                    label = "task_check"
                )
                GlassCard(accentBorder = task.priority == TaskPriority.URGENT && !task.isCompleted) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { vm.toggleTaskCompletion(task) }) {
                            Icon(
                                if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = checkTint
                            )
                        }
                        Column(Modifier.weight(1f)) {
                            Text(
                                task.title,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            )
                            Text(
                                "${if (isFa) task.category.labelFa else task.category.labelEn} • ${if (isFa) task.priority.labelFa else task.priority.labelEn} • ${task.dateIso}",
                                color = palette.textSecondary,
                                fontSize = 11.sp
                            )
                            if (task.description.isNotBlank()) {
                                Text(task.description, color = palette.textSecondary, fontSize = 12.sp)
                            }
                        }
                        IconButton(onClick = {
                            val next = runCatching { LocalDate.parse(task.dateIso).plusDays(1).toString() }.getOrDefault(LocalDate.now().plusDays(1).toString())
                            vm.rescheduleTask(task, next)
                        }) {
                            Icon(Icons.Default.Schedule, contentDescription = "Reschedule +1d", tint = palette.accent)
                        }
                        IconButton(onClick = { vm.duplicateTask(task) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Duplicate", tint = palette.secondary)
                        }
                        IconButton(onClick = { vm.deleteTask(task) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = palette.danger)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var startTime by remember { mutableStateOf("09:00") }
        var priority by remember { mutableStateOf(TaskPriority.NORMAL) }
        var category by remember { mutableStateOf(TaskCategory.PERSONAL) }
        var recurrence by remember { mutableStateOf(RecurrenceType.NONE) }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text(if (isFa) "کار جدید" else "New Task") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (isFa) "عنوان" else "Title") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(if (isFa) "توضیحات" else "Description") })
                    OutlinedTextField(value = startTime, onValueChange = { startTime = it }, label = { Text(if (isFa) "ساعت شروع" else "Start Time (HH:mm)") }, singleLine = true)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TaskPriority.entries) { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(if (isFa) p.labelFa else p.labelEn) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TaskCategory.entries) { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(if (isFa) c.labelFa else c.labelEn) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(RecurrenceType.entries) { r ->
                            FilterChip(selected = recurrence == r, onClick = { recurrence = r }, label = { Text(if (isFa) r.labelFa else r.labelEn) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        vm.saveTask(
                            TaskEntity(
                                title = title.trim(),
                                description = desc.trim(),
                                dateIso = state.selectedDateIso,
                                startTime = startTime.trim(),
                                priority = priority,
                                category = category,
                                recurrence = recurrence,
                                reminderMinutesBefore = 15
                            )
                        )
                        showAddDialog = false
                    }
                }) { Text(if (isFa) "ذخیره" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text(if (isFa) "لغو" else "Cancel") }
            }
        )
    }
}
