package com.pixel.callreminderprototype.app.navigation

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pixel.callreminderprototype.core.designsystem.components.RemindoBottomNavBar
import com.pixel.callreminderprototype.core.designsystem.components.RemindoMainTab
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.feature.account.OnboardingAccountScreen
import com.pixel.callreminderprototype.feature.automation.AutomationEditorScreen
import com.pixel.callreminderprototype.feature.automation.AutomationItemEditorScreen
import com.pixel.callreminderprototype.feature.automation.AutomationScreen
import com.pixel.callreminderprototype.feature.calendar.RemindersCalendarScreen
import com.pixel.callreminderprototype.feature.calendar.TodoCalendarScreen
import com.pixel.callreminderprototype.feature.dropbuy.DropbuyAddProductScreen
import com.pixel.callreminderprototype.feature.dropbuy.DropbuyDetailScreen
import com.pixel.callreminderprototype.feature.dropbuy.DropbuyScreen
import com.pixel.callreminderprototype.feature.faq.FaqScreen
import com.pixel.callreminderprototype.feature.faq.FeedbackScreen
import com.pixel.callreminderprototype.feature.onboarding.PermissionsOnboardingScreen
import com.pixel.callreminderprototype.feature.privacy.PrivacyPolicyScreen
import com.pixel.callreminderprototype.feature.reminders.ReminderDetailScreen
import com.pixel.callreminderprototype.feature.reminders.ReminderEditorScreen
import com.pixel.callreminderprototype.feature.reminders.ReminderHomeScreen
import com.pixel.callreminderprototype.feature.reminders.RemindersListScreen
import com.pixel.callreminderprototype.feature.settings.SettingsPermissionsScreen
import com.pixel.callreminderprototype.feature.settings.SettingsScreen
import com.pixel.callreminderprototype.feature.settings.VoiceComingSoonScreen
import com.pixel.callreminderprototype.feature.todo.TodoEditorScreen
import com.pixel.callreminderprototype.feature.todo.TodoListScreen
import com.pixel.callreminderprototype.feature.todo.TodoProgressScreen
import com.pixel.callreminderprototype.feature.weather.AddWeatherScreen
import com.pixel.callreminderprototype.feature.weather.WeatherReportScreen

object RemindoRoutes {
    const val ACCOUNT_ONBOARDING = "account_onboarding"
    const val PERMISSIONS_ONBOARDING = "permissions_onboarding"

    // 4 primary tabs
    const val HOME = "home"
    const val TODO = "todo"
    const val AUTOMATION = "automation"
    const val SETTINGS = "settings"

    // Reminders sub-routes
    const val REMINDERS_LIST = "reminders_list"
    const val REMINDERS_CALENDAR = "reminders_calendar"
    const val REMINDER_DETAIL = "reminder_detail/{id}"
    const val REMINDER_EDITOR = "reminder_editor?id={id}"

    // To-Do sub-routes
    const val TODO_EDITOR = "todo_editor"
    const val TODO_CALENDAR = "todo_calendar"
    const val TODO_PROGRESS = "todo_progress"

    // Automation sub-routes
    const val AUTOMATION_CATEGORY = "automation_category/{category}"
    const val AUTOMATION_ITEM_EDITOR = "automation_item_editor/{category}?id={id}"

    // Weather sub-routes
    const val WEATHER_REPORT = "weather_report"
    const val WEATHER_ADD = "weather_add"

    // Dropbuy sub-routes
    const val DROPBUY = "dropbuy"
    const val DROPBUY_ADD = "dropbuy_add"
    const val DROPBUY_DETAIL = "dropbuy_detail/{id}"

    // Settings sub-routes
    const val SETTINGS_PERMISSIONS = "settings_permissions"
    const val SETTINGS_VOICE = "settings_voice"
    const val SETTINGS_FAQ = "settings_faq"
    const val SETTINGS_FEEDBACK = "settings_feedback"
    const val SETTINGS_PRIVACY = "settings_privacy"

    fun reminderDetail(id: String) = "reminder_detail/${Uri.encode(id)}"
    fun reminderEditor(id: String? = null) = if (id.isNullOrBlank()) "reminder_editor" else "reminder_editor?id=${Uri.encode(id)}"
    fun automationCategory(category: AutomationCategory) = "automation_category/${category.storageValue}"
    fun automationItemEditor(category: AutomationCategory, id: String? = null) =
        if (id.isNullOrBlank()) "automation_item_editor/${category.storageValue}"
        else "automation_item_editor/${category.storageValue}?id=${Uri.encode(id)}"
    fun dropbuyDetail(id: String) = "dropbuy_detail/${Uri.encode(id)}"
}

@Composable
fun RemindoAppHost(
    startDestination: String,
    allPermissionsGranted: Boolean,
    onPlayNavTone: () -> Unit,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val activeMainTab = when (currentRoute) {
        RemindoRoutes.HOME -> RemindoMainTab.REMINDO
        RemindoRoutes.TODO -> RemindoMainTab.TODO
        RemindoRoutes.AUTOMATION -> RemindoMainTab.AUTOMATION
        RemindoRoutes.SETTINGS -> RemindoMainTab.SETTINGS
        else -> null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(RemindoRoutes.ACCOUNT_ONBOARDING) {
                OnboardingAccountScreen(
                    onAccountCreated = {
                        val next = if (allPermissionsGranted) {
                            RemindoRoutes.HOME
                        } else {
                            RemindoRoutes.PERMISSIONS_ONBOARDING
                        }
                        navController.navigate(next) {
                            popUpTo(RemindoRoutes.ACCOUNT_ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(RemindoRoutes.PERMISSIONS_ONBOARDING) {
                PermissionsOnboardingScreen(
                    onAllPermissionsGranted = {
                        navController.navigate(RemindoRoutes.HOME) {
                            popUpTo(RemindoRoutes.PERMISSIONS_ONBOARDING) { inclusive = true }
                        }
                    }
                )
            }

            composable(RemindoRoutes.HOME) {
                ReminderHomeScreen(
                    onAddReminder = { navController.navigate(RemindoRoutes.reminderEditor()) },
                    onOpenCalendar = { navController.navigate(RemindoRoutes.REMINDERS_CALENDAR) },
                    onOpenAllReminders = { navController.navigate(RemindoRoutes.REMINDERS_LIST) },
                    onOpenReminderDetail = { id -> navController.navigate(RemindoRoutes.reminderDetail(id)) }
                )
            }

            composable(RemindoRoutes.REMINDERS_LIST) {
                RemindersListScreen(
                    onBack = { navController.popBackStack() },
                    onAddReminder = { navController.navigate(RemindoRoutes.reminderEditor()) },
                    onOpenDetail = { id -> navController.navigate(RemindoRoutes.reminderDetail(id)) }
                )
            }

            composable(RemindoRoutes.REMINDERS_CALENDAR) {
                RemindersCalendarScreen(
                    onBack = { navController.popBackStack() },
                    onOpenReminderDetail = { id -> navController.navigate(RemindoRoutes.reminderDetail(id)) }
                )
            }

            composable(
                route = RemindoRoutes.REMINDER_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                val id = entry.arguments?.getString("id").orEmpty()
                ReminderDetailScreen(
                    reminderId = id,
                    onBack = { navController.popBackStack() },
                    onEdit = { editId -> navController.navigate(RemindoRoutes.reminderEditor(editId)) }
                )
            }

            composable(
                route = RemindoRoutes.REMINDER_EDITOR,
                arguments = listOf(navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null })
            ) { entry ->
                ReminderEditorScreen(
                    reminderId = entry.arguments?.getString("id"),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(RemindoRoutes.TODO) {
                TodoListScreen(
                    onAddTodo = { navController.navigate(RemindoRoutes.TODO_EDITOR) },
                    onOpenCalendar = { navController.navigate(RemindoRoutes.TODO_CALENDAR) },
                    onOpenProgress = { navController.navigate(RemindoRoutes.TODO_PROGRESS) }
                )
            }

            composable(RemindoRoutes.TODO_EDITOR) {
                TodoEditorScreen(onBack = { navController.popBackStack() })
            }

            composable(RemindoRoutes.TODO_CALENDAR) {
                TodoCalendarScreen(onBack = { navController.popBackStack() })
            }

            composable(RemindoRoutes.TODO_PROGRESS) {
                TodoProgressScreen(onBack = { navController.popBackStack() })
            }

            composable(RemindoRoutes.AUTOMATION) {
                AutomationScreen(
                    onOpenWeather = { navController.navigate(RemindoRoutes.WEATHER_REPORT) },
                    onOpenCategory = { cat -> navController.navigate(RemindoRoutes.automationCategory(cat)) },
                    onOpenDropbuy = { navController.navigate(RemindoRoutes.DROPBUY) }
                )
            }

            composable(
                route = RemindoRoutes.AUTOMATION_CATEGORY,
                arguments = listOf(navArgument("category") { type = NavType.StringType })
            ) { entry ->
                val cat = AutomationCategory.fromStorage(entry.arguments?.getString("category"))
                AutomationEditorScreen(
                    category = cat,
                    onBack = { navController.popBackStack() },
                    onAddItem = { navController.navigate(RemindoRoutes.automationItemEditor(cat)) },
                    onEditItem = { id -> navController.navigate(RemindoRoutes.automationItemEditor(cat, id)) }
                )
            }

            composable(
                route = RemindoRoutes.AUTOMATION_ITEM_EDITOR,
                arguments = listOf(
                    navArgument("category") { type = NavType.StringType },
                    navArgument("id") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { entry ->
                val cat = AutomationCategory.fromStorage(entry.arguments?.getString("category"))
                AutomationItemEditorScreen(
                    category = cat,
                    itemId = entry.arguments?.getString("id"),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(RemindoRoutes.WEATHER_REPORT) {
                WeatherReportScreen(
                    onBack = { navController.popBackStack() },
                    onAddWeatherSchedule = { navController.navigate(RemindoRoutes.WEATHER_ADD) }
                )
            }

            composable(RemindoRoutes.WEATHER_ADD) {
                AddWeatherScreen(onBack = { navController.popBackStack() })
            }

            composable(RemindoRoutes.DROPBUY) {
                DropbuyScreen(
                    onBack = { navController.popBackStack() },
                    onAddProduct = { navController.navigate(RemindoRoutes.DROPBUY_ADD) },
                    onOpenDetail = { id -> navController.navigate(RemindoRoutes.dropbuyDetail(id)) }
                )
            }

            composable(RemindoRoutes.DROPBUY_ADD) {
                DropbuyAddProductScreen(onBack = { navController.popBackStack() })
            }

            composable(
                route = RemindoRoutes.DROPBUY_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                DropbuyDetailScreen(
                    productId = entry.arguments?.getString("id").orEmpty(),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(RemindoRoutes.SETTINGS) {
                SettingsScreen(
                    onOpenPermissions = { navController.navigate(RemindoRoutes.SETTINGS_PERMISSIONS) },
                    onOpenVoice = { navController.navigate(RemindoRoutes.SETTINGS_VOICE) },
                    onOpenFaq = { navController.navigate(RemindoRoutes.SETTINGS_FAQ) },
                    onOpenFeedback = { navController.navigate(RemindoRoutes.SETTINGS_FEEDBACK) },
                    onOpenPrivacyPolicy = { navController.navigate(RemindoRoutes.SETTINGS_PRIVACY) }
                )
            }

            composable(RemindoRoutes.SETTINGS_PERMISSIONS) {
                SettingsPermissionsScreen(onBack = { navController.popBackStack() })
            }

            composable(RemindoRoutes.SETTINGS_VOICE) {
                VoiceComingSoonScreen(onBack = { navController.popBackStack() })
            }

            composable(RemindoRoutes.SETTINGS_FAQ) {
                FaqScreen(onBack = { navController.popBackStack() })
            }

            composable(RemindoRoutes.SETTINGS_FEEDBACK) {
                FeedbackScreen(onBack = { navController.popBackStack() })
            }

            composable(RemindoRoutes.SETTINGS_PRIVACY) {
                PrivacyPolicyScreen(onBack = { navController.popBackStack() })
            }
        }

        if (activeMainTab != null) {
            RemindoBottomNavBar(
                activeTab = activeMainTab,
                onSelectTab = { tab ->
                    onPlayNavTone()
                    val dest = when (tab) {
                        RemindoMainTab.REMINDO -> RemindoRoutes.HOME
                        RemindoMainTab.TODO -> RemindoRoutes.TODO
                        RemindoMainTab.AUTOMATION -> RemindoRoutes.AUTOMATION
                        RemindoMainTab.SETTINGS -> RemindoRoutes.SETTINGS
                    }
                    if (currentRoute != dest) {
                        navController.navigate(dest) {
                            popUpTo(RemindoRoutes.HOME) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
