package com.pixel.callreminderprototype.domain.repository

import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.DetailedWeather
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.model.InstallIdentityInfo
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.TodoItem
import com.pixel.callreminderprototype.domain.model.UserAccount
import com.pixel.callreminderprototype.domain.model.WeatherSettings
import com.pixel.callreminderprototype.domain.model.WeatherSnapshot
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    fun observeAccount(): Flow<UserAccount?>
    suspend fun getAccount(): UserAccount?
    suspend fun saveAccount(account: UserAccount): UserAccount
    suspend fun updateProfile(firstName: String, email: String): UserAccount?
    fun submitRegistrationCopyInBackground(account: UserAccount)
}

interface ReminderRepository {
    fun observeReminders(): Flow<List<ReminderItem>>
    suspend fun getAllReminders(): List<ReminderItem>
    suspend fun getReminderById(id: String): ReminderItem?
    suspend fun saveReminder(item: ReminderItem)
    suspend fun deleteReminder(id: String)
    suspend fun setReminderEnabled(id: String, enabled: Boolean)
    suspend fun markOccurrenceCompleted(id: String, occurrenceTimeMillis: Long)
    suspend fun advanceRecurringOccurrence(id: String, nextTimeMillis: Long)
}

interface AutomationRepository {
    fun observeAutomations(): Flow<List<AutomationItem>>
    suspend fun getAllAutomations(): List<AutomationItem>
    suspend fun getAutomationById(id: String): AutomationItem?
    suspend fun saveAutomation(item: AutomationItem)
    suspend fun deleteAutomation(id: String)
    suspend fun setAutomationEnabled(id: String, enabled: Boolean)
}

interface TodoRepository {
    fun observeTodos(): Flow<List<TodoItem>>
    suspend fun getAllTodos(): List<TodoItem>
    suspend fun addTodo(title: String, dueAt: Long?, hasTime: Boolean): TodoItem
    suspend fun markCompleted(id: String)
    suspend fun markMissed(id: String)
    suspend fun deleteTodo(id: String)
}

interface DropbuyRepository {
    fun observeProducts(): Flow<List<DropbuyProduct>>
    suspend fun getAllProducts(): List<DropbuyProduct>
    suspend fun getProductById(id: String): DropbuyProduct?
    suspend fun addProduct(product: DropbuyProduct)
    suspend fun updateProduct(product: DropbuyProduct)
    suspend fun deleteProduct(id: String)
    suspend fun extractProductMetadata(url: String): ExtractedProductMetadata
    suspend fun checkAndRecordPrice(productId: String): PriceCheckResult
}

data class ExtractedProductMetadata(
    val url: String,
    val title: String,
    val storeName: String,
    val imageUrl: String? = null,
    val currentPrice: String? = null,
    val currency: String = "INR"
)

data class PriceCheckResult(
    val product: DropbuyProduct,
    val priceDroppedToTarget: Boolean,
    val newPrice: String? = null,
    val error: String? = null
)

interface WeatherRepository {
    fun observeWeatherSettings(): Flow<WeatherSettings>
    suspend fun getWeatherSettings(): WeatherSettings
    suspend fun saveWeatherSettings(settings: WeatherSettings)
    suspend fun fetchWeatherSnapshot(city: String): Result<WeatherSnapshot>
    suspend fun fetchDetailedWeather(city: String): Result<DetailedWeather>
    suspend fun buildWeatherReport(city: String, firstName: String): Result<String>
}

interface SettingsRepository {
    fun observeProfileImagePath(): Flow<String?>
    suspend fun saveProfileImagePath(path: String?)
    suspend fun getOrCreateInstallIdentity(): InstallIdentityInfo
}
