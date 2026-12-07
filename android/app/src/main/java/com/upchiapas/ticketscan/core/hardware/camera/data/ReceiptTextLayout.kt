package com.upchiapas.ticketscan.core.hardware.camera.data

import kotlin.math.abs

internal data class OcrLine(
    val text: String,
    val left: Int,
    val centerX: Int,
    val centerY: Int,
    val height: Int,
    val slope: Double? = null,
)

internal fun arrangeReceiptRows(lines: List<OcrLine>): String {
    val slopes = lines.mapNotNull { it.slope }.filter { abs(it) <= 0.35 }.sorted()
    val tilt = slopes.getOrNull(slopes.size / 2) ?: 0.0
    val rows = mutableListOf<MutableList<OcrLine>>()
    fun baseline(line: OcrLine) = line.centerY - tilt * line.centerX

    for (line in lines.sortedBy(::baseline)) {
        val row = rows.lastOrNull()
        val anchor = row?.firstOrNull()
        if (row != null && anchor != null &&
            abs(baseline(anchor) - baseline(line)) <= maxOf(2.0, minOf(anchor.height, line.height) * 0.5)
        ) {
            row.add(line)
        } else {
            rows.add(mutableListOf(line))
        }
    }
    return rows.joinToString("\n") { row -> row.sortedBy { it.left }.joinToString(" ") { it.text } }
}
