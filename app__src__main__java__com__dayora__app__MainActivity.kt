package com.dayora.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dayora.app.ui.navigation.DayoraRoot
import com.dayora.app.ui.theme.DayoraTheme
import com.dayora.app.ui.theme.DayoraThemes
import com.dayora.app.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val state by vm.uiState.collectAsState()

            val notifLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { }

            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            val palette = if (state.prefs.useCustomTheme) {
                DayoraThemes.custom(
                    primary = state.prefs.customPrimaryColor,
                    secondary = state.prefs.customSecondaryColor,
                    bg = state.prefs.customBackgroundColor,
                    surface = state.prefs.customSurfaceColor
                )
            } else {
                DayoraThemes.byId(state.prefs.selectedThemeId)
            }
            val stylePreset = DayoraThemes.styles.firstOrNull { it.id == state.prefs.visualStyleId }

            DayoraTheme(
                palette = palette,
                cornerRadius = (stylePreset?.cornerRadiusDp ?: 20).dp,
                isPersian = state.prefs.languageCode == "fa",
                animationsEnabled = state.prefs.animationsEnabled
            ) {
                DayoraRoot(vm = vm, state = state)
            }
        }
    }
}
