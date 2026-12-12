package com.pixel.callreminderprototype.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.pixel.callreminderprototype.data.local.dao.AccountDao
import com.pixel.callreminderprototype.data.local.dao.AutomationDao
import com.pixel.callreminderprototype.data.local.dao.DropbuyDao
import com.pixel.callreminderprototype.data.local.dao.ReminderDao
import com.pixel.callreminderprototype.data.local.dao.TodoDao
import com.pixel.callreminderprototype.data.local.entity.AutomationEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyPricePointEntity
import com.pixel.callreminderprototype.data.local.entity.DropbuyProductEntity
import com.pixel.callreminderprototype.data.local.entity.ReminderEntity
import com.pixel.callreminderprototype.data.local.entity.TodoEntity
import com.pixel.callreminderprototype.data.local.entity.UserAccountEntity

@Database(
    entities = [
        UserAccountEntity::class,
        ReminderEntity::class,
        AutomationEntity::class,
        TodoEntity::class,
        DropbuyProductEntity::class,
        DropbuyPricePointEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class RemindoDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun reminderDao(): ReminderDao
    abstract fun automationDao(): AutomationDao
    abstract fun todoDao(): TodoDao
    abstract fun dropbuyDao(): DropbuyDao

    companion object {
        const val DATABASE_NAME = "remindo_native.db"

        /**
         * Explicit forward-migration anchor so schema upgrades never use
         * fallbackToDestructiveMigration and never wipe user data.
         */
        val ALL_MIGRATIONS: Array<Migration> = arrayOf(
            // Example placeholder migration anchor when schema advances from 1 -> 2:
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    // Reserved non-destructive migration slot
                }
            }
        )
    }
}
