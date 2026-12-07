package com.upchiapas.ticketscan.features.scan.domain.usescases

import com.upchiapas.ticketscan.core.hardware.flash.domain.FlashController
import javax.inject.Inject

class SetFlashUseCase @Inject constructor() {
    operator fun invoke(flash: FlashController, enabled: Boolean): Result<Unit> =
        runCatching { flash.setEnabled(enabled) }
}
