package com.upchiapas.ticketscan.core.network

import com.upchiapas.ticketscan.core.session.domain.SessionEvents
import com.upchiapas.ticketscan.core.session.domain.SessionStorage
import javax.inject.Inject
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response

class AuthInterceptor @Inject constructor(private val storage: SessionStorage) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val token = storage.current()?.token
        if (request.isPublicAuthRequest() || request.header("Authorization") != null || token == null) {
            return chain.proceed(request)
        }
        return chain.proceed(request.newBuilder().header("Authorization", "Bearer ${token}").build())
    }
}

class UnauthorizedInterceptor @Inject constructor(private val events: SessionEvents) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val response = chain.proceed(request)
        val token = request.header("Authorization")?.removePrefix("Bearer ")
        if (response.code == 401 && !request.isPublicAuthRequest() && token != null) {
            events.expire(token)
        }
        return response
    }
}

private fun Request.isPublicAuthRequest(): Boolean =
    method == "POST" && url.pathSegments.takeLast(2) in listOf(listOf("auth", "login"), listOf("auth", "register"))
