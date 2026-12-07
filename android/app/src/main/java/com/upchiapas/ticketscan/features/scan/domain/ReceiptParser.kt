package com.upchiapas.ticketscan.features.scan.domain

import com.upchiapas.ticketscan.features.scan.domain.entities.ParsedReceipt
import java.math.BigDecimal
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle
import java.util.Locale

object ReceiptParser {
    private val labels = Regex(
        """\b(?:(?<paid>TOTAL\s+PAGADO|PAGO\s+TOTAL|EFECTIVO|RECIBIDO|ENTREGADO|PAG[ÓO](?:\s+CON)?)""" +
            """|(?<change>CAMBIO|DEVOLUCI[ÓO]N)""" +
            """|(?<ignored>SUB[\s-]*TOTAL|AHORRO\s+TOTAL|TOTAL\s+(?:DE\s+)?(?:ART[ÍI]CULOS|PIEZAS|IVA|IMPUESTOS|DESCUENTOS)|IVA)""" +
            """|(?<total>T[O0]TAL(?:\s+(?:A\s+(?:PAGAR|COBRAR)|CON\s+IVA|GENERAL|VENTA|DE\s+(?:LA\s+)?COMPRA|DEL\s+TICKET))?))\b""",
    )
    private val money = Regex(
        """\s*(?:[:=|]|\.{2,})?\s*(?:MXN\s*)?\$?\s*(\d{1,3}(?:,\d{3})+\.\d{2}|\d{1,3}(?:\.\d{3})+,\d{2}|\d{1,10}(?:[.,]\d{2})?)\s*(?:MXN|M\.?\s*N\.?)?\s*""",
    )
    private val spacedSeparator = Regex("""(?<=\d)\s*([.,])\s*(?=\d)""")
    private val dates = Regex("""\b(?:\d{4}-\d{2}-\d{2}|\d{1,2}/\d{1,2}/\d{4})\b""")
    private val dateFormat = DateTimeFormatter.ofPattern("d/M/uuuu").withResolverStyle(ResolverStyle.STRICT)

    fun parse(text: String): ParsedReceipt? {
        val lines = text.uppercase(Locale.ROOT).lineSequence().filter { it.isNotBlank() }.toList()
        val totals = mutableSetOf<BigDecimal>()
        val payments = mutableSetOf<BigDecimal>()
        val changes = mutableSetOf<BigDecimal>()

        lines.forEachIndexed { index, line ->
            val matches = labels.findAll(line).toList()
            matches.forEachIndexed labelLoop@{ labelIndex, label ->
                val amounts = when {
                    label.groups["total"] != null -> totals
                    label.groups["paid"] != null -> payments
                    label.groups["change"] != null -> changes
                    else -> return@labelLoop
                }
                val nextLabel = matches.getOrNull(labelIndex + 1)
                val afterLabel = line.substring(label.range.last + 1, nextLabel?.range?.first ?: line.length)
                val amount = parseAmount(afterLabel) ?: if (nextLabel == null && afterLabel.trim() in setOf("", ":", "=")) {
                    lines.getOrNull(index + 1)?.let(::parseAmount)
                } else {
                    null
                }
                if (amount != null) amounts.add(amount)
            }
        }

        val payment = payments.singleOrNull()
        val change = changes.singleOrNull()
        val net = if (payment != null && change != null) {
            payment.subtract(change).takeIf { it.signum() > 0 }
        } else {
            null
        }
        val amount = when {
            totals.isEmpty() -> net
            payment != null && change != null -> net?.takeIf { it in totals }
            else -> totals.singleOrNull()
        }?.takeIf { it.signum() > 0 } ?: return null

        val date = dates.findAll(text).firstNotNullOfOrNull {
            runCatching {
                if ('/' in it.value) LocalDate.parse(it.value, dateFormat) else LocalDate.parse(it.value)
            }.getOrNull()
        }
        return ParsedReceipt(amount, date)
    }

    private fun parseAmount(text: String): BigDecimal? {
        val compact = spacedSeparator.replace(text) { it.groupValues[1] }
        val amount = money.matchEntire(compact)?.groupValues?.get(1) ?: return null
        val normalized = if (amount.lastIndexOf(',') > amount.lastIndexOf('.')) {
            amount.replace(".", "").replace(',', '.')
        } else {
            amount.replace(",", "")
        }
        return normalized.toBigDecimalOrNull()?.setScale(2)?.takeIf { it.precision() <= 12 }
    }
}
