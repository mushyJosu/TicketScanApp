package com.upchiapas.ticketscan.features.scan.domain.entities

import java.math.BigDecimal
import java.time.LocalDate

data class ParsedReceipt(val amount: BigDecimal, val date: LocalDate?)
