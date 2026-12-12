package com.pixel.callreminderprototype.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.pixel.callreminderprototype.data.local.entity.AutomationEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyPricePointEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyProductEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyProductWithHistory
import com.pixel.callreminderprototype.data.local.entity.ReminderEntity
import com.pixel.callreminderprototype.data.local.entity.TodoEntity
import com.pixel.callreminderprototype.data.local.entity.UserAccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM user_account WHERE id = 1 LIMIT 1")
    fun observeAccount(): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_account WHERE id = 1 LIMIT 1")
    suspend fun getAccount(): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: UserAccountEntity)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY timeMillis ASC")
    fun observeAll(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders ORDER BY timeMillis ASC")
    suspend fun getAll(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: ReminderEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(entities: List<ReminderEntity>)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE reminders SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)

    @Query("UPDATE reminders SET completedOccurrenceAt = :occurrenceMillis WHERE id = :id")
    suspend fun markCompleted(id: String, occurrenceMillis: Long)

    @Query("UPDATE reminders SET timeMillis = :nextTimeMillis WHERE id = :id")
    suspend fun updateTimeMillis(id: String, nextTimeMillis: Long)
}

@Dao
interface AutomationDao {
    @Query("SELECT * FROM automations ORDER BY hour ASC, minute ASC")
    fun observeAll(): Flow<List<AutomationEntity>>

    @Query("SELECT * FROM automations ORDER BY hour ASC, minute ASC")
    suspend fun getAll(): List<AutomationEntity>

    @Query("SELECT * FROM automations WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): AutomationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: AutomationEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(entities: List<AutomationEntity>)

    @Query("DELETE FROM automations WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE automations SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)
}

@Dao
interface TodoDao {
    @Query("SELECT * FROM todos ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<TodoEntity>>

    @Query("SELECT * FROM todos ORDER BY createdAt DESC")
    suspend fun getAll(): List<TodoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: TodoEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(entities: List<TodoEntity>)

    @Query("UPDATE todos SET completed = 1 WHERE id = :id")
    suspend fun markCompleted(id: String)

    @Query("UPDATE todos SET completed = 0, missed = 1, createdAt = :missedTime, dueAt = CASE WHEN dueAt IS NOT NULL THEN :missedTime ELSE NULL END WHERE id = :id")
    suspend fun markMissed(id: String, missedTime: Long)

    @Query("DELETE FROM todos WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface DropbuyDao {
    @Transaction
    @Query("SELECT * FROM dropbuy_products ORDER BY createdAt DESC")
    fun observeAllWithHistory(): Flow<List<DropbuyProductWithHistory>>

    @Transaction
    @Query("SELECT * FROM dropbuy_products ORDER BY createdAt DESC")
    suspend fun getAllWithHistory(): List<DropbuyProductWithHistory>

    @Transaction
    @Query("SELECT * FROM dropbuy_products WHERE id = :id LIMIT 1")
    suspend fun getByIdWithHistory(id: String): DropbuyProductWithHistory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: DropbuyProductEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProductsIgnore(products: List<DropbuyProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPricePoint(point: DropbuyPricePointEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPricePoints(points: List<DropbuyPricePointEntity>)

    @Query("DELETE FROM dropbuy_products WHERE id = :id")
    suspend fun deleteProductById(id: String)
}
