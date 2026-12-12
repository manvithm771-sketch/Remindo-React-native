package com.pixel.callreminderprototype.data.local.migration

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pixel.callreminderprototype.data.local.datastore.RemindoPreferencesDataStore
import com.pixel.callreminderprototype.data.local.db.RemindoDatabase
import com.pixel.callreminderprototype.data.local.entity.AutomationEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyPricePointEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyProductEntity
import com.pixel.callreminderprototype.data.local.entity.ReminderEntity
import com.pixel.callreminderprototype.data.local.entity.TodoEntity
import com.pixel.callreminderprototype.data.local.entity.UserAccountEntity
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Imports any pre-existing JSON / SharedPreferences records created by earlier
 * WebView-backed Remindo releases without overwriting existing Room records.
 */
@Singleton
class LegacyDataMigrator @Inject constructor(
    @ApplicationContext private val context: Context,
    private val database: RemindoDatabase,
    private val preferencesDataStore: RemindoPreferencesDataStore,
    private val gson: Gson
) {
    suspend fun migrateIfNeeded() = withContext(Dispatchers.IO) {
        if (preferencesDataStore.isLegacyMigrated()) return@withContext

        try {
            migrateAccount()
            migrateReminders()
            migrateAutomations()
            migrateTodos()
            migrateDropbuy()
            migrateWeatherPrefs()
        } catch (e: Exception) {
            Log.w("LegacyDataMigrator", "Non-fatal legacy migration error", e)
        } finally {
            preferencesDataStore.markLegacyMigrated()
        }
    }

    private fun readLegacyJson(fileNames: List<String>, prefNames: List<Pair<String, String>>): String? {
        for (fileName in fileNames) {
            val file = File(context.filesDir, fileName)
            if (file.exists() && file.canRead()) {
                val text = file.readText().trim()
                if (text.isNotEmpty()) return text
            }
        }
        for ((prefName, key) in prefNames) {
            val sp = context.getSharedPreferences(prefName, Context.MODE_PRIVATE)
            val value = sp.getString(key, null)?.trim()
            if (!value.isNullOrEmpty()) return value
        }
        return null
    }

    private suspend fun migrateAccount() {
        if (database.accountDao().getAccount() != null) return
        val raw = readLegacyJson(
            fileNames = listOf("user_account.json", "remindo_user_account.json"),
            prefNames = listOf(
                "remindo_account_prefs" to "user_account",
                "pixel_call_reminders_prefs" to "remindo_user_account"
            )
        ) ?: return
        val mapType = object : TypeToken<Map<String, Any?>>() {}.type
        val parsed: Map<String, Any?> = gson.fromJson(raw, mapType) ?: return
        val firstName = parsed["firstName"]?.toString()?.trim().orEmpty()
        val phoneNumber = parsed["phoneNumber"]?.toString()?.trim().orEmpty()
        val email = parsed["email"]?.toString()?.trim().orEmpty()
        if (firstName.isNotEmpty() && phoneNumber.isNotEmpty() && email.isNotEmpty()) {
            database.accountDao().upsert(
                UserAccountEntity(
                    id = 1,
                    firstName = firstName,
                    phoneNumber = phoneNumber,
                    email = email.lowercase(),
                    city = parsed["city"]?.toString()?.trim().orEmpty(),
                    createdAt = (parsed["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun migrateReminders() {
        if (database.reminderDao().getAll().isNotEmpty()) return
        val raw = readLegacyJson(
            fileNames = listOf("reminders.json", "pixel_call_reminders_items.json"),
            prefNames = listOf("pixel_call_reminders_prefs" to "pixel_call_reminders_items")
        ) ?: return
        val listType = object : TypeToken<List<Map<String, Any?>>>() {}.type
        val rows: List<Map<String, Any?>> = gson.fromJson(raw, listType) ?: return
        val entities = rows.mapNotNull { row ->
            val id = row["id"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val timeMillis = (row["timeMillis"] as? Number)?.toLong() ?: return@mapNotNull null
            ReminderEntity(
                id = id,
                title = row["title"]?.toString().orEmpty(),
                timeMillis = timeMillis,
                startAt = (row["startAt"] as? Number)?.toLong() ?: timeMillis,
                language = row["language"]?.toString() ?: "en",
                repeat = row["repeat"]?.toString() ?: "None",
                enabled = (row["enabled"] as? Boolean) ?: true,
                description = row["description"]?.toString().orEmpty(),
                completedOccurrenceAt = (row["completedOccurrenceAt"] as? Number)?.toLong(),
                hiddenFromHome = (row["hiddenFromHome"] as? Boolean) ?: false
            )
        }
        if (entities.isNotEmpty()) {
            database.reminderDao().insertAllIgnore(entities)
        }
    }

    private suspend fun migrateAutomations() {
        if (database.automationDao().getAll().isNotEmpty()) return
        val raw = readLegacyJson(
            fileNames = listOf("automations.json", "pixel_daily_automations_items.json"),
            prefNames = listOf("pixel_daily_automations_prefs" to "pixel_daily_automations_items")
        ) ?: return
        val listType = object : TypeToken<List<Map<String, Any?>>>() {}.type
        val rows: List<Map<String, Any?>> = gson.fromJson(raw, listType) ?: return
        val entities = rows.mapNotNull { row ->
            val id = row["id"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val days = (row["days"] as? List<*>)?.mapNotNull { (it as? Number)?.toInt() }?.joinToString(",") ?: ""
            AutomationEntity(
                id = id,
                startAt = (row["startAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                type = row["type"]?.toString() ?: "REMINDER",
                category = row["category"]?.toString() ?: "auto",
                title = row["title"]?.toString().orEmpty(),
                subtitle = row["subtitle"]?.toString().orEmpty(),
                mealTiming = row["mealTiming"]?.toString().orEmpty(),
                city = row["city"]?.toString().orEmpty(),
                hour = ((row["hour"] as? Number)?.toInt() ?: 8).coerceIn(0, 23),
                minute = ((row["minute"] as? Number)?.toInt() ?: 0).coerceIn(0, 59),
                daysCsv = days,
                language = row["language"]?.toString() ?: "en",
                enabled = (row["enabled"] as? Boolean) ?: true
            )
        }
        if (entities.isNotEmpty()) {
            database.automationDao().insertAllIgnore(entities)
        }
    }

    private suspend fun migrateTodos() {
        if (database.todoDao().getAll().isNotEmpty()) return
        val raw = readLegacyJson(
            fileNames = listOf("todos.json", "pixel_call_todo_items.json"),
            prefNames = listOf("pixel_call_todo_prefs" to "pixel_call_todo_items")
        ) ?: return
        val listType = object : TypeToken<List<Map<String, Any?>>>() {}.type
        val rows: List<Map<String, Any?>> = gson.fromJson(raw, listType) ?: return
        val entities = rows.mapNotNull { row ->
            val id = row["id"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            TodoEntity(
                id = id,
                title = row["title"]?.toString().orEmpty(),
                completed = (row["completed"] as? Boolean) ?: false,
                missed = (row["missed"] as? Boolean) ?: false,
                createdAt = (row["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                dueAt = (row["dueAt"] as? Number)?.toLong(),
                hasTime = (row["hasTime"] as? Boolean) ?: false
            )
        }
        if (entities.isNotEmpty()) {
            database.todoDao().insertAllIgnore(entities)
        }
    }

    private suspend fun migrateDropbuy() {
        if (database.dropbuyDao().getAllWithHistory().isNotEmpty()) return
        val raw = readLegacyJson(
            fileNames = listOf("dropbuy_products.json", "remindo_dropbuy_products_v1.json"),
            prefNames = listOf("dropbuy_prefs" to "remindo_dropbuy_products_v1")
        ) ?: return
        val listType = object : TypeToken<List<Map<String, Any?>>>() {}.type
        val rows: List<Map<String, Any?>> = gson.fromJson(raw, listType) ?: return
        for (row in rows) {
            val id = row["id"]?.toString()?.takeIf { it.isNotBlank() } ?: continue
            val url = row["url"]?.toString()?.takeIf { it.isNotBlank() } ?: continue
            val title = row["title"]?.toString()?.takeIf { it.isNotBlank() } ?: continue
            val targetPrice = row["targetPrice"]?.toString()?.takeIf { it.isNotBlank() } ?: continue
            val productEntity = DropbuyProductEntity(
                id = id,
                url = url,
                title = title,
                storeName = row["storeName"]?.toString(),
                imageUrl = row["imageUrl"]?.toString(),
                addedPrice = row["addedPrice"]?.toString(),
                currentPrice = row["currentPrice"]?.toString(),
                currency = row["currency"]?.toString() ?: "INR",
                targetPrice = targetPrice,
                checkIntervalMinutes = (row["checkIntervalMinutes"] as? Number)?.toInt() ?: 30,
                createdAt = (row["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis(),
                lastCheckedAt = (row["lastCheckedAt"] as? Number)?.toLong(),
                totalChecks = (row["totalChecks"] as? Number)?.toInt() ?: 0,
                alerted = (row["alerted"] as? Boolean) ?: false,
                lastCheckError = row["lastCheckError"]?.toString()
            )
            database.dropbuyDao().upsertProduct(productEntity)
            val historyRaw = row["priceHistory"] as? List<*> ?: emptyList<Any>()
            val points = historyRaw.mapNotNull { entry ->
                val map = entry as? Map<*, *> ?: return@mapNotNull null
                val price = map["price"]?.toString() ?: return@mapNotNull null
                val timestamp = (map["timestamp"] as? Number)?.toLong() ?: return@mapNotNull null
                DropbuyPricePointEntity(
                    productId = id,
                    price = price,
                    timestamp = timestamp,
                    currency = map["currency"]?.toString() ?: productEntity.currency
                )
            }
            if (points.isNotEmpty()) {
                database.dropbuyDao().insertPricePoints(points)
            }
        }
    }

    private suspend fun migrateWeatherPrefs() {
        val current = preferencesDataStore.getWeatherSettings()
        if (current.city.isNotBlank()) return
        val raw = readLegacyJson(
            fileNames = listOf("weather_prefs.json"),
            prefNames = listOf("call_reminder_weather_prefs" to "call_reminder_weather_prefs")
        ) ?: return
        val mapType = object : TypeToken<Map<String, Any?>>() {}.type
        val parsed: Map<String, Any?> = gson.fromJson(raw, mapType) ?: return
        val city = parsed["city"]?.toString()?.trim().orEmpty()
        if (city.isNotEmpty()) {
            preferencesDataStore.saveWeatherSettings(
                WeatherSettings(
                    city = city,
                    language = parsed["language"]?.toString() ?: "en",
                    enabled = (parsed["enabled"] as? Boolean) ?: false
                )
            )
        }
    }
}
