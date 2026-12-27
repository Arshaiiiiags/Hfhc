package com.dayora.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayora.app.data.local.TaskCategory
import com.dayora.app.ui.components.AnimatedProgressRing
import com.dayora.app.ui.components.GlassCard
import com.dayora.app.ui.theme.LocalDayoraPalette
import com.dayora.app.ui.theme.LocalIsPersian
import com.dayora.app.ui.viewmodel.DayoraUiState
import java.time.LocalDate

@Composable
fun AnalyticsScreen(state: DayoraUiState) {
    val palette = LocalDayoraPalette.current
    val isFa = LocalIsPersian.current
    var period by remember { mutableStateOf("WEEK") } // DAY, WEEK, MONTH, YEAR
    val today = LocalDate.now()

    val periodTasks = state.tasks.filter {
        val d = runCatching { LocalDate.parse(it.dateIso) }.getOrNull() ?: return@filter false
        when (period) {
            "DAY" -> d == today
            "WEEK" -> !d.isBefore(today.minusDays(6)) && !d.isAfter(today)
            "MONTH" -> !d.isBefore(today.minusDays(29)) && !d.isAfter(today)
            else -> d.year == today.year
        }
    }

    val completed = periodTasks.count { it.isCompleted }
    val incomplete = periodTasks.size - completed
    val taskRate = if (periodTasks.isEmpty()) 0f else completed.toFloat() / periodTasks.size
    val goalRate = if (state.goals.isEmpty()) 0f else state.goals.count { it.isCompleted }.toFloat() / state.goals.size
    val habitConsistency = if (state.habits.isEmpty()) 0f else {
        val recentLogs = state.habitLogs.count {
            val d = runCatching { LocalDate.parse(it.dateIso) }.getOrNull()
            d != null && !d.isBefore(today.minusDays(6))
        }
        (recentLogs.toFloat() / (state.habits.size * 7f)).coerceIn(0f, 1f)
    }

    val weeklyBars = (6 downTo 0).map { offset ->
        val day = today.minusDays(offset.toLong()).toString()
        val dayList = state.tasks.filter { it.dateIso == day }
        if (dayList.isEmpty()) 0f else dayList.count { it.isCompleted }.toFloat() / dayList.size
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Text(if (isFa) "تحلیل و گزارش‌ها" else "Analytics & Reports", color = palette.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("DAY" to (if (isFa) "روز" else "Day"), "WEEK" to (if (isFa) "هفته" else "Week"), "MONTH" to (if (isFa) "ماه" else "Month"), "YEAR" to (if (isFa) "سال" else "Year")).forEach { (id, lbl) ->
                    FilterChip(selected = period == id, onClick = { period = id }, label = { Text(lbl) })
                }
            }
        }

        item {
            GlassCard(accentBorder = true) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                        AnimatedProgressRing(progress = taskRate, size = 76.dp, strokeWidth = 8.dp)
                        Text(if (isFa) "نرخ انجام کار" else "Task Rate", color = palette.textSecondary, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                        AnimatedProgressRing(progress = goalRate, size = 76.dp, strokeWidth = 8.dp)
                        Text(if (isFa) "اهداف تکمیل‌شده" else "Goals Done", color = palette.textSecondary, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                        AnimatedProgressRing(progress = habitConsistency, size = 76.dp, strokeWidth = 8.dp)
                        Text(if (isFa) "پایداری عادت" else "Habits", color = palette.textSecondary, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    if (isFa) "انجام‌شده: $completed  •  باقی‌مانده: $incomplete  •  تمرکز: ${state.focusSessions.sumOf { it.durationMinutes }} دقیقه"
                    else "Completed: $completed  •  Incomplete: $incomplete  •  Focus: ${state.focusSessions.sumOf { it.durationMinutes }} min",
                    color = palette.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        item {
            GlassCard {
                Text(if (isFa) "عملکرد ۷ روز گذشته" else "7-Day Completion Trend", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                    val barW = size.width / (weeklyBars.size * 1.8f)
                    val gap = (size.width - barW * weeklyBars.size) / (weeklyBars.size + 1)
                    weeklyBars.forEachIndexed { i, v ->
                        val h = (size.height - 12f) * v.coerceIn(0.05f, 1f)
                        drawRoundRect(
                            color = palette.surfaceVariant,
                            topLeft = Offset(gap + i * (barW + gap), 0f),
                            size = Size(barW, size.height),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                        drawRoundRect(
                            color = if (v > 0f) palette.primary else palette.surfaceVariant,
                            topLeft = Offset(gap + i * (barW + gap), size.height - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                }
            }
        }

        item {
            GlassCard {
                Text(if (isFa) "توزیع دسته‌بندی‌ها" else "Category Distribution", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                val total = periodTasks.size.coerceAtLeast(1)
                TaskCategory.entries.forEach { cat ->
                    val count = periodTasks.count { it.category == cat }
                    if (count > 0) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (isFa) cat.labelFa else cat.labelEn, color = palette.textPrimary, fontSize = 13.sp)
                            Text("$count", color = palette.accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { count.toFloat() / total },
                            modifier = Modifier.fillMaxWidth().height(6.dp),
                            color = palette.secondary,
                            trackColor = palette.surfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                    }
                }
                if (periodTasks.isEmpty()) {
                    Text(if (isFa) "داده‌ای برای این بازه ثبت نشده است." else "No stored tasks in this period yet.", color = palette.textSecondary, fontSize = 12.sp)
                }
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}
