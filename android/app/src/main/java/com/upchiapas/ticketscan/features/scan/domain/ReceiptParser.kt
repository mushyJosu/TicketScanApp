package com.upchiapas.ticketscan.features.scan.domain

import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale

data class ParsedReceipt(val amount: BigDecimal, val date: LocalDate?)

object ReceiptParser {
    private val clues = Regex("\\b(TOTAL|SUBTOTAL|IVA|EFECTIVO|TICKET)\\b")
    private val total = Regex("\\bTOTAL\\b")
    private val excluded = Regex("\\b(EFECTIVO|CAMBIO|PAGO|SUBTOTAL|IVA)\\b")
    private val money = Regex("(?<![\\d.])(?:\\d{1,3}(?:,\\d{3})+|\\d{1,10})\\.\\d{2}(?!\\d)")
    private val dates = Regex("\\b(?:\\d{4}-\\d{2}-\\d{2}|\\d{1,2}/\\d{1,2}/\\d{4})\\b")
    private val dateFormat = DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT)

    fun parse(text: String): ParsedReceipt? {
        val normalized = text.uppercase(Locale.ROOT)
        if (!clues.containsMatchIn(normalized)) return null
        val lines = normalized.lineSequence().filterNot(excluded::containsMatchIn).toList()
        val amount = lines.filter(total::containsMatchIn).flatMap(::amounts).maxOrNull()
            ?: lines.filterNot { dates.containsMatchIn(it) }.flatMap(::amounts).maxOrNull()
            ?: return null
        val date = dates.findAll(normalized).firstNotNullOfOrNull {
            runCatching {
                if ('/' in it.value) LocalDate.parse(it.value, dateFormat) else LocalDate.parse(it.value)
            }.getOrNull()
        }
        return ParsedReceipt(amount, date)
    }

    private fun amounts(line: String): List<BigDecimal> = money.findAll(line).mapNotNull {
        it.value.replace(",", "").toBigDecimalOrNull()?.takeIf { value -> value.signum() > 0 && value.precision() <= 12 }
    }.toList()
}
