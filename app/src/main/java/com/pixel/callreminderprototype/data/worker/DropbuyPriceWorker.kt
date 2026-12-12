package com.pixel.callreminderprototype.data.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.pixel.callreminderprototype.core.platform.NotificationHelper
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.domain.repository.DropbuyRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@HiltWorker
class DropbuyPriceWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val dropbuyRepository: DropbuyRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val singleProductId = inputData.getString(KEY_PRODUCT_ID)
        val targets = if (!singleProductId.isNullOrBlank()) {
            listOfNotNull(dropbuyRepository.getProductById(singleProductId))
        } else {
            dropbuyRepository.getAllProducts()
        }

        if (targets.isEmpty()) return Result.success()

        val now = System.currentTimeMillis()
        for (product in targets) {
            if (singleProductId == null) {
                val intervalMs = (product.checkIntervalMinutes.coerceAtLeast(15)) * 60_000L
                val lastCheck = product.lastCheckedAt ?: 0L
                if (now - lastCheck < intervalMs) continue
            }
            val result = dropbuyRepository.checkAndRecordPrice(product.id)
            if (result.priceDroppedToTarget && result.newPrice != null) {
                notificationHelper.showDropbuyTargetNotification(
                    productId = result.product.id,
                    title = result.product.title,
                    currentPrice = result.newPrice,
                    currencySymbol = DateTimeUtils.currencySymbol(result.product.currency)
                )
            }
        }
        return Result.success()
    }

    companion object {
        const val KEY_PRODUCT_ID = "key_product_id"
        const val PERIODIC_WORK_NAME = "dropbuy_periodic_price_check"
    }
}

@Singleton
class DropbuyWorkScheduler @Inject constructor(
    private val workManager: WorkManager
) {
    fun ensurePeriodicPriceChecks(minIntervalMinutes: Int = 30) {
        val repeatInterval = minIntervalMinutes.coerceAtLeast(15).toLong()
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<DropbuyPriceWorker>(
            repeatInterval,
            TimeUnit.MINUTES
        )
            .setConstraints(constraints)
            .build()

        workManager.enqueueUniquePeriodicWork(
            DropbuyPriceWorker.PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    fun triggerImmediateCheck(productId: String? = null) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val data = if (productId != null) {
            workDataOf(DropbuyPriceWorker.KEY_PRODUCT_ID to productId)
        } else {
            workDataOf()
        }
        val request = OneTimeWorkRequestBuilder<DropbuyPriceWorker>()
            .setConstraints(constraints)
            .setInputData(data)
            .build()

        workManager.enqueueUniqueWork(
            "dropbuy_immediate_${productId ?: "all"}",
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
