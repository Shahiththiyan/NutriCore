package com.nutricore.app.ui.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nutricore.app.notifications.HealthyMotivationScheduler
import com.nutricore.app.ui.MainViewModel
import com.nutricore.app.ui.gapfinder.GapFinderScreen
import com.nutricore.app.ui.home.HomeScreen
import com.nutricore.app.ui.learn.LearnScreen
import com.nutricore.app.ui.onboarding.OnboardingScreen
import com.nutricore.app.ui.profile.ProfileScreen
import com.nutricore.app.ui.superfoods.SuperfoodsScreen
import kotlinx.coroutines.flow.collectLatest
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private enum class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Rounded.Home),
    GAP_FINDER("gap_finder", "Gap Finder", Icons.Rounded.AutoAwesome),
    LEARN("learn", "Learn", Icons.Rounded.School),
    SUPERFOODS("superfoods", "Superfoods", Icons.Rounded.Spa)
}

@Composable
fun NutriCoreRoot(viewModel: MainViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.toastMessages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    if (!state.isReady) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    if (!state.profile.onboardingCompleted) {
        OnboardingScreen(
            initialProfile = state.profile,
            onComplete = { viewModel.completeOnboarding(it) }
        )
        return
    }

    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            HealthyMotivationScheduler.setEnabled(context, true)
            HealthyMotivationScheduler.showWelcomeMotivation(context)
            viewModel.emitToast("Daily healthy eating motivation enabled!")
        } else {
            viewModel.emitToast("You can enable motivation reminders anytime in Profile.")
        }
    }

    LaunchedEffect(Unit) {
        HealthyMotivationScheduler.createChannel(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (HealthyMotivationScheduler.hasNotificationPermission(context)) {
                if (!HealthyMotivationScheduler.wasPermissionAskedOnce(context)) {
                    HealthyMotivationScheduler.markPermissionAskedOnce(context)
                    HealthyMotivationScheduler.setEnabled(context, true)
                }
            } else if (!HealthyMotivationScheduler.wasPermissionAskedOnce(context)) {
                HealthyMotivationScheduler.markPermissionAskedOnce(context)
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            if (!HealthyMotivationScheduler.wasPermissionAskedOnce(context)) {
                HealthyMotivationScheduler.markPermissionAskedOnce(context)
                HealthyMotivationScheduler.setEnabled(context, true)
                HealthyMotivationScheduler.showWelcomeMotivation(context)
            }
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = BottomTab.entries.any { it.route == currentRoute }

    val selectedDateLabel = remember(state.selectedDateIso) {
        val parsed = runCatching { LocalDate.parse(state.selectedDateIso) }.getOrNull()
        val today = LocalDate.now()
        when (parsed) {
            null -> state.selectedDateIso
            today -> "today"
            today.minusDays(1) -> "yesterday"
            else -> parsed.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 4.dp
                ) {
                    BottomTab.entries.forEach { tab ->
                        val selected = navBackStackEntry?.destination?.hierarchy?.any { it.route == tab.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomTab.HOME.route,
            enterTransition = { fadeIn(animationSpec = tween(100)) },
            exitTransition = { fadeOut(animationSpec = tween(75)) },
            popEnterTransition = { fadeIn(animationSpec = tween(100)) },
            popExitTransition = { fadeOut(animationSpec = tween(75)) },
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomTab.HOME.route) {
                HomeScreen(
                    profile = state.profile,
                    targets = state.targets,
                    selectedDateIso = state.selectedDateIso,
                    isToday = state.isToday,
                    todayLogs = state.todayLogs,
                    weeklySummary = state.weeklySummary,
                    allowedFoods = state.allowedFoods,
                    onPreviousDay = { viewModel.previousDay() },
                    onNextDay = { viewModel.nextDay() },
                    onJumpToToday = { viewModel.jumpToToday() },
                    onSelectDate = { viewModel.selectDate(it) },
                    onLogFood = { food, slot, mult, label -> viewModel.logFood(food, slot, mult, label) },
                    onDeleteLog = { viewModel.deleteMealLog(it) },
                    onCreateCustomFood = { name, cat, label, grams, kcal, prot, carbs, fiber, fat, satFat, iron, calc, mag, zinc, pot, vitC, logNow, slot ->
                        viewModel.createCustomFood(
                            name, cat, label, grams, kcal, prot, carbs, fiber, fat, satFat,
                            iron, calc, mag, zinc, pot, vitC, logNow, slot
                        )
                    },
                    onDeleteCustomFood = { viewModel.deleteCustomFood(it) },
                    onOpenGapFinder = {
                        navController.navigate(BottomTab.GAP_FINDER.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onOpenProfile = { navController.navigate("profile") }
                )
            }

            composable(BottomTab.GAP_FINDER.route) {
                GapFinderScreen(
                    loggedMealCount = state.todayLogs.size,
                    selectedDateLabel = selectedDateLabel,
                    gaps = state.nutrientGaps,
                    onOpenHome = {
                        navController.navigate(BottomTab.HOME.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onLogRecommendation = { viewModel.logGapRecommendation(it) }
                )
            }

            composable(BottomTab.LEARN.route) {
                LearnScreen(
                    profile = state.profile,
                    targets = state.targets,
                    todayLogs = state.todayLogs,
                    allowedFoods = state.allowedFoods,
                    onQuickLogFood = { food, slot -> viewModel.logFood(food, slot, 1.0, food.servingLabel) }
                )
            }

            composable(BottomTab.SUPERFOODS.route) {
                SuperfoodsScreen(
                    targets = state.targets,
                    allowedSuperfoods = state.allowedSuperfoods,
                    onLogSuperfood = { viewModel.logSuperfood(it) },
                    onOpenProfile = { navController.navigate("profile") }
                )
            }

            composable("profile") {
                ProfileScreen(
                    profile = state.profile,
                    onSave = { updated ->
                        viewModel.updateProfile(updated)
                        navController.popBackStack()
                    },
                    onThemeModeChange = { mode -> viewModel.setThemeMode(mode) },
                    onExportBackupJson = { viewModel.exportBackupJson() },
                    onImportBackupJson = { raw -> viewModel.importBackupJson(raw) },
                    onNotify = { msg -> viewModel.emitToast(msg) },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
