package com.dayora.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayora.app.core.calendar.IranianHolidays
import com.dayora.app.core.calendar.JalaliDate
import com.dayora.app.ui.components.GlassCard
import com.dayora.app.ui.theme.LocalDayoraPalette
import com.dayora.app.ui.theme.LocalIsPersian
import com.dayora.app.ui.viewmodel.DayoraUiState
import com.dayora.app.ui.viewmodel.MainViewModel
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun CalendarScreen(
    state: DayoraUiState,
    vm: MainViewModel,
    onOpenDay: (String) -> Unit
) {
    val palette = LocalDayoraPalette.current
    val isFa = LocalIsPersian.current
    val usePersian = state.prefs.usePersianCalendar
    val today = LocalDate.now()
    val jalaliToday = JalaliDate.today()

    var viewMode by remember { mutableStateOf("MONTH") } // MONTH, WEEK, DAY
    var jYear by remember { mutableIntStateOf(jalaliToday.year) }
    var jMonth by remember { mutableIntStateOf(jalaliToday.month) }
    var gYear by remember { mutableIntStateOf(today.year) }
    var gMonth by remember { mutableIntStateOf(today.monthValue) }

    val selectedLocalDate = runCatching { LocalDate.parse(state.selectedDateIso) }.getOrDefault(today)
    val selectedJalali = JalaliDate.fromGregorian(selectedLocalDate)
    val dayTasks = state.tasks.filter { it.dateIso == state.selectedDateIso }
    val holiday = IranianHolidays.getHoliday(selectedJalali)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (isFa) "تقویم دایورا" else "Calendar", color = palette.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black)
                FilterChip(
                    selected = usePersian,
                    onClick = { vm.setPersianCalendar(!usePersian) },
                    label = { Text(if (usePersian) (if (isFa) "شمسی" else "Persian") else (if (isFa) "میلادی" else "Gregorian")) }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("MONTH" to (if (isFa) "ماهانه" else "Month"), "WEEK" to (if (isFa) "هفتگی" else "Week"), "DAY" to (if (isFa) "روزانه" else "Day")).forEach { (id, lbl) ->
                    FilterChip(selected = viewMode == id, onClick = { viewMode = id }, label = { Text(lbl) })
                }
            }
        }

        // Month Header
        item {
            GlassCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        if (usePersian) {
                            if (jMonth == 1) { jMonth = 12; jYear-- } else jMonth--
                        } else {
                            if (gMonth == 1) { gMonth = 12; gYear-- } else gMonth--
                        }
                    }) { Icon(Icons.Default.ChevronLeft, null, tint = palette.textPrimary) }

                    Text(
                        text = if (usePersian) {
                            "${JalaliDate(jYear, jMonth, 1).monthName(isFa)} $jYear"
                        } else {
                            "${YearMonth.of(gYear, gMonth).month.name.lowercase().replaceFirstChar { it.uppercase() }} $gYear"
                        },
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )

                    IconButton(onClick = {
                        if (usePersian) {
                            if (jMonth == 12) { jMonth = 1; jYear++ } else jMonth++
                        } else {
                            if (gMonth == 12) { gMonth = 1; gYear++ } else gMonth++
                        }
                    }) { Icon(Icons.Default.ChevronRight, null, tint = palette.textPrimary) }
                }

                Spacer(Modifier.height(8.dp))
                val weekdays = if (usePersian || isFa) JalaliDate.PERSIAN_WEEKDAYS_SHORT else listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    weekdays.forEach { d ->
                        Text(d, color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(6.dp))

                when (viewMode) {
                    "MONTH" -> {
                        val cells: List<Pair<String, LocalDate>?> = if (usePersian) {
                            val firstDay = JalaliDate(jYear, jMonth, 1)
                            val offset = JalaliDate.dayOfWeekIndex(firstDay.toGregorian().dayOfWeek, startOnSaturday = true)
                            val len = firstDay.lengthOfMonth()
                            buildList {
                                repeat(offset) { add(null) }
                                for (d in 1..len) {
                                    val jd = JalaliDate(jYear, jMonth, d)
                                    add((if (isFa) JalaliDate.toPersianDigits(d) else d.toString()) to jd.toGregorian())
                                }
                            }
                        } else {
                            val ym = YearMonth.of(gYear, gMonth)
                            val offset = JalaliDate.dayOfWeekIndex(ym.atDay(1).dayOfWeek, startOnSaturday = false)
                            buildList {
                                repeat(offset) { add(null) }
                                for (d in 1..ym.lengthOfMonth()) {
                                    add(d.toString() to ym.atDay(d))
                                }
                            }
                        }

                        LazyVerticalGrid(
                            columns = GridCells.Fixed(7),
                            modifier = Modifier.height(270.dp),
                            userScrollEnabled = false
                        ) {
                            items(cells) { cell ->
                                if (cell == null) {
                                    Box(Modifier.aspectRatio(1f))
                                } else {
                                    val (label, gDate) = cell
                                    val iso = gDate.toString()
                                    val hasTasks = state.tasks.any { it.dateIso == iso }
                                    val isToday = gDate == today
                                    val isSelected = iso == state.selectedDateIso
                                    val isHol = IranianHolidays.getHoliday(JalaliDate.fromGregorian(gDate)) != null
                                    Box(
                                        modifier = Modifier
                                            .aspectRatio(1f)
                                            .padding(2.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    isSelected -> palette.primary
                                                    isToday -> palette.primary.copy(alpha = 0.22f)
                                                    else -> palette.surfaceVariant.copy(alpha = 0.35f)
                                                }
                                            )
                                            .clickable { vm.selectDate(iso) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = label,
                                                color = when {
                                                    isSelected -> palette.background
                                                    isHol -> palette.danger
                                                    else -> palette.textPrimary
                                                },
                                                fontSize = 12.sp,
                                                fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal
                                            )
                                            if (hasTasks) {
                                                Box(
                                                    Modifier
                                                        .size(5.dp)
                                                        .clip(CircleShape)
                                                        .background(if (isSelected) palette.background else palette.accent)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "WEEK" -> {
                        val startOfWeek = selectedLocalDate.minusDays(3)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            for (i in 0..6) {
                                val d = startOfWeek.plusDays(i.toLong())
                                val jd = JalaliDate.fromGregorian(d)
                                val iso = d.toString()
                                val selected = iso == state.selectedDateIso
                                val count = state.tasks.count { it.dateIso == iso }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (selected) palette.primary else palette.surfaceVariant)
                                        .clickable { vm.selectDate(iso) }
                                        .padding(vertical = 10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(if (usePersian) "${jd.day}" else "${d.dayOfMonth}", color = if (selected) palette.background else palette.textPrimary, fontWeight = FontWeight.Bold)
                                    Text("$count", color = if (selected) palette.background else palette.accent, fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    else -> {
                        Text(
                            "${selectedJalali.format(isFa)}  •  $selectedLocalDate",
                            color = palette.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Selected Day Summary Card
        item {
            val done = dayTasks.count { it.isCompleted }
            val pct = if (dayTasks.isEmpty()) 0 else (done * 100) / dayTasks.size
            GlassCard(
                accentBorder = true,
                modifier = Modifier.clickable { onOpenDay(state.selectedDateIso) }
            ) {
                Text(selectedJalali.format(isFa), color = palette.primary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Gregorian: $selectedLocalDate", color = palette.textSecondary, fontSize = 12.sp)
                if (holiday != null) {
                    Text(
                        "★ ${if (isFa) holiday.titleFa else holiday.titleEn}",
                        color = palette.danger,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (isFa) "$done انجام‌شده از ${dayTasks.size} کار ($pct%)"
                    else "$done completed of ${dayTasks.size} tasks ($pct%) — Tap to open planner",
                    color = palette.textPrimary,
                    fontSize = 13.sp
                )
            }
        }
    }
}
