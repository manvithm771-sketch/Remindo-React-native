package com.pixel.callreminderprototype

import com.google.gson.Gson
import com.pixel.callreminderprototype.data.local.dao.AccountDao
import com.pixel.callreminderprototype.data.local.dao.AutomationDao
import com.pixel.callreminderprototype.data.local.dao.DropbuyDao
import com.pixel.callreminderprototype.data.local.dao.ReminderDao
import com.pixel.callreminderprototype.data.local.dao.TodoDao
import com.pixel.callreminderprototype.data.local.entity.AutomationEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyPricePointEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyProductEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyProductWithHistory
import com.pixel.callreminderprototype.data.local.entity.ReminderEntity
import com.pixel.callreminderprototype.data.local.entity.TodoEntity
import com.pixel.callreminderprototype.data.local.entity.UserAccountEntity
import com.pixel.callreminderprototype.data.remote.api.ProductScraperService
import com.pixel.callreminderprototype.data.remote.api.RegistrationApiService
import com.pixel.callreminderprototype.data.repository.AccountRepositoryImpl
import com.pixel.callreminderprototype.data.repository.AutomationRepositoryImpl
import com.pixel.callreminderprototype.data.repository.DropbuyRepositoryImpl
import com.pixel.callreminderprototype.data.repository.ReminderRepositoryImpl
import com.pixel.callreminderprototype.data.repository.TodoRepositoryImpl
import com.pixel.callreminderprototype.domain.model.AutomationCategory
import com.pixel.callreminderprototype.domain.model.AutomationItem
import com.pixel.callreminderprototype.domain.model.AutomationType
import com.pixel.callreminderprototype.domain.model.DropbuyPricePoint
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.model.ReminderItem
import com.pixel.callreminderprototype.domain.model.RepeatMode
import com.pixel.callreminderprototype.domain.model.UserAccount
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.RequestBody
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class RepositoryWorkflowUnitTest {

    @Test
    fun accountRepository_normalizesEmailAndUpdatesProfile() = runTest {
        val dao = InMemoryAccountDao()
        val fakeRegApi = object : RegistrationApiService {
            override suspend fun submitRegistration(body: RequestBody): Response<Unit> =
                Response.success(Unit)
        }
        val repo = AccountRepositoryImpl(dao, fakeRegApi, Gson())

        val saved = repo.saveAccount(
            UserAccount(
                firstName = "  Meera ",
                phoneNumber = " 9876543210 ",
                email = "MEERA@GMAIL.COM ",
                city = " Mysuru ",
                createdAt = 5000L
            )
        )
        assertEquals("Meera", saved.firstName)
        assertEquals("meera@gmail.com", saved.email)
        assertEquals("Mysuru", saved.city)

        val updated = repo.updateProfile("Meera Nair", "MEERA.NAIR@GMAIL.COM")
        assertNotNull(updated)
        assertEquals("Meera Nair", updated?.firstName)
        assertEquals("meera.nair@gmail.com", updated?.email)
        assertEquals("9876543210", updated?.phoneNumber)
    }

    @Test
    fun reminderRepository_savesTogglesCompletesAndAdvancesRecurring() = runTest {
        val dao = InMemoryReminderDao()
        val repo = ReminderRepositoryImpl(dao)

        val item = ReminderItem(
            id = "rem-1",
            title = "Pay Electricity Bill",
            timeMillis = 10_000L,
            repeat = RepeatMode.DAILY,
            enabled = true,
            description = "Pay monthly electricity bill before 6 PM"
        )
        repo.saveReminder(item)
        assertEquals(1, repo.getAllReminders().size)

        repo.setReminderEnabled("rem-1", false)
        assertFalse(repo.getReminderById("rem-1")!!.enabled)

        repo.advanceRecurringOccurrence("rem-1", 96_400_000L)
        assertEquals(96_400_000L, repo.getReminderById("rem-1")!!.timeMillis)

        repo.markOccurrenceCompleted("rem-1", 96_400_000L)
        assertEquals(96_400_000L, repo.getReminderById("rem-1")!!.completedOccurrenceAt)

        repo.deleteReminder("rem-1")
        assertNull(repo.getReminderById("rem-1"))
    }

    @Test
    fun automationRepository_preservesMealTimingAndWeekdaysCsv() = runTest {
        val dao = InMemoryAutomationDao()
        val repo = AutomationRepositoryImpl(dao)

        val tablet = AutomationItem(
            id = "tab-1",
            startAt = 100L,
            type = AutomationType.REMINDER,
            category = AutomationCategory.TABLETS,
            title = "Vitamin D",
            mealTiming = "After Breakfast",
            hour = 9,
            minute = 15,
            days = listOf(1, 3, 5),
            enabled = true
        )
        repo.saveAutomation(tablet)
        val loaded = repo.getAutomationById("tab-1")!!
        assertEquals(AutomationCategory.TABLETS, loaded.category)
        assertEquals("After Breakfast", loaded.mealTiming)
        assertEquals(listOf(1, 3, 5), loaded.days)

        repo.setAutomationEnabled("tab-1", false)
        assertFalse(repo.getAutomationById("tab-1")!!.enabled)
    }

    @Test
    fun todoRepository_marksCompletedAndMissedWith36HourShift() = runTest {
        val dao = InMemoryTodoDao()
        val repo = TodoRepositoryImpl(dao)

        val added = repo.addTodo("Submit tax papers", dueAt = 500_000_000L, hasTime = false)
        assertFalse(added.completed)
        assertFalse(added.missed)

        repo.markCompleted(added.id)
        assertTrue(repo.getAllTodos().first().completed)

        val second = repo.addTodo("Missed call back", dueAt = 500_000_000L, hasTime = false)
        val before = System.currentTimeMillis()
        repo.markMissed(second.id)
        val missedItem = repo.getAllTodos().first { it.id == second.id }
        assertTrue(missedItem.missed)
        assertFalse(missedItem.completed)
        // Original TodoStore.markMissed shifts timestamp backward by 36 hours
        assertTrue(missedItem.createdAt < before - 35 * 3600_000L)
    }

    @Test
    fun dropbuyRepository_storesProductAndCascadesDeleteOnPricePoints() = runTest {
        val dao = InMemoryDropbuyDao()
        val repo = DropbuyRepositoryImpl(dao, ProductScraperService(OkHttpClient()))

        val product = DropbuyProduct(
            id = "db-1",
            url = "https://www.amazon.in/dp/B09XS7JWHH",
            title = "Sony Headphones",
            storeName = "Amazon",
            addedPrice = "25000",
            currentPrice = "25000",
            currency = "INR",
            targetPrice = "22000",
            checkIntervalMinutes = 30,
            createdAt = 1_000L,
            priceHistory = listOf(DropbuyPricePoint("25000", 1_000L, "INR"))
        )
        repo.addProduct(product)
        val loaded = repo.getProductById("db-1")
        assertNotNull(loaded)
        assertEquals(1, loaded?.priceHistory?.size)

        repo.deleteProduct("db-1")
        assertNull(repo.getProductById("db-1"))
        assertEquals(0, dao.pointCount())
    }
}

class InMemoryAccountDao : AccountDao {
    private val state = MutableStateFlow<UserAccountEntity?>(null)
    override fun observeAccount(): Flow<UserAccountEntity?> = state
    override suspend fun getAccount(): UserAccountEntity? = state.value
    override suspend fun upsert(entity: UserAccountEntity) {
        state.value = entity
    }
}

class InMemoryReminderDao : ReminderDao {
    private val state = MutableStateFlow<List<ReminderEntity>>(emptyList())
    override fun observeAll(): Flow<List<ReminderEntity>> = state
    override suspend fun getAll(): List<ReminderEntity> = state.value
    override suspend fun getById(id: String): ReminderEntity? = state.value.firstOrNull { it.id == id }
    override suspend fun upsert(entity: ReminderEntity) {
        state.value = state.value.filterNot { it.id == entity.id } + entity
    }
    override suspend fun insertAllIgnore(entities: List<ReminderEntity>) {
        val existing = state.value.map { it.id }.toSet()
        state.value = state.value + entities.filter { it.id !in existing }
    }
    override suspend fun deleteById(id: String) {
        state.value = state.value.filterNot { it.id == id }
    }
    override suspend fun setEnabled(id: String, enabled: Boolean) {
        state.value = state.value.map { if (it.id == id) it.copy(enabled = enabled) else it }
    }
    override suspend fun markCompleted(id: String, occurrenceMillis: Long) {
        state.value = state.value.map { if (it.id == id) it.copy(completedOccurrenceAt = occurrenceMillis) else it }
    }
    override suspend fun updateTimeMillis(id: String, nextTimeMillis: Long) {
        state.value = state.value.map { if (it.id == id) it.copy(timeMillis = nextTimeMillis) else it }
    }
}

class InMemoryAutomationDao : AutomationDao {
    private val state = MutableStateFlow<List<AutomationEntity>>(emptyList())
    override fun observeAll(): Flow<List<AutomationEntity>> = state
    override suspend fun getAll(): List<AutomationEntity> = state.value
    override suspend fun getById(id: String): AutomationEntity? = state.value.firstOrNull { it.id == id }
    override suspend fun upsert(entity: AutomationEntity) {
        state.value = state.value.filterNot { it.id == entity.id } + entity
    }
    override suspend fun insertAllIgnore(entities: List<AutomationEntity>) {
        val existing = state.value.map { it.id }.toSet()
        state.value = state.value + entities.filter { it.id !in existing }
    }
    override suspend fun deleteById(id: String) {
        state.value = state.value.filterNot { it.id == id }
    }
    override suspend fun setEnabled(id: String, enabled: Boolean) {
        state.value = state.value.map { if (it.id == id) it.copy(enabled = enabled) else it }
    }
}

class InMemoryTodoDao : TodoDao {
    private val state = MutableStateFlow<List<TodoEntity>>(emptyList())
    override fun observeAll(): Flow<List<TodoEntity>> = state
    override suspend fun getAll(): List<TodoEntity> = state.value
    override suspend fun upsert(entity: TodoEntity) {
        state.value = state.value.filterNot { it.id == entity.id } + entity
    }
    override suspend fun insertAllIgnore(entities: List<TodoEntity>) {
        val existing = state.value.map { it.id }.toSet()
        state.value = state.value + entities.filter { it.id !in existing }
    }
    override suspend fun markCompleted(id: String) {
        state.value = state.value.map { if (it.id == id) it.copy(completed = true) else it }
    }
    override suspend fun markMissed(id: String, missedTime: Long) {
        state.value = state.value.map {
            if (it.id == id) it.copy(completed = false, missed = true, createdAt = missedTime, dueAt = if (it.dueAt != null) missedTime else null)
            else it
        }
    }
    override suspend fun deleteById(id: String) {
        state.value = state.value.filterNot { it.id == id }
    }
}

class InMemoryDropbuyDao : DropbuyDao {
    private val products = MutableStateFlow<List<DropbuyProductEntity>>(emptyList())
    private val points = MutableStateFlow<List<DropbuyPricePointEntity>>(emptyList())

    fun pointCount(): Int = points.value.size

    override fun observeAllWithHistory(): Flow<List<DropbuyProductWithHistory>> =
        products.map { list ->
            list.map { p -> DropbuyProductWithHistory(p, points.value.filter { it.productId == p.id }) }
        }

    override suspend fun getAllWithHistory(): List<DropbuyProductWithHistory> =
        products.value.map { p -> DropbuyProductWithHistory(p, points.value.filter { it.productId == p.id }) }

    override suspend fun getByIdWithHistory(id: String): DropbuyProductWithHistory? {
        val p = products.value.firstOrNull { it.id == id } ?: return null
        return DropbuyProductWithHistory(p, points.value.filter { it.productId == id })
    }

    override suspend fun upsertProduct(product: DropbuyProductEntity) {
        products.value = products.value.filterNot { it.id == product.id } + product
    }

    override suspend fun insertProductsIgnore(products: List<DropbuyProductEntity>) {
        val existing = this.products.value.map { it.id }.toSet()
        this.products.value = this.products.value + products.filter { it.id !in existing }
    }

    override suspend fun insertPricePoint(point: DropbuyPricePointEntity) {
        points.value = points.value + point
    }

    override suspend fun insertPricePoints(points: List<DropbuyPricePointEntity>) {
        this.points.value = this.points.value + points
    }

    override suspend fun deleteProductById(id: String) {
        products.value = products.value.filterNot { it.id == id }
        points.value = points.value.filterNot { it.productId == id }
    }
}
