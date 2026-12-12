package com.pixel.callreminderprototype.domain.model

enum class RepeatMode(val storageValue: String) {
    NONE("None"),
    DAILY("Daily"),
    WEEKLY("Weekly");

    companion object {
        fun fromStorage(raw: String?): RepeatMode {
            return when (raw?.trim()) {
                "Daily" -> DAILY
                "Weekly" -> WEEKLY
                else -> NONE
            }
        }
    }
}

enum class AutomationType(val storageValue: String) {
    REMINDER("REMINDER"),
    WEATHER("WEATHER");

    companion object {
        fun fromStorage(raw: String?): AutomationType {
            return if (raw?.trim() == "WEATHER") WEATHER else REMINDER
        }
    }
}

enum class AutomationCategory(val storageValue: String) {
    AUTO("auto"),
    TABLETS("tablets"),
    HYDRATION("hydration");

    companion object {
        fun fromStorage(raw: String?): AutomationCategory {
            return when (raw?.trim()?.lowercase()) {
                "tablets" -> TABLETS
                "hydration" -> HYDRATION
                else -> AUTO
            }
        }
    }
}

data class UserAccount(
    val firstName: String,
    val phoneNumber: String,
    val email: String,
    val city: String,
    val createdAt: Long
)

data class ReminderItem(
    val id: String,
    val title: String,
    val timeMillis: Long,
    val startAt: Long = timeMillis,
    val language: String = "en",
    val repeat: RepeatMode = RepeatMode.NONE,
    val enabled: Boolean = true,
    val description: String = "",
    val completedOccurrenceAt: Long? = null,
    val hiddenFromHome: Boolean = false
)

data class AutomationItem(
    val id: String,
    val startAt: Long,
    val type: AutomationType,
    val category: AutomationCategory = AutomationCategory.AUTO,
    val title: String,
    val subtitle: String = "",
    val mealTiming: String = "",
    val city: String = "",
    val hour: Int,
    val minute: Int,
    val days: List<Int> = emptyList(),
    val language: String = "en",
    val enabled: Boolean = true
)

data class WeatherSettings(
    val city: String = "",
    val language: String = "en",
    val enabled: Boolean = false
)

data class TodoItem(
    val id: String,
    val title: String,
    val completed: Boolean = false,
    val missed: Boolean = false,
    val createdAt: Long,
    val dueAt: Long? = null,
    val hasTime: Boolean = false
)

data class DropbuyPricePoint(
    val price: String,
    val timestamp: Long,
    val currency: String = "INR"
)

data class DropbuyProduct(
    val id: String,
    val url: String,
    val title: String,
    val storeName: String? = null,
    val imageUrl: String? = null,
    val addedPrice: String? = null,
    val currentPrice: String? = null,
    val currency: String = "INR",
    val targetPrice: String,
    val checkIntervalMinutes: Int = 30,
    val createdAt: Long,
    val lastCheckedAt: Long? = null,
    val totalChecks: Int = 0,
    val priceHistory: List<DropbuyPricePoint> = emptyList(),
    val alerted: Boolean = false,
    val lastCheckError: String? = null
)

data class WeatherSnapshot(
    val city: String,
    val temperatureC: Int,
    val condition: String
)

enum class HourlySlotKind {
    WEATHER,
    SUNRISE,
    SUNSET
}

data class HourlyWeatherSlot(
    val id: String,
    val timeLabel: String,
    val kind: HourlySlotKind,
    val weatherCode: Int,
    val temperatureC: Int? = null,
    val isNight: Boolean = false
)

data class DetailedWeather(
    val city: String,
    val country: String,
    val temperatureC: Int,
    val feelsLikeC: Int,
    val condition: String,
    val highC: Int,
    val lowC: Int,
    val humidityPercent: Int,
    val windKmh: Int,
    val rainChancePercent: Int,
    val sunrise: String,
    val sunset: String,
    val hourlySummary: String,
    val hourlySlots: List<HourlyWeatherSlot>,
    val spokenReport: String
)

data class RequiredPermissionStatus(
    val notifications: Boolean = false,
    val exactAlarms: Boolean = false,
    val phoneState: Boolean = false,
    val callingAccount: Boolean = false
) {
    val allGranted: Boolean
        get() = notifications && exactAlarms && phoneState && callingAccount
    val completedCount: Int
        get() = listOf(notifications, exactAlarms, phoneState, callingAccount).count { it }
}

data class InstallIdentityInfo(
    val installationId: String,
    val firstInstalledAt: Long,
    val appVersion: String,
    val storageScope: String = "this-device-installation"
)

data class MotivationQuote(
    val text: String,
    val author: String
)
