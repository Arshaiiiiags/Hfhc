package com.dayora.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayora.app.ui.theme.DayoraThemes
import com.dayora.app.ui.theme.LocalDayoraPalette
import com.dayora.app.ui.viewmodel.MainViewModel

@Composable
fun OnboardingScreen(vm: MainViewModel) {
    val palette = LocalDayoraPalette.current
    var name by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf("minimal") }
    var language by remember { mutableStateOf("en") }
    var usePersianCal by remember { mutableStateOf(true) }
    val isFa = language == "fa"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        Text("DAYORA", color = palette.primary, fontSize = 36.sp, fontWeight = FontWeight.Black)
        Text(
            text = if (isFa) "بهتر برنامه‌ریزی کن. بهتر زندگی کن." else "Plan Better. Live Better.",
            color = palette.textSecondary,
            fontSize = 15.sp
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text(if (isFa) "نام شما" else "Your name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = language == "en",
                onClick = { language = "en" },
                label = { Text("English (LTR)") }
            )
            FilterChip(
                selected = language == "fa",
                onClick = { language = "fa" },
                label = { Text("فارسی (RTL)") }
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChip(
                selected = usePersianCal,
                onClick = { usePersianCal = true },
                label = { Text(if (isFa) "تقویم شمسی" else "Persian Calendar") }
            )
            FilterChip(
                selected = !usePersianCal,
                onClick = { usePersianCal = false },
                label = { Text(if (isFa) "تقویم میلادی" else "Gregorian Calendar") }
            )
        }

        Text(
            text = if (isFa) "سبک ظاهری دلخواه" else "Choose your visual style",
            color = palette.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(DayoraThemes.styles) { style ->
                val active = style.id == selectedStyle
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (active) palette.primary.copy(alpha = 0.22f) else palette.surface,
                    border = BorderStroke(
                        if (active) 2.dp else 1.dp,
                        if (active) palette.primary else palette.border
                    ),
                    modifier = Modifier.clickable {
                        selectedStyle = style.id
                        vm.selectTheme(style.defaultThemeId)
                    }
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text(
                            if (isFa) style.nameFa else style.nameEn,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (isFa) style.descFa else style.descEn,
                            color = palette.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Button(
            onClick = { vm.completeOnboarding(name, selectedStyle, language, usePersianCal) },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = palette.primary)
        ) {
            Text(
                if (isFa) "شروع با دایورا" else "Start Using DAYORA",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}
