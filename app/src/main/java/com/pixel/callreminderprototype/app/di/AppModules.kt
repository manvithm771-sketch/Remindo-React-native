package com.pixel.callreminderprototype.app.di

import android.content.Context
import androidx.room.Room
import androidx.work.WorkManager
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.pixel.callreminderprototype.data.local.dao.AccountDao
import com.pixel.callreminderprototype.data.local.dao.AutomationDao
import com.pixel.callreminderprototype.data.local.dao.DropbuyDao
import com.pixel.callreminderprototype.data.local.dao.ReminderDao
import com.pixel.callreminderprototype.data.local.dao.TodoDao
import com.pixel.callreminderprototype.data.local.db.RemindoDatabase
import com.pixel.callreminderprototype.data.remote.api.OpenMeteoForecastApi
import com.pixel.callreminderprototype.data.remote.api.OpenMeteoGeocodingApi
import com.pixel.callreminderprototype.data.remote.api.RegistrationApiService
import com.pixel.callreminderprototype.data.repository.AccountRepositoryImpl
import com.pixel.callreminderprototype.data.repository.AutomationRepositoryImpl
import com.pixel.callreminderprototype.data.repository.DropbuyRepositoryImpl
import com.pixel.callreminderprototype.data.repository.ReminderRepositoryImpl
import com.pixel.callreminderprototype.data.repository.SettingsRepositoryImpl
import com.pixel.callreminderprototype.data.repository.TodoRepositoryImpl
import com.pixel.callreminderprototype.data.repository.WeatherRepositoryImpl
import com.pixel.callreminderprototype.domain.repository.AccountRepository
import com.pixel.callreminderprototype.domain.repository.AutomationRepository
import com.pixel.callreminderprototype.domain.repository.DropbuyRepository
import com.pixel.callreminderprototype.domain.repository.ReminderRepository
import com.pixel.callreminderprototype.domain.repository.SettingsRepository
import com.pixel.callreminderprototype.domain.repository.TodoRepository
import com.pixel.callreminderprototype.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideRemindoDatabase(@ApplicationContext context: Context): RemindoDatabase {
        return Room.databaseBuilder(
            context,
            RemindoDatabase::class.java,
            RemindoDatabase.DATABASE_NAME
        )
            .addMigrations(*RemindoDatabase.ALL_MIGRATIONS)
            .build()
    }

    @Provides
    fun provideAccountDao(db: RemindoDatabase): AccountDao = db.accountDao()

    @Provides
    fun provideReminderDao(db: RemindoDatabase): ReminderDao = db.reminderDao()

    @Provides
    fun provideAutomationDao(db: RemindoDatabase): AutomationDao = db.automationDao()

    @Provides
    fun provideTodoDao(db: RemindoDatabase): TodoDao = db.todoDao()

    @Provides
    fun provideDropbuyDao(db: RemindoDatabase): DropbuyDao = db.dropbuyDao()

    @Provides
    @Singleton
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager =
        WorkManager.getInstance(context)
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideOpenMeteoGeocodingApi(client: OkHttpClient, gson: Gson): OpenMeteoGeocodingApi {
        return Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(OpenMeteoGeocodingApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOpenMeteoForecastApi(client: OkHttpClient, gson: Gson): OpenMeteoForecastApi {
        return Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(OpenMeteoForecastApi::class.java)
    }

    @Provides
    @Singleton
    fun provideRegistrationApiService(client: OkHttpClient, gson: Gson): RegistrationApiService {
        return Retrofit.Builder()
            .baseUrl("https://script.google.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
            .create(RegistrationApiService::class.java)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAccountRepository(impl: AccountRepositoryImpl): AccountRepository

    @Binds
    @Singleton
    abstract fun bindReminderRepository(impl: ReminderRepositoryImpl): ReminderRepository

    @Binds
    @Singleton
    abstract fun bindAutomationRepository(impl: AutomationRepositoryImpl): AutomationRepository

    @Binds
    @Singleton
    abstract fun bindTodoRepository(impl: TodoRepositoryImpl): TodoRepository

    @Binds
    @Singleton
    abstract fun bindDropbuyRepository(impl: DropbuyRepositoryImpl): DropbuyRepository

    @Binds
    @Singleton
    abstract fun bindWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository
}
