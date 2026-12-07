package com.upchiapas.ticketscan.core.hardware.flash.domain

interface FlashController {
    val available: Boolean
    fun setEnabled(enabled: Boolean)
}
