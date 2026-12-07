package com.upchiapas.ticketscan.core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.upchiapas.ticketscan.ui.theme.*

@Composable
internal fun PersonCard(
    name: String,
    email: String,
    label: String? = null,
    trailing: String? = null,
    footer: @Composable ColumnScope.() -> Unit = {},
) {
    TicketCard {
        if (label != null) Text(label, color = TicketMuted, style = MaterialTheme.typography.labelSmall)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.labelLarge)
                Text(email, color = TicketMuted, style = MaterialTheme.typography.bodySmall)
            }
            if (trailing != null) Text(trailing, color = TicketGreen, style = MaterialTheme.typography.labelSmall)
        }
        footer()
    }
}

@Composable
internal fun SuccessHeading(title: String, explanation: String) {
    Spacer(Modifier.height(40.dp))
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text("✓", color = TicketGreen, fontSize = 36.sp, fontWeight = FontWeight.Bold)
    }
    TicketCenteredTitle(title, explanation)
}

@Composable
internal fun RequestStatus(busy: Boolean, feedback: String?) {
    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    feedback?.let { TicketNotice(it, error = it !in setOf("Mensaje enviado.", "Invitación enviada.")) }
}
