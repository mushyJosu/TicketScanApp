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
    data object ReceiptCaptureFailed : AppException("No se pudo capturar la foto. Intenta de nuevo.")
    data object ReceiptUnreadable : AppException("No se pudo leer la foto del ticket.")
    data object ReceiptNoText : AppException("No se detectó texto en la foto. Acerca el ticket y mantén la cámara fija.")
    data object InvalidReceipt : AppException("Se detectó texto, pero no un monto total confiable. Incluye la parte donde aparecen el total, el pago y el cambio.")
    data object Unknown : AppException("No se pudo completar la operación.")
}

fun Exception.toAppException(
    authenticated: Boolean = false,
    conflict: AppException = AppException.EmailInUse,
): AppException = when (this) {
    is AppException -> this
    is HttpException -> when (code()) {
        401 -> if (authenticated) AppException.SessionExpired else AppException.Unauthorized
        403 -> AppException.Forbidden
        404 -> AppException.NotFound
        409 -> conflict
        422 -> AppException.InvalidInput
        else -> AppException.Unknown
    }
    is IOException -> AppException.Network
    else -> AppException.Unknown
}
