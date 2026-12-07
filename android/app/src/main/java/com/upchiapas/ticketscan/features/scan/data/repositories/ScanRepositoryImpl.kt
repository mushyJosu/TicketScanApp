package com.upchiapas.ticketscan.features.scan.data.repositories

import com.upchiapas.ticketscan.core.hardware.camera.domain.TicketCapture
import com.upchiapas.ticketscan.features.scan.data.datasources.local.ScanLocalDataSource
import com.upchiapas.ticketscan.features.scan.domain.repositories.ScanRepository
import javax.inject.Inject

class ScanRepositoryImpl @Inject constructor(private val local: ScanLocalDataSource) : ScanRepository {
    override suspend fun read(capture: TicketCapture) = local.read(capture)
    override fun acknowledge(success: Boolean) = local.acknowledge(success)
}
