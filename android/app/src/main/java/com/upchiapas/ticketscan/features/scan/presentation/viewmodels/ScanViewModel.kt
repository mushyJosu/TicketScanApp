package com.upchiapas.ticketscan.features.scan.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.upchiapas.ticketscan.core.common.AppException
import com.upchiapas.ticketscan.core.hardware.camera.domain.TicketCapture
import com.upchiapas.ticketscan.core.hardware.flash.domain.FlashController
import com.upchiapas.ticketscan.features.scan.domain.entities.ParsedReceipt
import com.upchiapas.ticketscan.features.scan.domain.usescases.GiveScanFeedbackUseCase
import com.upchiapas.ticketscan.features.scan.domain.usescases.ScanReceiptUseCase
import com.upchiapas.ticketscan.features.scan.domain.usescases.SetFlashUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScanError(val title: String, val message: String)

data class ScanUiState(
    val busy: Boolean = false,
    val error: ScanError? = null,
    val receipt: ParsedReceipt? = null,
)

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val scanReceipt: ScanReceiptUseCase,
    private val giveFeedback: GiveScanFeedbackUseCase,
    private val setFlash: SetFlashUseCase,
) : ViewModel() {
    private val mutableState = MutableStateFlow(ScanUiState())
    val state = mutableState.asStateFlow()

    fun capture(camera: TicketCapture) {
        if (state.value.busy) return
        mutableState.value = ScanUiState(busy = true)
        viewModelScope.launch {
            try {
                val result = scanReceipt(camera)
                val error = result.exceptionOrNull()?.let { cause ->
                    val title = when (cause) {
                        AppException.ReceiptCaptureFailed -> "No se pudo tomar la foto"
                        AppException.ReceiptNoText -> "No encontramos texto"
                        AppException.InvalidReceipt -> "No encontramos el total"
                        else -> "No se pudo procesar la foto"
                    }
                    ScanError(title, cause.message ?: AppException.ReceiptUnreadable.message.orEmpty())
                }
                mutableState.update { it.copy(receipt = result.getOrNull(), error = error) }
                giveFeedback(result.isSuccess)
            } finally {
                mutableState.update { it.copy(busy = false) }
            }
        }
    }

    fun toggleFlash(flash: FlashController, enabled: Boolean): Boolean =
        setFlash(flash, enabled).isSuccess

    fun clearError() {
        mutableState.update { it.copy(error = null) }
    }
}
