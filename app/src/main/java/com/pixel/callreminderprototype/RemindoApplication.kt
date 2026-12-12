package com.pixel.callreminderprototype

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.pixel.callreminderprototype.core.platform.AlarmScheduler
import com.pixel.callreminderprototype.core.platform.NotificationHelper
import com.pixel.callreminderprototype.core.platform.PermissionChecker
import com.pixel.callreminderprototype.data.local.migration.LegacyDataMigrator
import com.pixel.callreminderprototype.data.worker.DropbuyWorkScheduler
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.DropbuyRepository
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class RemindoApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var legacyDataMigrator: LegacyDataMigrator
    @Inject lateinit var notificationHelper: NotificationHelper
    @Inject lateinit var permissionChecker: PermissionChecker
    @Inject lateinit var alarmScheduler: AlarmScheduler
    @Inject lateinit var reminderRepository: ReminderRepository
    @Inject lateinit var automationRepository: AutomationRepository
    @Inject lateinit var todoRepository: TodoRepository
    @Inject lateinit var dropbuyRepository: DropbuyRepository
    @Inject lateinit var dropbuyWorkScheduler: DropbuyWorkScheduler

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        notificationHelper.ensureChannels()
        permissionChecker.ensureCallingAccountRegistered()

        appScope.launch {
            legacyDataMigrator.migrateIfNeeded()
            reminderRepository.getAllReminders()
                .filter { it.enabled }
                .forEach { alarmScheduler.scheduleReminder(it) }
            automationRepository.getAllAutomations()
                .filter { it.enabled }
                .forEach { alarmScheduler.scheduleAutomation(it) }
            todoRepository.getAllTodos()
                .filter { it.hasTime && !it.completed && !it.missed }
                .forEach { alarmScheduler.scheduleTodo(it) }

            val products = dropbuyRepository.getAllProducts()
            if (products.isNotEmpty()) {
                val minInterval = products.minOfOrNull { it.checkIntervalMinutes } ?: 30
                dropbuyWorkScheduler.ensurePeriodicPriceChecks(minInterval)
            }
        }
    }
}
