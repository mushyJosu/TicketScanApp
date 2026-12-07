package com.upchiapas.ticketscan.core.notifications.domain.model

data class NotificationRoute(val type: String, val month: String?, val recipient: Int) {
    companion object {
        const val INVITATION_RECEIVED = "invitation_received"
        const val INVITATION_ACCEPTED = "invitation_accepted"
        const val MONTH_REVIEWED = "month_reviewed"
    }
}
