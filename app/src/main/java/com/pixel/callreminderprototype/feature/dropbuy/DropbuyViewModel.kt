package com.pixel.callreminderprototype.feature.dropbuy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel.callreminderprototype.core.platform.NotificationHelper
import com.pixel.callreminderprototype.core.platform.SoundEffectsManager
import com.pixel.callreminderprototype.core.util.DateTimeUtils
import com.pixel.callreminderprototype.data.worker.DropbuyWorkScheduler
import com.pixel.callreminderprototype.domain.model.DropbuyPricePoint
import com.pixel.callreminderprototype.domain.model.DropbuyProduct
import com.pixel.callreminderprototype.domain.repository.DropbuyRepository
import com.pixel.callreminderprototype.domain.repository.ExtractedProductMetadata
import com.pixel.callreminderprototype.domain.usecase.OccurrenceCalculator
import com.pixel.callreminderprototype.domain.usecase.RemindoValidation
import com.pixel.callreminderprototype.domain.usecase.ValidationResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

data class DropbuyDraftState(
    val rawInput: String = "",
    val resolvedUrl: String = "",
    val title: String = "",
    val storeName: String = "",
    val imageUrl: String? = null,
    val currentPrice: String = "",
    val targetPrice: String = "",
    val currency: String = "INR",
    val checkIntervalMinutes: Int = 30,
    val isFetchingMetadata: Boolean = false,
    val metadataNotice: String? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class DropbuyViewModel @Inject constructor(
    private val dropbuyRepository: DropbuyRepository,
    private val dropbuyWorkScheduler: DropbuyWorkScheduler,
    private val notificationHelper: NotificationHelper,
    private val soundEffectsManager: SoundEffectsManager
) : ViewModel() {

    val products: StateFlow<List<DropbuyProduct>> = dropbuyRepository.observeProducts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    private val _draft = MutableStateFlow(DropbuyDraftState())
    val draft: StateFlow<DropbuyDraftState> = _draft.asStateFlow()

    private val _isCheckingNow = MutableStateFlow(false)
    val isCheckingNow: StateFlow<Boolean> = _isCheckingNow.asStateFlow()

    fun resetDraft() {
        _draft.value = DropbuyDraftState()
    }

    fun updateRawInput(value: String) {
        _draft.update { it.copy(rawInput = value, errorMessage = null) }
    }

    fun updateTitle(value: String) {
        _draft.update { it.copy(title = value, errorMessage = null) }
    }

    fun updateCurrentPrice(value: String) {
        _draft.update { it.copy(currentPrice = value, errorMessage = null) }
    }

    fun updateTargetPrice(value: String) {
        _draft.update { it.copy(targetPrice = value, errorMessage = null) }
    }

    fun updateInterval(minutes: Int) {
        _draft.update { it.copy(checkIntervalMinutes = minutes, errorMessage = null) }
        soundEffectsManager.vibrateTap()
    }

    fun extractFromLink() {
        val raw = _draft.value.rawInput.trim()
        val url = RemindoValidation.extractFirstHttpUrl(raw)
        if (url == null) {
            _draft.update {
                it.copy(errorMessage = "No valid product link found. Paste a URL or complete share text.")
            }
            return
        }

        viewModelScope.launch {
            _draft.update {
                it.copy(
                    isFetchingMetadata = true,
                    resolvedUrl = url,
                    storeName = OccurrenceCalculator.inferStoreName(url),
                    errorMessage = null,
                    metadataNotice = null
                )
            }
            val meta: ExtractedProductMetadata = dropbuyRepository.extractProductMetadata(url)
            _draft.update {
                it.copy(
                    isFetchingMetadata = false,
                    resolvedUrl = meta.url,
                    title = meta.title.ifBlank { OccurrenceCalculator.inferTitleFromUrl(url) },
                    storeName = meta.storeName,
                    imageUrl = meta.imageUrl,
                    currentPrice = meta.currentPrice.orEmpty(),
                    currency = meta.currency,
                    metadataNotice = if (meta.currentPrice == null) {
                        "Price could not be auto-read from this store. Enter the current price manually."
                    } else {
                        "Product details fetched."
                    }
                )
            }
            soundEffectsManager.vibrateTap()
        }
    }

    fun saveProduct(onSaved: () -> Unit) {
        val current = _draft.value
        val urlToUse = current.resolvedUrl.ifBlank {
            RemindoValidation.extractFirstHttpUrl(current.rawInput).orEmpty()
        }
        if (urlToUse.isBlank()) {
            _draft.update { it.copy(errorMessage = "Extract or paste a valid product link first.") }
            return
        }

        val validation = RemindoValidation.validateDropbuyDraft(
            title = current.title,
            currentPriceRaw = current.currentPrice,
            targetPriceRaw = current.targetPrice,
            intervalMinutes = current.checkIntervalMinutes
        )
        if (validation is ValidationResult.Invalid) {
            _draft.update { it.copy(errorMessage = validation.message) }
            return
        }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val cleanCurrent = current.currentPrice.replace(",", "").trim()
            val cleanTarget = current.targetPrice.replace(",", "").trim()
            val product = DropbuyProduct(
                id = UUID.randomUUID().toString(),
                url = urlToUse,
                title = current.title.trim(),
                storeName = current.storeName.ifBlank { OccurrenceCalculator.inferStoreName(urlToUse) },
                imageUrl = current.imageUrl,
                addedPrice = cleanCurrent,
                currentPrice = cleanCurrent,
                currency = current.currency.ifBlank { "INR" },
                targetPrice = cleanTarget,
                checkIntervalMinutes = current.checkIntervalMinutes,
                createdAt = now,
                lastCheckedAt = now,
                totalChecks = 0,
                priceHistory = listOf(DropbuyPricePoint(cleanCurrent, now, current.currency)),
                alerted = false
            )
            dropbuyRepository.addProduct(product)
            dropbuyWorkScheduler.ensurePeriodicPriceChecks(current.checkIntervalMinutes)
            soundEffectsManager.vibrateAddSuccess()
            resetDraft()
            onSaved()
        }
    }

    fun checkSingleProductNow(productId: String) {
        viewModelScope.launch {
            _isCheckingNow.value = true
            val result = dropbuyRepository.checkAndRecordPrice(productId)
            if (result.priceDroppedToTarget && result.newPrice != null) {
                notificationHelper.showDropbuyTargetNotification(
                    productId = result.product.id,
                    title = result.product.title,
                    currentPrice = result.newPrice,
                    currencySymbol = DateTimeUtils.currencySymbol(result.product.currency)
                )
            }
            _isCheckingNow.value = false
            soundEffectsManager.vibrateTap()
        }
    }

    fun checkAllNow() {
        dropbuyWorkScheduler.triggerImmediateCheck()
        soundEffectsManager.vibrateTap()
    }

    fun deleteProduct(productId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            dropbuyRepository.deleteProduct(productId)
            soundEffectsManager.vibrateTap()
            onDeleted()
        }
    }
}
