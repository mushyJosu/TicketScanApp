package com.upchiapas.ticketscan.features.scan.domain.usescases

import com.upchiapas.ticketscan.features.scan.domain.repositories.ScanRepository
import javax.inject.Inject

class GiveScanFeedbackUseCase @Inject constructor(private val repository: ScanRepository) {
    operator fun invoke(success: Boolean) = repository.acknowledge(success)
}
