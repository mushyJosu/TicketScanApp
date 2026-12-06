package com.upchiapas.ticketscan.core.session.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.upchiapas.ticketscan.core.database.CacheCleaner
import com.upchiapas.ticketscan.core.session.domain.Session
import com.upchiapas.ticketscan.core.session.domain.SessionStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.GeneralSecurityException
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private val Context.sessionDataStore by preferencesDataStore(name = "session")
private val sessionKey = stringPreferencesKey("encrypted_session")

class DataStoreSessionStorage @Inject constructor(
    @ApplicationContext context: Context,
    private val cipher: TokenCipher,
    private val cacheCleaner: CacheCleaner,
) : SessionStorage {
    private val dataStore = context.sessionDataStore
    private val mutex = Mutex()

    @Volatile
    private var session: Session? = null

    override fun current(): Session? = session

    override suspend fun restore(): Session? = mutex.withLock {
        val encrypted = dataStore.data.first()[sessionKey]
        session = if (encrypted == null) null else decrypt(encrypted)
        if (encrypted != null && session == null) dataStore.edit { it.remove(sessionKey) }
        session
    }

    override suspend fun save(session: Session) {
        mutex.withLock {
            val encrypted = withContext(Dispatchers.IO) {
                cipher.encrypt(Json.encodeToString(StoredSession(session)))
            }
            dataStore.edit { it[sessionKey] = encrypted }
            this.session = session
        }
    }

    override suspend fun clear(expectedToken: String?): Boolean = mutex.withLock {
        if (expectedToken != null && session?.token != expectedToken) return@withLock false
        cacheCleaner.clear {
            dataStore.edit { it.remove(sessionKey) }
            session = null
        }
        true
    }

    private suspend fun decrypt(encrypted: String): Session? = withContext(Dispatchers.IO) {
        try {
            Json.decodeFromString<StoredSession>(cipher.decrypt(encrypted)).toDomain()
        } catch (_: GeneralSecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }
}

@Serializable
private data class StoredSession(val token: String, val userId: Int, val name: String, val role: String) {
    constructor(session: Session) : this(session.token, session.userId, session.name, session.role)

    fun toDomain(): Session = Session(token, userId, name, role)
}
