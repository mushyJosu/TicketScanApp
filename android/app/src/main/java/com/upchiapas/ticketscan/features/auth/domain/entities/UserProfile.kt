package com.upchiapas.ticketscan.features.auth.domain.entities

data class UserProfile(val id: Int, val name: String, val role: UserRole)

enum class UserRole(val apiValue: String) {
    CLIENTE("cliente"),
    CONTADOR("contador"),
}
