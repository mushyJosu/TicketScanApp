package com.upchiapas.ticketscan.features.scan

import com.upchiapas.ticketscan.features.scan.domain.ReceiptParser
import java.math.BigDecimal
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReceiptParserTest {
    @Test fun utilizaElTotalYNoElEfectivo() {
        val receipt = checkNotNull(ReceiptParser.parse("TICKET 06/12/2026\nSUBTOTAL 99.00\nTOTAL $1,234.50\nEFECTIVO 2000.00"))
        assertEquals(BigDecimal("1234.50"), receipt.amount)
        assertEquals(LocalDate.of(2026, 12, 6), receipt.date)
    }

    @Test
    fun separaLosImportesCuandoElOcrUneTotalPagoYCambioEnUnaLinea() {
        val receipt = checkNotNull(ReceiptParser.parse("TICKET\nTOTAL $15.00 PAGO $50.00 CAMBIO $35.00"))
        assertEquals(BigDecimal("15.00"), receipt.amount)
    }

    @Test
    fun calculaElGastoCuandoSoloElPagoYElCambioSonLegibles() {
        val receipt = checkNotNull(ReceiptParser.parse("TICKET\nEFECTIVO\n$50.00\nSU CAMBIO 35,00"))
        assertEquals(BigDecimal("15.00"), receipt.amount)
    }

    @Test
    fun leeElTotalEnLaLineaSiguienteSinConfundirSubtotalNiTotalPagado() {
        val receipt = checkNotNull(
            ReceiptParser.parse("SUB TOTAL $12.00\nTOTAL A PAGAR:\n$15.00\nTOTAL PAGADO $50\nCAMBIO $35"),
        )
        assertEquals(BigDecimal("15.00"), receipt.amount)
    }

    @Test
    fun omiteLaSugerenciaCuandoLosImportesSonAmbiguos() {
        assertNull(ReceiptParser.parse("TICKET\nTOTAL $50.00\nPAGO $50.00\nCAMBIO $35.00"))
        assertNull(ReceiptParser.parse("TICKET\nTOTAL DE ARTÍCULOS 15\nEFECTIVO $50.00"))
        assertNull(ReceiptParser.parse("TICKET\nTOTAL $50.00\nPAGO $50.00\nCAMBIO $50.00"))
        assertNull(ReceiptParser.parse("TICKET\nTOTAL ILEGIBLE\n$50.00"))
    }

    @Test
    fun admiteTotalesConIvaYSeparadoresEspaciadosPorElOcr() {
        val receipt = checkNotNull(ReceiptParser.parse("T0TAL CON IVA ..... $ 15 . 00 MXN"))
        assertEquals(BigDecimal("15.00"), receipt.amount)
        val grouped = checkNotNull(ReceiptParser.parse("TOTAL GENERAL $ 1.234,50"))
        assertEquals(BigDecimal("1234.50"), grouped.amount)
    }

    @Test fun descartaTextoSinIndicadoresDeTicket() {
        assertNull(ReceiptParser.parse("Número de referencia 876.54"))
        assertNull(ReceiptParser.parse("TICKET\nEFECTIVO 100.00"))
    }
}
