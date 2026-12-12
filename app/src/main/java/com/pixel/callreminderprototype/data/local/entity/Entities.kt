package com.pixel.callreminderprototype.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "user_account")
data class UserAccountEntity(
    @PrimaryKey val id: Int = 1,
    val firstName: String,
    val phoneNumber: String,
    val email: String,
    val city: String,
    val createdAt: Long
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String,
    val title: String,
    val timeMillis: Long,
    val startAt: Long,
    val language: String,
    val repeat: String,
    val enabled: Boolean,
    val description: String,
    val completedOccurrenceAt: Long?,
    val hiddenFromHome: Boolean
)

@Entity(tableName = "automations")
data class AutomationEntity(
    @PrimaryKey val id: String,
    val startAt: Long,
    val type: String,
    val category: String,
    val title: String,
    val subtitle: String,
    val mealTiming: String,
    val city: String,
    val hour: Int,
    val minute: Int,
    val daysCsv: String,
    val language: String,
    val enabled: Boolean
)

@Entity(tableName = "todos")
data class TodoEntity(
    @PrimaryKey val id: String,
    val title: String,
    val completed: Boolean,
    val missed: Boolean,
    val createdAt: Long,
    val dueAt: Long?,
    val hasTime: Boolean
)

@Entity(tableName = "dropbuy_products")
data class DropbuyProductEntity(
    @PrimaryKey val id: String,
    val url: String,
    val title: String,
    val storeName: String?,
    val imageUrl: String?,
    val addedPrice: String?,
    val currentPrice: String?,
    val currency: String,
    val targetPrice: String,
    val checkIntervalMinutes: Int,
    val createdAt: Long,
    val lastCheckedAt: Long?,
    val totalChecks: Int,
    val alerted: Boolean,
    val lastCheckError: String?
)

@Entity(
    tableName = "dropbuy_price_points",
    foreignKeys = [
        ForeignKey(
            entity = DropbuyProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["productId"])]
)
data class DropbuyPricePointEntity(
    @PrimaryKey(autoGenerate = true) val rowId: Long = 0,
    val productId: String,
    val price: String,
    val timestamp: Long,
    val currency: String
)

data class DropbuyProductWithHistory(
    @Embedded val product: DropbuyProductEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "productId"
    )
    val history: List<DropbuyPricePointEntity>
)
