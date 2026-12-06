package com.upchiapas.ticketscan.core.session.domain

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

@Singleton
class SessionEvents @Inject constructor() {
    private val expiredSessions = Channel<String>(Channel.CONFLATED)
    val expired = expiredSessions.receiveAsFlow()

    fun expire(token: String) {
        expiredSessions.trySend(token)
    }
}
