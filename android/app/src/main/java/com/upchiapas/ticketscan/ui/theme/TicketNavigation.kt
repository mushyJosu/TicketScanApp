package com.upchiapas.ticketscan.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class TicketTab(val label: String, val symbol: String? = null) {
    HOME("Inicio"), SCAN("Escanear"), HISTORY("Historial"), PROFILE("Cuenta"),
    CLIENTS("Clientes", "▦"), REVIEWS("Revisiones", "▤"), ACCOUNTANT_PROFILE("Cuenta", "○"),
}

@Composable
internal fun TicketNavigation(selected: TicketTab, onTab: (TicketTab) -> Unit) {
    val accountant = selected in setOf(TicketTab.CLIENTS, TicketTab.REVIEWS, TicketTab.ACCOUNTANT_PROFILE)
    val tabs = if (accountant) listOf(TicketTab.CLIENTS, TicketTab.REVIEWS, TicketTab.ACCOUNTANT_PROFILE)
        else listOf(TicketTab.HOME, TicketTab.SCAN, TicketTab.HISTORY, TicketTab.PROFILE)
    Row(
        Modifier.fillMaxWidth().background(if (accountant) TicketBackground else Color.White)
            .selectableGroup().padding(vertical = if (accountant) 4.dp else 8.dp),
    ) {
        tabs.forEach { tab ->
            val active = tab == selected
            val tint = if (active) TicketGreen else TicketMuted
            Column(
                Modifier.weight(1f).heightIn(min = 53.dp)
                    .selectable(selected = active, role = Role.Tab, onClick = { onTab(tab) }),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterVertically),
            ) {
                val icon = tab.symbol
                if (icon == null) {
                    Box(Modifier.size(25.dp, 4.dp).background(if (active) TicketGreen else TicketLine, RoundedCornerShape(2.dp)))
                } else {
                    Text(icon, color = tint, fontSize = 16.sp)
                }
                Text(tab.label, color = tint, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
