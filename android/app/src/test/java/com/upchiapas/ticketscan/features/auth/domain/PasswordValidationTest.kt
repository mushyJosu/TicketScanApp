package com.upchiapas.ticketscan.features.auth.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordValidationTest {
    @Test
    fun rechazaContrasenasVaciasOSoloConEspaciosEnAmbosFlujos() {
        for (password in listOf("", "        ", "\t\n\u00a0\u0085".repeat(2))) {
            assertFalse(PasswordValidation.canRegister(password))
            assertFalse(PasswordValidation.canLogin(password))
        }
    }

    @Test
    fun respetaLosLimitesDeCadaFlujoSinRecortarLaContrasena() {
        val passwordWithSpaces = "  clave "
        assertTrue(PasswordValidation.canRegister(passwordWithSpaces))
        assertTrue(PasswordValidation.canLogin(passwordWithSpaces))
        assertFalse(PasswordValidation.canRegister("1234567"))
        assertTrue(PasswordValidation.canLogin("1234567"))
        assertFalse(PasswordValidation.canRegister("a".repeat(129)))
        assertFalse(PasswordValidation.canLogin("a".repeat(129)))
    }

    @Test
    fun cuentaLosCaracteresUnicodeComoLaApi() {
        assertFalse(PasswordValidation.canRegister("😀".repeat(7)))
        assertTrue(PasswordValidation.canRegister("😀".repeat(8)))
    }
}
