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

    @Test fun descartaTextoSinIndicadoresDeTicket() {
        assertNull(ReceiptParser.parse("Número de referencia 876.54"))
        assertNull(ReceiptParser.parse("TICKET\nEFECTIVO 100.00\nCAMBIO 60.00"))
    }
}
