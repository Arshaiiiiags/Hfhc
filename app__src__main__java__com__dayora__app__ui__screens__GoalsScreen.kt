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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayora.app.data.local.GoalEntity
import com.dayora.app.data.local.GoalLevel
import com.dayora.app.data.local.MilestoneEntity
import com.dayora.app.ui.components.AnimatedProgressRing
import com.dayora.app.ui.components.GlassCard
import com.dayora.app.ui.theme.LocalDayoraPalette
import com.dayora.app.ui.theme.LocalIsPersian
import com.dayora.app.ui.viewmodel.DayoraUiState
import com.dayora.app.ui.viewmodel.MainViewModel
import java.time.LocalDate

@Composable
fun GoalsScreen(state: DayoraUiState, vm: MainViewModel) {
    val palette = LocalDayoraPalette.current
    val isFa = LocalIsPersian.current
    var selectedLevel by remember { mutableStateOf(GoalLevel.DAILY) }
    var showAddGoal by remember { mutableStateOf(false) }

    val goals = state.goals.filter { it.level == selectedLevel }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddGoal = true },
                containerColor = palette.primary
            ) { Icon(Icons.Default.Add, null, tint = palette.background) }
        }
    ) { pad ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(12.dp))
                Text(if (isFa) "اهداف من" else "Goals", color = palette.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GoalLevel.entries) { lvl ->
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = { selectedLevel = lvl },
                            label = { Text(if (isFa) lvl.labelFa else lvl.labelEn) }
                        )
                    }
                }
            }

            items(goals, key = { it.id }) { goal ->
                val ms = state.milestones.filter { it.goalId == goal.id }
                var newMilestone by remember(goal.id) { mutableStateOf("") }

                GlassCard(accentBorder = goal.isCompleted) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AnimatedProgressRing(progress = goal.progressPercent / 100f, size = 60.dp, strokeWidth = 6.dp)
                        Column(Modifier.weight(1f)) {
                            Text(goal.title, color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            if (goal.description.isNotBlank()) {
                                Text(goal.description, color = palette.textSecondary, fontSize = 12.sp)
                            }
                            Text("${goal.startDateIso} → ${goal.deadlineIso}", color = palette.accent, fontSize = 11.sp)
                        }
                        IconButton(onClick = { vm.deleteGoal(goal) }) {
                            Icon(Icons.Default.Delete, null, tint = palette.danger)
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { goal.progressPercent / 100f },
                        modifier = Modifier.fillMaxWidth().height(6.dp),
                        color = palette.primary,
                        trackColor = palette.surfaceVariant
                    )

                    ms.forEach { m ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { vm.toggleMilestone(m) }) {
                                Icon(
                                    if (m.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    null,
                                    tint = if (m.isCompleted) palette.success else palette.primary
                                )
                            }
                            Text(m.title, color = palette.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            IconButton(onClick = { vm.deleteMilestone(m) }) {
                                Icon(Icons.Default.Delete, null, tint = palette.textSecondary)
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = newMilestone,
                            onValueChange = { newMilestone = it },
                            placeholder = { Text(if (isFa) "افزودن مرحله..." else "Add milestone...") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        TextButton(onClick = {
                            if (newMilestone.isNotBlank()) {
                                vm.saveMilestone(MilestoneEntity(goalId = goal.id, title = newMilestone.trim()))
                                newMilestone = ""
                            }
                        }) { Text(if (isFa) "افزودن" else "Add") }
                    }
                }
            }
            item { Spacer(Modifier.height(72.dp)) }
        }
    }

    if (showAddGoal) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddGoal = false },
            title = { Text(if (isFa) "هدف جدید (${selectedLevel.labelFa})" else "New ${selectedLevel.labelEn} Goal") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(if (isFa) "عنوان" else "Title") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(if (isFa) "توضیحات" else "Description") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        val today = LocalDate.now()
                        val deadline = when (selectedLevel) {
                            GoalLevel.DAILY -> today
                            GoalLevel.WEEKLY -> today.plusDays(7)
                            GoalLevel.MONTHLY -> today.plusMonths(1)
                            GoalLevel.YEARLY -> today.plusYears(1)
                        }
                        vm.saveGoal(
                            GoalEntity(
                                title = title.trim(),
                                description = desc.trim(),
                                level = selectedLevel,
                                startDateIso = today.toString(),
                                deadlineIso = deadline.toString()
                            )
                        )
                        showAddGoal = false
                    }
                }) { Text(if (isFa) "ذخیره" else "Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddGoal = false }) { Text(if (isFa) "لغو" else "Cancel") }
            }
        )
    }
}
