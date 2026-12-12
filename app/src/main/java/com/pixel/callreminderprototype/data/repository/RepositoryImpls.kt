package com.pixel.callreminderprototype.data.repository

import com.google.gson.Gson
import com.pixel.callreminderprototype.BuildConfig
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.data.local.dao.AccountDao
import com.pixel.callreminderprototype.data.local.dao.AutomationDao
import com.pixel.callreminderprototype.data.local.dao.DropbuyDao
import com.pixel.callreminderprototype.data.local.dao.ReminderDao
import com.pixel.callreminderprototype.data.local.dao.TodoDao
import com.pixel.callreminderprototype.data.local.datastore.RemindoPreferencesDataStore
import com.pixel.callreminderprototype.data.local.entity.AutomationEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyPricePointEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyProductEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyProductWithHistory
import com.pixel.callreminderprototype.data.local.entity.ReminderEntity
import com.pixel.callreminderprototype.data.local.entity.TodoEntity
import com.pixel.callreminderprototype.data.local.entity.UserAccountEntity
import com.pixel.callreminderprototype.data.remote.api.OpenMeteoForecastApi
import com.pixel.callreminderprototype.data.remote.api.OpenMeteoGeocodingApi
import com.pixel.callreminderprototype.data.remote.api.ProductScraperService
import com.pixel.callreminderprototype.data.remote.api.RegistrationApiService
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.DetailedWeather
import com.pixel.callreminderprototype.domain.model.DropbuyPricePoint
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.model.HourlySlotKind
import com.pixel.callreminderprototype.domain.model.HourlyWeatherSlot
import com.pixel.callreminderprototype.domain.model.InstallIdentityInfo
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.model.WeatherSnapshot
import com.pixel.callreminderprototype.domain.repository.AccountRepository
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.DropbuyRepository
import com.pixel.callreminderprototype.domain.repository.ExtractedProductMetadata
import com.pixel.callreminderprototype.domain.repository.PriceCheckResult
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.domain.repository.SettingsRepository
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class AccountRepositoryImpl @Inject constructor(
    private val accountDao: AccountDao,
    private val registrationApi: RegistrationApiService,
    private val gson: Gson
) : AccountRepository {

    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun observeAccount(): Flow<UserAccount?> = accountDao.observeAccount().map { it?.toDomain() }

    override suspend fun getAccount(): UserAccount? = accountDao.getAccount()?.toDomain()

    override suspend fun saveAccount(account: UserAccount): UserAccount {
        val normalized = account.copy(
            firstName = account.firstName.trim(),
            phoneNumber = account.phoneNumber.trim(),
            email = account.email.trim().lowercase(Locale.US),
            city = account.city.trim(),
            createdAt = if (account.createdAt > 0L) account.createdAt else System.currentTimeMillis()
        )
        accountDao.upsert(normalized.toEntity())
        return normalized
    }

    override suspend fun updateProfile(firstName: String, email: String): UserAccount? {
        val existing = accountDao.getAccount()?.toDomain() ?: return null
        val updated = existing.copy(
            firstName = firstName.trim(),
            email = email.trim().lowercase(Locale.US)
        )
        accountDao.upsert(updated.toEntity())
        return updated
    }

    override fun submitRegistrationCopyInBackground(account: UserAccount) {
        backgroundScope.launch {
            try {
                val payload = gson.toJson(
                    mapOf(
                        "name" to account.firstName,
                        "email" to account.email,
                        "phone" to account.phoneNumber,
                        "city" to account.city
                    )
                )
                registrationApi.submitRegistration(
                    payload.toRequestBody("text/plain;charset=UTF-8".toMediaType())
                )
            } catch (_: Exception) {
                // Local account persistence succeeded; background copy is best-effort.
            }
        }
    }

    private fun UserAccountEntity.toDomain() = UserAccount(
        firstName = firstName,
        phoneNumber = phoneNumber,
        email = email,
        city = city,
        createdAt = createdAt
    )

    private fun UserAccount.toEntity() = UserAccountEntity(
        id = 1,
        firstName = firstName,
        phoneNumber = phoneNumber,
        email = email,
        city = city,
        createdAt = createdAt
    )
}

@Singleton
class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao
) : ReminderRepository {

    override fun observeReminders(): Flow<List<ReminderItem>> =
        reminderDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllReminders(): List<ReminderItem> =
        reminderDao.getAll().map { it.toDomain() }

    override suspend fun getReminderById(id: String): ReminderItem? =
        reminderDao.getById(id)?.toDomain()

    override suspend fun saveReminder(item: ReminderItem) {
        reminderDao.upsert(item.toEntity())
    }

    override suspend fun deleteReminder(id: String) {
        reminderDao.deleteById(id)
    }

    override suspend fun setReminderEnabled(id: String, enabled: Boolean) {
        reminderDao.setEnabled(id, enabled)
    }

    override suspend fun markOccurrenceCompleted(id: String, occurrenceTimeMillis: Long) {
        reminderDao.markCompleted(id, occurrenceTimeMillis)
    }

    override suspend fun advanceRecurringOccurrence(id: String, nextTimeMillis: Long) {
        reminderDao.updateTimeMillis(id, nextTimeMillis)
    }

    private fun ReminderEntity.toDomain() = ReminderItem(
        id = id,
        title = title,
        timeMillis = timeMillis,
        startAt = startAt,
        language = language,
        repeat = RepeatMode.fromStorage(repeat),
        enabled = enabled,
        description = description,
        completedOccurrenceAt = completedOccurrenceAt,
        hiddenFromHome = hiddenFromHome
    )

    private fun ReminderItem.toEntity() = ReminderEntity(
        id = id,
        title = title,
        timeMillis = timeMillis,
        startAt = startAt,
        language = language,
        repeat = repeat.storageValue,
        enabled = enabled,
        description = description,
        completedOccurrenceAt = completedOccurrenceAt,
        hiddenFromHome = hiddenFromHome
    )
}

@Singleton
class AutomationRepositoryImpl @Inject constructor(
    private val automationDao: AutomationDao
) : AutomationRepository {

    override fun observeAutomations(): Flow<List<AutomationItem>> =
        automationDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllAutomations(): List<AutomationItem> =
        automationDao.getAll().map { it.toDomain() }

    override suspend fun getAutomationById(id: String): AutomationItem? =
        automationDao.getById(id)?.toDomain()

    override suspend fun saveAutomation(item: AutomationItem) {
        val existing = automationDao.getById(item.id)
        val normalized = item.copy(
            startAt = existing?.startAt ?: item.startAt.takeIf { it > 0L } ?: System.currentTimeMillis()
        )
        automationDao.upsert(normalized.toEntity())
    }

    override suspend fun deleteAutomation(id: String) {
        automationDao.deleteById(id)
    }

    override suspend fun setAutomationEnabled(id: String, enabled: Boolean) {
        automationDao.setEnabled(id, enabled)
    }

    private fun AutomationEntity.toDomain() = AutomationItem(
        id = id,
        startAt = startAt,
        type = AutomationType.fromStorage(type),
        category = AutomationCategory.fromStorage(category),
        title = title,
        subtitle = subtitle,
        mealTiming = mealTiming,
        city = city,
        hour = hour.coerceIn(0, 23),
        minute = minute.coerceIn(0, 59),
        days = daysCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 0..6 }.distinct(),
        language = language,
        enabled = enabled
    )

    private fun AutomationItem.toEntity() = AutomationEntity(
        id = id,
        startAt = startAt,
        type = type.storageValue,
        category = category.storageValue,
        title = title,
        subtitle = subtitle,
        mealTiming = mealTiming,
        city = city,
        hour = hour.coerceIn(0, 23),
        minute = minute.coerceIn(0, 59),
        daysCsv = days.filter { it in 0..6 }.distinct().joinToString(","),
        language = language,
        enabled = enabled
    )
}

@Singleton
class TodoRepositoryImpl @Inject constructor(
    private val todoDao: TodoDao
) : TodoRepository {

    override fun observeTodos(): Flow<List<TodoItem>> =
        todoDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllTodos(): List<TodoItem> =
        todoDao.getAll().map { it.toDomain() }

    override suspend fun addTodo(title: String, dueAt: Long?, hasTime: Boolean): TodoItem {
        val entity = TodoEntity(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            completed = false,
            missed = false,
            createdAt = System.currentTimeMillis(),
            dueAt = dueAt,
            hasTime = hasTime
        )
        todoDao.upsert(entity)
        return entity.toDomain()
    }

    override suspend fun markCompleted(id: String) {
        todoDao.markCompleted(id)
    }

    override suspend fun markMissed(id: String) {
        val missedTime = System.currentTimeMillis() - 36L * 3_600L * 1_000L
        todoDao.markMissed(id, missedTime)
    }

    override suspend fun deleteTodo(id: String) {
        todoDao.deleteById(id)
    }

    private fun TodoEntity.toDomain() = TodoItem(
        id = id,
        title = title,
        completed = completed,
        missed = missed,
        createdAt = createdAt,
        dueAt = dueAt,
        hasTime = hasTime
    )
}

@Singleton
class DropbuyRepositoryImpl @Inject constructor(
    private val dropbuyDao: DropbuyDao,
    private val scraperService: ProductScraperService
) : DropbuyRepository {

    override fun observeProducts(): Flow<List<DropbuyProduct>> =
        dropbuyDao.observeAllWithHistory().map { list -> list.map { it.toDomain() } }

    override suspend fun getAllProducts(): List<DropbuyProduct> =
        dropbuyDao.getAllWithHistory().map { it.toDomain() }

    override suspend fun getProductById(id: String): DropbuyProduct? =
        dropbuyDao.getByIdWithHistory(id)?.toDomain()

    override suspend fun addProduct(product: DropbuyProduct) {
        dropbuyDao.upsertProduct(product.toEntity())
        if (product.priceHistory.isNotEmpty()) {
            dropbuyDao.insertPricePoints(
                product.priceHistory.map { point ->
                    DropbuyPricePointEntity(
                        productId = product.id,
                        price = point.price,
                        timestamp = point.timestamp,
                        currency = point.currency
                    )
                }
            )
        }
    }

    override suspend fun updateProduct(product: DropbuyProduct) {
        dropbuyDao.upsertProduct(product.toEntity())
    }

    override suspend fun deleteProduct(id: String) {
        dropbuyDao.deleteProductById(id)
    }

    override suspend fun extractProductMetadata(url: String): ExtractedProductMetadata {
        return scraperService.fetchProductMetadata(url)
    }

    override suspend fun checkAndRecordPrice(productId: String): PriceCheckResult {
        val existing = getProductById(productId)
            ?: return PriceCheckResult(
                product = DropbuyProduct(
                    id = productId,
                    url = "",
                    title = "",
                    targetPrice = "0",
                    createdAt = 0L
                ),
                priceDroppedToTarget = false,
                error = "Product not found"
            )

        val now = System.currentTimeMillis()
        return try {
            val metadata = scraperService.fetchProductMetadata(existing.url)
            val newPriceStr = metadata.currentPrice
            if (newPriceStr.isNullOrBlank()) {
                val updated = existing.copy(
                    lastCheckedAt = now,
                    totalChecks = existing.totalChecks + 1,
                    lastCheckError = "Could not detect current price from product page."
                )
                dropbuyDao.upsertProduct(updated.toEntity())
                PriceCheckResult(updated, false, error = updated.lastCheckError)
            } else {
                val point = DropbuyPricePointEntity(
                    productId = existing.id,
                    price = newPriceStr,
                    timestamp = now,
                    currency = metadata.currency
                )
                dropbuyDao.insertPricePoint(point)

                val numericNew = newPriceStr.toDoubleOrNull() ?: Double.MAX_VALUE
                val numericTarget = existing.targetPrice.toDoubleOrNull() ?: 0.0
                val hitTarget = numericNew <= numericTarget && !existing.alerted

                val updated = existing.copy(
                    currentPrice = newPriceStr,
                    imageUrl = existing.imageUrl ?: metadata.imageUrl,
                    lastCheckedAt = now,
                    totalChecks = existing.totalChecks + 1,
                    alerted = existing.alerted || hitTarget,
                    lastCheckError = null,
                    priceHistory = existing.priceHistory + DropbuyPricePoint(newPriceStr, now, metadata.currency)
                )
                dropbuyDao.upsertProduct(updated.toEntity())
                PriceCheckResult(updated, hitTarget, newPrice = newPriceStr)
            }
        } catch (e: Exception) {
            val updated = existing.copy(
                lastCheckedAt = now,
                totalChecks = existing.totalChecks + 1,
                lastCheckError = e.message ?: "Price check failed"
            )
            dropbuyDao.upsertProduct(updated.toEntity())
            PriceCheckResult(updated, false, error = updated.lastCheckError)
        }
    }

    private fun DropbuyProductWithHistory.toDomain() = DropbuyProduct(
        id = product.id,
        url = product.url,
        title = product.title,
        storeName = product.storeName,
        imageUrl = product.imageUrl,
        addedPrice = product.addedPrice,
        currentPrice = product.currentPrice,
        currency = product.currency,
        targetPrice = product.targetPrice,
        checkIntervalMinutes = product.checkIntervalMinutes,
        createdAt = product.createdAt,
        lastCheckedAt = product.lastCheckedAt,
        totalChecks = product.totalChecks,
        priceHistory = history
            .sortedBy { it.timestamp }
            .map { DropbuyPricePoint(it.price, it.timestamp, it.currency) },
        alerted = product.alerted,
        lastCheckError = product.lastCheckError
    )

    private fun DropbuyProduct.toEntity() = DropbuyProductEntity(
        id = id,
        url = url,
        title = title,
        storeName = storeName,
        imageUrl = imageUrl,
        addedPrice = addedPrice,
        currentPrice = currentPrice,
        currency = currency,
        targetPrice = targetPrice,
        checkIntervalMinutes = checkIntervalMinutes,
        createdAt = createdAt,
        lastCheckedAt = lastCheckedAt,
        totalChecks = totalChecks,
        alerted = alerted,
        lastCheckError = lastCheckError
    )
}

@Singleton
class WeatherRepositoryImpl @Inject constructor(
    private val preferencesDataStore: RemindoPreferencesDataStore,
    private val geocodingApi: OpenMeteoGeocodingApi,
    private val forecastApi: OpenMeteoForecastApi
) : WeatherRepository {

    override fun observeWeatherSettings(): Flow<WeatherSettings> = preferencesDataStore.weatherSettingsFlow

    override suspend fun getWeatherSettings(): WeatherSettings = preferencesDataStore.getWeatherSettings()

    override suspend fun saveWeatherSettings(settings: WeatherSettings) {
        preferencesDataStore.saveWeatherSettings(settings)
    }

    override suspend fun fetchWeatherSnapshot(city: String): Result<WeatherSnapshot> = runCatching {
        val trimmed = city.trim().ifEmpty { "Bengaluru" }
        val geo = geocodingApi.searchCity(trimmed)
        val place = geo.results?.firstOrNull() ?: throw IllegalStateException("City not found.")
        val resolvedCity = place.name ?: trimmed
        val forecast = forecastApi.getForecast(
            latitude = place.latitude,
            longitude = place.longitude,
            current = "temperature_2m,weather_code",
            hourly = null,
            daily = "temperature_2m_max",
            forecastDays = 1
        )
        WeatherSnapshot(
            city = resolvedCity,
            temperatureC = forecast.current.temperature2m.roundToInt(),
            condition = titleCaseCondition(forecast.current.weatherCode)
        )
    }

    override suspend fun fetchDetailedWeather(city: String): Result<DetailedWeather> = runCatching {
        val trimmed = city.trim().ifEmpty { "Bengaluru" }
        val geo = geocodingApi.searchCity(trimmed)
        val place = geo.results?.firstOrNull() ?: throw IllegalStateException("City not found. Check the spelling.")
        val resolvedCity = place.name ?: trimmed
        val country = place.country ?: ""
        val forecast = forecastApi.getForecast(
            latitude = place.latitude,
            longitude = place.longitude,
            forecastDays = 2
        )
        val current = forecast.current
        val daily = forecast.daily

        val highC = (daily.temperature2mMax.firstOrNull() ?: current.temperature2m).roundToInt()
        val lowC = (daily.temperature2mMin.firstOrNull() ?: current.temperature2m).roundToInt()
        val rainChance = (daily.precipitationProbabilityMax.firstOrNull() ?: 0.0).roundToInt()
        val sunrise = daily.sunrise.firstOrNull()?.takeLast(5) ?: "--:--"
        val sunset = daily.sunset.firstOrNull()?.takeLast(5) ?: "--:--"
        val temperatureC = current.temperature2m.roundToInt()
        val feelsLikeC = current.apparentTemperature.roundToInt()
        val humidity = current.relativeHumidity2m.roundToInt()
        val windKmh = current.windSpeed10m.roundToInt()
        val condition = titleCaseCondition(current.weatherCode)

        val nowMinutes = current.time?.let { DateTimeUtils.toLocalMinutesKey(it) } ?: 0L
        val hourlyTimes = forecast.hourly?.time.orEmpty()
        val hourlyTemps = forecast.hourly?.temperature2m.orEmpty()
        val hourlyCodes = forecast.hourly?.weatherCode.orEmpty()

        val rawSlots = mutableListOf<Pair<Long, HourlyWeatherSlot>>()
        val pickedCodes = mutableListOf<Int>()

        for (i in hourlyTimes.indices) {
            val tStr = hourlyTimes[i]
            val tMin = DateTimeUtils.toLocalMinutesKey(tStr)
            if (nowMinutes > 0L && tMin < nowMinutes - 30L) continue
            if (pickedCodes.size >= 24) break

            val code = hourlyCodes.getOrNull(i) ?: current.weatherCode
            val hourNum = tStr.substringAfter("T", "12:00").substringBefore(":").toIntOrNull() ?: 12
            pickedCodes.add(code)
            rawSlots.add(
                tMin to HourlyWeatherSlot(
                    id = "h-$tStr",
                    timeLabel = DateTimeUtils.format12HourFromIso(tStr),
                    kind = HourlySlotKind.WEATHER,
                    weatherCode = code,
                    temperatureC = (hourlyTemps.getOrNull(i) ?: current.temperature2m).roundToInt(),
                    isNight = hourNum < 6 || hourNum >= 19
                )
            )
        }

        if (rawSlots.isNotEmpty()) {
            val minWindow = rawSlots.first().first
            val maxWindow = rawSlots.last().first
            for (sr in daily.sunrise) {
                val m = DateTimeUtils.toLocalMinutesKey(sr)
                if (m in minWindow..maxWindow) {
                    rawSlots.add(
                        m to HourlyWeatherSlot(
                            id = "sr-$sr",
                            timeLabel = DateTimeUtils.format12HourFromIso(sr),
                            kind = HourlySlotKind.SUNRISE,
                            weatherCode = 0
                        )
                    )
                }
            }
            for (ss in daily.sunset) {
                val m = DateTimeUtils.toLocalMinutesKey(ss)
                if (m in minWindow..maxWindow) {
                    rawSlots.add(
                        m to HourlyWeatherSlot(
                            id = "ss-$ss",
                            timeLabel = DateTimeUtils.format12HourFromIso(ss),
                            kind = HourlySlotKind.SUNSET,
                            weatherCode = 0
                        )
                    )
                }
            }
        }

        rawSlots.sortBy { it.first }
        val hourlySlots = rawSlots.map { it.second }
        val hourlySummary = buildHourlySummary(pickedCodes.ifEmpty { listOf(current.weatherCode) }, lowC)

        val spokenRainAdvice = if (rainChance >= 60) {
            "Rain is likely today. Carry an umbrella if you're going outside."
        } else {
            "No significant rain is expected today. You can go outside freely without an umbrella."
        }
        val spokenTempAdvice = when {
            highC >= 32 -> " It's going to be a hot day. Apply sunscreen before heading outside, avoid unnecessary exposure to strong sunlight, and today, drink at least 2 litres of water."
            highC <= 24 -> " It's going to be a cool day. Consider wearing a light jacket when you go outside. Avoid very cold water if it makes you uncomfortable."
            else -> ""
        }
        val spokenReport = "Here's your weather update for today. Today in $resolvedCity, the current temperature is $temperatureC degrees Celsius. The highest temperature today will be around $highC degrees, and the lowest will be $lowC degrees. $spokenRainAdvice$spokenTempAdvice The sun will rise at $sunrise and set at $sunset. That's your weather update, boss. Have a wonderful day!"

        DetailedWeather(
            city = resolvedCity,
            country = country,
            temperatureC = temperatureC,
            feelsLikeC = feelsLikeC,
            condition = condition,
            highC = highC,
            lowC = lowC,
            humidityPercent = humidity,
            windKmh = windKmh,
            rainChancePercent = rainChance,
            sunrise = sunrise,
            sunset = sunset,
            hourlySummary = hourlySummary,
            hourlySlots = hourlySlots,
            spokenReport = spokenReport
        )
    }

    override suspend fun buildWeatherReport(city: String, firstName: String): Result<String> = runCatching {
        val trimmed = city.trim().ifEmpty { throw IllegalArgumentException("Enter a city first.") }
        val geo = geocodingApi.searchCity(trimmed)
        val place = geo.results?.firstOrNull() ?: throw IllegalStateException("City not found. Check the spelling.")
        val resolvedCity = place.name ?: trimmed
        val forecast = forecastApi.getForecast(
            latitude = place.latitude,
            longitude = place.longitude,
            hourly = null,
            forecastDays = 1
        )
        val current = forecast.current
        val daily = forecast.daily
        val highC = (daily.temperature2mMax.firstOrNull() ?: current.temperature2m).toInt()
        val lowC = (daily.temperature2mMin.firstOrNull() ?: current.temperature2m).toInt()
        val rain = (daily.precipitationProbabilityMax.firstOrNull() ?: 0.0).toInt()
        val sunrise = DateTimeUtils.format12HourFromIso(daily.sunrise.firstOrNull().orEmpty())
        val sunset = DateTimeUtils.format12HourFromIso(daily.sunset.firstOrNull().orEmpty())
        val temp = current.temperature2m.toInt()

        val rainAdvice = if (rain >= 60) {
            "Rain is likely today. Carry an umbrella if you're going outside."
        } else {
            "No significant rain is expected today. You can go outside freely without an umbrella."
        }
        val temperatureAdvice = when {
            highC < 23 -> " Today’s weather is cool, wear a light jacket when you go outside and avoid cold water."
            highC in 24..30 -> " Today’s temperature is between 24 and 30 degrees Celsius. When you go outside take light sunscreen and today drink at least 2 L of water."
            highC in 32..35 -> " Today’s temperature is between 32 and 35 degrees Celsius. When you go outside do not forget sunscreen. Today drink at least 3 L of water."
            else -> ""
        }
        val namePart = firstName.trim().ifEmpty { "there" }
        "Here's your weather update for today. Today in $resolvedCity, the current temperature is $temp degrees Celsius. The highest temperature today will be around $highC degrees, and the lowest will be $lowC degrees. $rainAdvice$temperatureAdvice The sun will rise at $sunrise and set at $sunset}. That's your weather update, $namePart. Have a wonderful day!"
            .replace("}.", ".")
    }

    private fun conditionText(code: Int): String = when {
        code == 0 -> "clear skies"
        code == 1 -> "mainly clear"
        code == 2 -> "partly cloudy"
        code == 3 -> "overcast"
        code == 45 || code == 48 -> "foggy"
        code in 51..67 -> "drizzle or rain"
        code in 71..77 -> "snowfall"
        code in 80..82 -> "rain showers"
        code in 95..99 -> "thunderstorms"
        else -> "variable conditions"
    }

    private fun titleCaseCondition(code: Int): String =
        conditionText(code).split(" ").joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

    private fun buildHourlySummary(codes: List<Int>, lowC: Int): String {
        val upcoming = codes.take(6)
        val lead = when {
            upcoming.any { it >= 95 } -> "Thunderstorms likely early."
            upcoming.any { it in 51..67 || it in 80..82 } -> "Rain showers likely early."
            upcoming.any { it in 71..77 } -> "Snowfall expected early."
            upcoming.any { it == 45 || it == 48 } -> "Foggy conditions expected."
            upcoming.any { it == 3 } -> "Mostly cloudy skies."
            upcoming.any { it == 1 || it == 2 } -> "Partly cloudy skies."
            else -> "Clear skies expected."
        }
        return "$lead Low ${lowC}C."
    }
}

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val preferencesDataStore: RemindoPreferencesDataStore
) : SettingsRepository {
    override fun observeProfileImagePath(): Flow<String?> = preferencesDataStore.profileImagePathFlow
    override suspend fun saveProfileImagePath(path: String?) = preferencesDataStore.saveProfileImagePath(path)
    override suspend fun getOrCreateInstallIdentity(): InstallIdentityInfo =
        preferencesDataStore.getOrCreateInstallIdentity(BuildConfig.VERSION_NAME)
}
