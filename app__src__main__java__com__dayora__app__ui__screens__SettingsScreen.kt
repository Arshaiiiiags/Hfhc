package com.dayora.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayora.app.ui.components.GlassCard
import com.dayora.app.ui.theme.DayoraThemes
import com.dayora.app.ui.theme.LocalDayoraPalette
import com.dayora.app.ui.theme.LocalIsPersian
import com.dayora.app.ui.viewmodel.DayoraUiState
import com.dayora.app.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(state: DayoraUiState, vm: MainViewModel) {
    val palette = LocalDayoraPalette.current
    val isFa = LocalIsPersian.current
    val scope = rememberCoroutineScope()
    val clipboard = LocalClipboardManager.current
    var backupText by remember { mutableStateOf("") }
    var nameInput by remember(state.prefs.userName) { mutableStateOf(state.prefs.userName) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(Modifier.height(12.dp))
            Text(if (isFa) "تنظیمات" else "Settings", color = palette.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black)
        }

        // Profile
        item {
            GlassCard {
                Text(if (isFa) "نام کاربری" else "Profile Name", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(value = nameInput, onValueChange = { nameInput = it }, modifier = Modifier.weight(1f), singleLine = true)
                    Button(onClick = { vm.updateUserName(nameInput.trim()) }) { Text(if (isFa) "ثبت" else "Save") }
                }
            }
        }

        // 10 Built-in Themes
        item {
            GlassCard {
                Text(if (isFa) "تم‌های آماده (۱۰ تم)" else "Built-in Themes (10)", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(DayoraThemes.all) { t ->
                        val active = !state.prefs.useCustomTheme && state.prefs.selectedThemeId == t.id
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .border(if (active) 2.dp else 1.dp, if (active) palette.primary else palette.border, RoundedCornerShape(14.dp))
                                .background(t.surface)
                                .clickable { vm.selectTheme(t.id) }
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Box(Modifier.size(16.dp).clip(CircleShape).background(t.primary))
                                Box(Modifier.size(16.dp).clip(CircleShape).background(t.secondary))
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(if (isFa) t.nameFa else t.nameEn, color = t.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Custom Theme Editor
        item {
            var primaryHex by remember { mutableStateOf("A855F7") }
            var secondaryHex by remember { mutableStateOf("38BDF8") }
            GlassCard {
                Text(if (isFa) "ویرایشگر تم سفارشی" else "Custom Theme Editor", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = primaryHex, onValueChange = { primaryHex = it.take(6) }, label = { Text("Primary #") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = secondaryHex, onValueChange = { secondaryHex = it.take(6) }, label = { Text("Accent #") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    val p = ("FF$primaryHex").toLongOrNull(16) ?: 0xFFA855F7
                    val s = ("FF$secondaryHex").toLongOrNull(16) ?: 0xFF38BDF8
                    vm.saveCustomTheme(p, s, 0xFF0A0A14, 0xFF16162A)
                }) { Text(if (isFa) "اعمال تم سفارشی" else "Apply Custom Colors") }
            }
        }

        // Language & Calendar Preferences
        item {
            GlassCard {
                Text(if (isFa) "زبان و تقویم" else "Language & Calendar", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !isFa, onClick = { vm.setLanguage("en") }, label = { Text("English (LTR)") })
                    FilterChip(selected = isFa, onClick = { vm.setLanguage("fa") }, label = { Text("فارسی (RTL)") })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isFa) "تقویم پیش‌فرض شمسی" else "Default Persian Calendar", color = palette.textPrimary)
                    Switch(checked = state.prefs.usePersianCalendar, onCheckedChange = { vm.setPersianCalendar(it) })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isFa) "قالب ۲۴ ساعته" else "24-Hour Time Format", color = palette.textPrimary)
                    Switch(checked = state.prefs.use24HourFormat, onCheckedChange = { vm.setUse24Hour(it) })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isFa) "انیمیشن‌ها" else "Animations Enabled", color = palette.textPrimary)
                    Switch(checked = state.prefs.animationsEnabled, onCheckedChange = { vm.setAnimationsEnabled(it) })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isFa) "یادآورها و اعلان‌ها" else "Notifications", color = palette.textPrimary)
                    Switch(checked = state.prefs.notificationsEnabled, onCheckedChange = { vm.setNotificationsEnabled(it) })
                }
            }
        }

        // JSON Backup & Restore
        item {
            GlassCard {
                Text(if (isFa) "پشتیبان‌گیری و بازیابی (JSON)" else "Backup & Restore (JSON)", color = palette.textPrimary, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        scope.launch {
                            val json = vm.exportBackupJson()
                            backupText = json
                            clipboard.setText(AnnotatedString(json))
                        }
                    }) { Text(if (isFa) "خروجی JSON" else "Export & Copy") }
                    Button(onClick = {
                        if (backupText.isNotBlank()) vm.importBackupJson(backupText)
                    }) { Text(if (isFa) "بازیابی" else "Restore") }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = backupText,
                    onValueChange = { backupText = it },
                    placeholder = { Text(if (isFa) "متن JSON پشتیبان را اینجا قرار دهید" else "Paste backup JSON here") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4
                )
                state.statusMessage?.let {
                    Spacer(Modifier.height(6.dp))
                    Text(it, color = palette.accent, fontSize = 12.sp)
                }
            }
        }

        // About
        item {
            GlassCard {
                Text("DAYORA v1.0.0", color = palette.primary, fontWeight = FontWeight.Black, fontSize = 16.sp)
                Text(if (isFa) "بهتر برنامه‌ریزی کن. بهتر زندگی کن." else "Plan Better. Live Better.", color = palette.textSecondary, fontSize = 12.sp)
                Text("100% Offline • Local Room Database • API 26+", color = palette.textSecondary, fontSize = 11.sp)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
