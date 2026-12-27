package com.dayora.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dayora.app.ui.components.DayoraGradientBackground
import com.dayora.app.ui.screens.AnalyticsScreen
import com.dayora.app.ui.screens.CalendarScreen
import com.dayora.app.ui.screens.GoalsScreen
import com.dayora.app.ui.screens.HabitsFocusJournalScreen
import com.dayora.app.ui.screens.HomeScreen
import com.dayora.app.ui.screens.OnboardingScreen
import com.dayora.app.ui.screens.SettingsScreen
import com.dayora.app.ui.screens.TasksScreen
import com.dayora.app.ui.theme.LocalAnimationsEnabled
import com.dayora.app.ui.theme.LocalDayoraPalette
import com.dayora.app.ui.theme.LocalIsPersian
import com.dayora.app.ui.viewmodel.DayoraUiState
import com.dayora.app.ui.viewmodel.MainViewModel

sealed class DayoraRoute(
    val route: String,
    val labelEn: String,
    val labelFa: String,
    val icon: ImageVector
) {
    data object Home : DayoraRoute("home", "Home", "خانه", Icons.Default.Home)
    data object Calendar : DayoraRoute("calendar", "Calendar", "تقویم", Icons.Default.CalendarMonth)
    data object Tasks : DayoraRoute("tasks", "Tasks", "کارها", Icons.Default.CheckCircle)
    data object Goals : DayoraRoute("goals", "Goals", "اهداف", Icons.Default.Flag)
    data object Life : DayoraRoute("life", "Life", "عادت‌ها", Icons.Default.SelfImprovement)
    data object Analytics : DayoraRoute("analytics", "Stats", "آمار", Icons.Default.Analytics)
    data object Settings : DayoraRoute("settings", "Settings", "تنظیمات", Icons.Default.Settings)
}

@Composable
fun DayoraRoot(vm: MainViewModel, state: DayoraUiState) {
    if (!state.prefs.onboardingCompleted) {
        DayoraGradientBackground {
            OnboardingScreen(vm = vm)
        }
        return
    }

    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val palette = LocalDayoraPalette.current
    val isFa = LocalIsPersian.current
    val animEnabled = LocalAnimationsEnabled.current

    val navItems = listOf(
        DayoraRoute.Home,
        DayoraRoute.Calendar,
        DayoraRoute.Tasks,
        DayoraRoute.Goals,
        DayoraRoute.Life,
        DayoraRoute.Analytics,
        DayoraRoute.Settings
    )

    DayoraGradientBackground {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                NavigationBar(containerColor = palette.surface.copy(alpha = 0.94f)) {
                    navItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(DayoraRoute.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.labelEn) },
                            label = {
                                Text(
                                    text = if (isFa) item.labelFa else item.labelEn,
                                    fontSize = 10.sp,
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = palette.primary,
                                selectedTextColor = palette.primary,
                                unselectedIconColor = palette.textSecondary,
                                unselectedTextColor = palette.textSecondary,
                                indicatorColor = palette.primary.copy(alpha = 0.16f)
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                NavHost(
                    navController = navController,
                    startDestination = DayoraRoute.Home.route,
                    enterTransition = {
                        slideIntoContainer(
                            AnimatedContentTransitionScope.SlideDirection.Start,
                            tween(if (animEnabled) 280 else 0)
                        )
                    },
                    exitTransition = {
                        slideOutOfContainer(
                            AnimatedContentTransitionScope.SlideDirection.Start,
                            tween(if (animEnabled) 280 else 0)
                        )
                    }
                ) {
                    composable(DayoraRoute.Home.route) {
                        HomeScreen(
                            state = state,
                            vm = vm,
                            onNavigate = { route -> navController.navigate(route) }
                        )
                    }
                    composable(DayoraRoute.Calendar.route) {
                        CalendarScreen(
                            state = state,
                            vm = vm,
                            onOpenDay = { dateIso ->
                                vm.selectDate(dateIso)
                                navController.navigate(DayoraRoute.Tasks.route)
                            }
                        )
                    }
                    composable(DayoraRoute.Tasks.route) {
                        TasksScreen(state = state, vm = vm)
                    }
                    composable(DayoraRoute.Goals.route) {
                        GoalsScreen(state = state, vm = vm)
                    }
                    composable(DayoraRoute.Life.route) {
                        HabitsFocusJournalScreen(state = state, vm = vm)
                    }
                    composable(DayoraRoute.Analytics.route) {
                        AnalyticsScreen(state = state)
                    }
                    composable(DayoraRoute.Settings.route) {
                        SettingsScreen(state = state, vm = vm)
                    }
                }
            }
        }
    }
}
