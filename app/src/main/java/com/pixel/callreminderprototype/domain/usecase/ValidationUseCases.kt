package com.pixel.callreminderprototype.domain.usecase

import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.RepeatMode
import java.net.URI
import java.util.Calendar
import java.util.Locale

sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val message: String, val field: String? = null) : ValidationResult
}

object RemindoValidation {
    private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$", RegexOption.IGNORE_CASE)
    private val PHONE_REGEX = Regex("^\\d{10}$")
    private val URL_REGEX = Regex("https?://[^\\s<>\"']+", RegexOption.IGNORE_CASE)

    fun countLetters(text: String): Int = text.count { it.isLetter() }

    fun validateAccount(
        firstName: String,
        phoneNumber: String,
        email: String,
        city: String
    ): ValidationResult {
        val trimmedName = firstName.trim()
        val trimmedPhone = phoneNumber.trim()
        val trimmedEmail = email.trim().lowercase(Locale.US)
        val trimmedCity = city.trim()
        val letterCount = countLetters(trimmedName)

        if (trimmedName.isEmpty()) return ValidationResult.Invalid("Please enter your first name.", "firstName")
        if (letterCount < 4) return ValidationResult.Invalid("Minimum 4 letters in name.", "firstName")
        if (letterCount > 10) return ValidationResult.Invalid("Maximum 10 letters in name.", "firstName")
        if (!PHONE_REGEX.matches(trimmedPhone)) {
            return ValidationResult.Invalid("Wrong phone number. Please enter exactly 10 digits.", "phoneNumber")
        }
        if (!EMAIL_REGEX.matches(trimmedEmail)) {
            return ValidationResult.Invalid("Please enter a valid Gmail or email.com address.", "email")
        }
        if (trimmedCity.isEmpty()) return ValidationResult.Invalid("Please enter your city.", "city")
        return ValidationResult.Valid
    }

    fun validateProfileEdit(firstName: String, email: String): ValidationResult {
        val trimmedName = firstName.trim()
        val trimmedEmail = email.trim()
        if (trimmedName.isEmpty()) return ValidationResult.Invalid("Please enter your name.", "firstName")
        if (!Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$").matches(trimmedEmail)) {
            return ValidationResult.Invalid("Please enter a valid email address.", "email")
        }
        return ValidationResult.Valid
    }

    fun validateReminder(
        title: String,
        description: String,
        scheduledMillis: Long?,
        nowMillis: Long = System.currentTimeMillis()
    ): ValidationResult {
        val titleLetters = countLetters(title.trim())
        val descLetters = countLetters(description.trim())
        if (titleLetters < 4) return ValidationResult.Invalid("Reminder title minimum four letters.", "title")
        if (descLetters < 9) return ValidationResult.Invalid("What you remind minimum nine letters.", "description")
        if (scheduledMillis == null) return ValidationResult.Invalid("Please select a date and time.", "time")

        val minAllowed = nextMinuteMillis(nowMillis)
        if (scheduledMillis < minAllowed) {
            return ValidationResult.Invalid("Choose a time in the next minute or later.", "time")
        }
        return ValidationResult.Valid
    }

    fun validateAutomationItem(
        category: AutomationCategory,
        title: String,
        note: String,
        hour: Int?,
        minute: Int?,
        mealTiming: String,
        nowMillis: Long = System.currentTimeMillis()
    ): ValidationResult {
        val trimmedTitle = title.trim()
        val trimmedNote = note.trim()

        when (category) {
            AutomationCategory.TABLETS -> {
                if (countLetters(trimmedTitle) < 4) {
                    return ValidationResult.Invalid("Invalid tablet name.", "title")
                }
            }
            AutomationCategory.AUTO -> {
                if (countLetters(trimmedTitle) < 4) {
                    return ValidationResult.Invalid("Reminder title minimum four letters.", "title")
                }
                if (countLetters(trimmedNote) < 9) {
                    return ValidationResult.Invalid("What you remind minimum nine letters.", "description")
                }
            }
            AutomationCategory.HYDRATION -> {
                if (trimmedNote.isEmpty()) {
                    return ValidationResult.Invalid("Please set quantity.", "note")
                }
            }
        }

        if (hour == null || minute == null) {
            return ValidationResult.Invalid("Please select a time.", "time")
        }

        if (isWithinCurrentMinute(hour, minute, nowMillis)) {
            return ValidationResult.Invalid("Choose a time in the next minute or later.", "time")
        }

        if (category == AutomationCategory.TABLETS) {
            val options = getTabletMealOptions(hour)
            if (options.isNotEmpty() && mealTiming !in options) {
                return ValidationResult.Invalid("Select the available before or after meal timing.", "mealTiming")
            }
        }

        return ValidationResult.Valid
    }

    fun validateTodo(title: String, hasDate: Boolean): ValidationResult {
        if (title.trim().isEmpty()) return ValidationResult.Invalid("Enter a task first.", "title")
        if (!hasDate) return ValidationResult.Invalid("Please select a date.", "date")
        return ValidationResult.Valid
    }

    fun validateWeatherAutomation(
        city: String,
        hour: Int?,
        minute: Int?,
        nowMillis: Long = System.currentTimeMillis()
    ): ValidationResult {
        if (city.trim().isEmpty()) {
            return ValidationResult.Invalid("A verified district is required before creating a weather report.", "city")
        }
        if (hour == null || minute == null) {
            return ValidationResult.Invalid("Please select a time.", "time")
        }
        if (isWithinCurrentMinute(hour, minute, nowMillis)) {
            return ValidationResult.Invalid("Choose a time in the next minute or later.", "time")
        }
        return ValidationResult.Valid
    }

    fun validateDropbuyDraft(
        title: String,
        currentPriceRaw: String,
        targetPriceRaw: String,
        intervalMinutes: Int?
    ): ValidationResult {
        if (title.trim().isEmpty()) return ValidationResult.Invalid("Enter the product name.", "title")
        if (intervalMinutes == null || intervalMinutes <= 0) {
            return ValidationResult.Invalid("Select a price check interval.", "interval")
        }
        val current = currentPriceRaw.replace(",", "").trim().toDoubleOrNull()
        if (current == null || current <= 0.0) {
            return ValidationResult.Invalid("Enter a valid current product price.", "currentPrice")
        }
        val target = targetPriceRaw.replace(",", "").trim().toDoubleOrNull()
        if (target == null || target <= 0.0) {
            return ValidationResult.Invalid("Enter a valid target price.", "targetPrice")
        }
        return ValidationResult.Valid
    }

    fun extractFirstHttpUrl(text: String): String? {
        val matches = URL_REGEX.findAll(text)
        for (match in matches) {
            val cleaned = match.value.trimEnd(')', ',', '.', ';', '!', '?', ']', '}')
            try {
                val uri = URI(cleaned)
                val scheme = uri.scheme?.lowercase(Locale.US)
                val host = uri.host
                if ((scheme == "http" || scheme == "https") && !host.isNullOrBlank() && host.contains('.')) {
                    return uri.toString()
                }
            } catch (_: Exception) {
                // Continue scanning
            }
        }
        return null
    }

    fun getTabletMealOptions(hour24: Int): List<String> = when (hour24) {
        in 5..11 -> listOf("Before Breakfast", "After Breakfast")
        in 12..14 -> listOf("Before Lunch", "After Lunch")
        in 18..22 -> listOf("Before Dinner", "After Dinner")
        else -> emptyList()
    }

    fun nextMinuteMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.MINUTE, 1)
        }
        return cal.timeInMillis
    }

    fun isWithinCurrentMinute(hour: Int, minute: Int, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val calNow = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val chosen = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return chosen.timeInMillis in calNow.timeInMillis until (calNow.timeInMillis + 60_000L)
    }
}

object SpokenMessageBuilder {
    fun buildAnnouncementText(
        title: String,
        customSpokenMessage: String?,
        firstName: String?,
        hour24: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    ): String {
        val greeting = when (hour24) {
            in 5..11 -> "Good morning!"
            in 12..16 -> "Good afternoon!"
            else -> "Good evening!"
        }
        val spokenBody = customSpokenMessage?.trim()?.takeIf { it.isNotEmpty() } ?: title
        val personal = firstName?.trim()?.takeIf { it.isNotEmpty() }?.let { "Hello $it." } ?: "Hello."
        return "$personal $greeting $spokenBody"
    }

    fun buildAutomationSpokenMessage(item: AutomationItem): String {
        val title = item.title.trim()
        val detail = item.subtitle.trim()
        return when (item.category) {
            AutomationCategory.AUTO -> {
                val reminderText = detail.ifEmpty { title }
                listOf(reminderText, "Believe in your efforts, move forward.")
                    .filter { it.isNotEmpty() }
                    .joinToString(" ")
            }
            AutomationCategory.TABLETS -> {
                val meal = item.mealTiming.trim()
                val tablet = title.ifEmpty { "your tablet" }
                val mealPart = if (meal.isNotEmpty()) "$meal " else ""
                "It's time to take your tablet. ${mealPart}take $tablet do not forget. Have a good day, and take care!"
            }
            AutomationCategory.HYDRATION -> {
                val quantity = title.ifEmpty { detail }.trim()
                val amount = if (quantity.isNotEmpty()) "$quantity of water" else "some water"
                "Leave your work for a moment and take a refreshing water break. Drink $amount. Then continue your work."
            }
        }
    }
}

object OccurrenceCalculator {
    fun advanceOccurrence(
        timeMillis: Long,
        repeat: RepeatMode,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        if (repeat == RepeatMode.NONE) return timeMillis
        val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
        while (cal.timeInMillis <= nowMillis) {
            when (repeat) {
                RepeatMode.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
                RepeatMode.WEEKLY -> cal.add(Calendar.DAY_OF_YEAR, 7)
                RepeatMode.NONE -> break
            }
        }
        return cal.timeInMillis
    }

    fun nextDailyTriggerMillis(
        hour: Int,
        minute: Int,
        days: List<Int> = emptyList(),
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        if (days.isNotEmpty() && days.size < 7) {
            val allowedCalDays = days.map { (it % 7) + 1 }.toSet() // JS 0=Sun -> Calendar.SUNDAY=1
            var guard = 0
            while (cal.get(Calendar.DAY_OF_WEEK) !in allowedCalDays && guard < 8) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
                guard++
            }
        }
        return cal.timeInMillis
    }

    fun formatAutomationDaysLabel(days: List<Int>): String {
        if (days.isEmpty() || days.size >= 7) return "Every day"
        val dayOrder = listOf(1, 2, 3, 4, 5, 6, 0)
        val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        val unique = days.filter { it in 0..6 }.toSet()
        if (unique.isEmpty() || unique.size >= 7) return "Every day"
        val ordered = dayOrder.filter { it in unique }
        if (ordered == listOf(1, 2, 3, 4, 5)) return "Weekdays"
        if (ordered == listOf(6, 0)) return "Weekends"
        return ordered.joinToString(", ") { dayNames[it] }
    }

    fun inferStoreName(url: String): String {
        return try {
            val host = URI(url).host?.lowercase(Locale.US)?.removePrefix("www.") ?: return "Product website"
            val knownStores = listOf(
                "amazon." to "Amazon",
                "flipkart." to "Flipkart",
                "myntra." to "Myntra",
                "meesho." to "Meesho",
                "ajio." to "AJIO",
                "nykaa." to "Nykaa",
                "tatacliq." to "Tata CLiQ",
                "jiomart." to "JioMart",
                "croma." to "Croma",
                "reliancedigital." to "Reliance Digital",
                "shopsy." to "Shopsy",
                "snapdeal." to "Snapdeal",
                "ebay." to "eBay",
                "etsy." to "Etsy",
                "walmart." to "Walmart",
                "target." to "Target",
                "bestbuy." to "Best Buy",
                "aliexpress." to "AliExpress"
            )
            knownStores.firstOrNull { host.contains(it.first) }?.second ?: run {
                val parts = host.split('.')
                val raw = if (parts.size > 1) parts[parts.size - 2] else host
                raw.replace('-', ' ').replace('_', ' ')
                    .split(' ')
                    .filter { it.isNotBlank() }
                    .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
            }
        } catch (_: Exception) {
            "Product website"
        }
    }

    fun inferTitleFromUrl(url: String): String {
        return try {
            val uri = URI(url)
            val ignored = setOf("dp", "gp", "product", "products", "p", "item", "items", "buy", "shop", "store", "itm", "in", "en", "us")
            val best = (uri.path ?: "")
                .split('/')
                .map { it.trim() }
                .filter { part ->
                    part.isNotEmpty() &&
                        part.lowercase(Locale.US) !in ignored &&
                        !Regex("^[A-Z0-9]{8,}$").matches(part) &&
                        !Regex("^\\d+$").matches(part)
                }
                .maxByOrNull { it.length }
                .orEmpty()
            if (best.isEmpty()) return ""
            best.replace(Regex("\\.html?$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("[-_+]+"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
                .take(120)
                .split(' ')
                .filter { it.isNotBlank() }
                .joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
        } catch (_: Exception) {
            ""
        }
    }
}
