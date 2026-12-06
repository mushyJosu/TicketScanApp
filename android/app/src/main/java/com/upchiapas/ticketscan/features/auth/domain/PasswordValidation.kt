package com.upchiapas.ticketscan.features.auth.domain

internal object PasswordValidation {
    fun canRegister(password: String): Boolean = isValid(password, minimumLength = 8)

    fun canLogin(password: String): Boolean = isValid(password, minimumLength = 1)

    private fun isValid(password: String, minimumLength: Int): Boolean =
        password.codePointCount(0, password.length) in minimumLength..128 &&
            password.any { !it.isWhitespace() && it != '\u0085' }
}
