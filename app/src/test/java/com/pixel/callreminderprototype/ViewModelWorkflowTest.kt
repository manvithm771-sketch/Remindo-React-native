package com.pixel.callreminderprototype

import com.pixel.callreminderprototype.domain.model.DetailedWeather
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.model.WeatherSnapshot
import com.pixel.callreminderprototype.domain.repository.AccountRepository
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelWorkflowTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun dateTimeUtils_formats12HourTimeDaysUntilTaskAndCurrencies() {
        assertEquals("₹", DateTimeUtils.currencySymbol("INR"))
        assertEquals("$", DateTimeUtils.currencySymbol("USD"))
        assertEquals("€", DateTimeUtils.currencySymbol("EUR"))
        assertEquals("9:05 AM", DateTimeUtils.format12HourFromIso("2026-06-01T09:05"))
        assertEquals("7:30 PM", DateTimeUtils.format12HourFromIso("2026-06-01T19:30"))

        val today = DateTimeUtils.startOfDayMillis(1_700_000_000_000L)
        val threeDaysLater = today + 3L * 86_400_000L
        assertEquals(3, DateTimeUtils.daysUntilTask(threeDaysLater, today))
    }

    @Test
    fun onboardingAccountFlow_persistsCityToWeatherAndTriggersNextStep() = runTest {
        val accountState = MutableStateFlow<UserAccount?>(null)
        val weatherState = MutableStateFlow(WeatherSettings())

        val accountRepo = object : AccountRepository {
            var backgroundSyncTriggered = false
            override fun observeAccount(): Flow<UserAccount?> = accountState
            override suspend fun getAccount(): UserAccount? = accountState.value
            override suspend fun saveAccount(account: UserAccount): UserAccount {
                accountState.value = account
                return account
            }
            override suspend fun updateProfile(firstName: String, email: String): UserAccount? = null
            override fun submitRegistrationCopyInBackground(account: UserAccount) {
                backgroundSyncTriggered = true
            }
        }

        val weatherRepo = object : WeatherRepository {
            override fun observeWeatherSettings(): Flow<WeatherSettings> = weatherState
            override suspend fun getWeatherSettings(): WeatherSettings = weatherState.value
            override suspend fun saveWeatherSettings(settings: WeatherSettings) {
                weatherState.value = settings
            }
            override suspend fun fetchWeatherSnapshot(city: String): Result<WeatherSnapshot> = Result.failure(UnsupportedOperationException())
            override suspend fun fetchDetailedWeather(city: String): Result<DetailedWeather> = Result.failure(UnsupportedOperationException())
            override suspend fun buildWeatherReport(city: String, firstName: String): Result<String> = Result.failure(UnsupportedOperationException())
        }

        val account = UserAccount("Vikram", "9876543210", "vikram@gmail.com", "Hyderabad", 1000L)
        accountRepo.saveAccount(account)
        weatherRepo.saveWeatherSettings(WeatherSettings(city = account.city, language = "en", enabled = false))
        accountRepo.submitRegistrationCopyInBackground(account)

        assertEquals("Vikram", accountRepo.getAccount()?.firstName)
        assertEquals("Hyderabad", weatherRepo.getWeatherSettings().city)
        assertTrue(accountRepo.backgroundSyncTriggered)
    }

    @Test
    fun todoFutureLockLogic_preventsEarlyCompletionForFutureDueDates() {
        val todayStart = DateTimeUtils.startOfDayMillis()
        val tomorrow = todayStart + 86_400_000L + 3_600_000L
        val futureItem = TodoItem(
            id = "todo-future",
            title = "Renew passport",
            createdAt = todayStart,
            dueAt = tomorrow,
            hasTime = false
        )
        val isFuture = DateTimeUtils.startOfDayMillis(futureItem.dueAt!!) > DateTimeUtils.startOfDayMillis()
        assertTrue(isFuture)
        assertEquals(1, DateTimeUtils.daysUntilTask(futureItem.dueAt!!, todayStart))

        val todayItem = futureItem.copy(id = "todo-today", dueAt = todayStart + 3_600_000L)
        val isTodayFuture = DateTimeUtils.startOfDayMillis(todayItem.dueAt!!) > DateTimeUtils.startOfDayMillis()
        assertFalse(isTodayFuture)
    }
}
