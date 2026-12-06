package com.upchiapas.ticketscan.core.common

import java.io.IOException
import retrofit2.HttpException

sealed class AppException(message: String) : Exception(message) {
    data object Unauthorized : AppException("El correo o la contraseña son incorrectos.")
    data object SessionExpired : AppException("Tu sesión expiró. Vuelve a iniciar sesión.")
    data object EmailInUse : AppException("Ya existe una cuenta con ese correo.")
    data object Network : AppException("No se pudo conectar con la API.")
    data object InvalidInput : AppException("Revisa los datos que ingresaste.")
    data object Forbidden : AppException("Ya no tienes acceso a esta información.")
    data object NotFound : AppException("No se encontró el recurso solicitado.")
    data object Conflict : AppException("La invitación o revisión ya existe.")
    data object Unknown : AppException("No se pudo completar la operación.")
}

fun Exception.toAppException(): AppException = when (this) {
    is AppException -> this
    is HttpException -> when (code()) {
        401 -> AppException.Unauthorized
        409 -> AppException.EmailInUse
        422 -> AppException.InvalidInput
        else -> AppException.Unknown
    }
    is IOException -> AppException.Network
    else -> AppException.Unknown
}
