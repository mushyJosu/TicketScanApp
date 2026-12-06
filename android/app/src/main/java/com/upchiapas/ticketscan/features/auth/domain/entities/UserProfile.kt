package com.upchiapas.ticketscan.features.auth.domain.entities

data class UserProfile(val name: String, val role: UserRole)

enum class UserRole { CLIENTE, CONTADOR }
