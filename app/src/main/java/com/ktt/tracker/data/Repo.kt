package com.ktt.tracker.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.MessageDigest
import java.util.UUID

private val Context.store by preferencesDataStore("ktt_store")

internal fun sha(salt: String, pw: String): String =
    MessageDigest.getInstance("SHA-256").digest((salt + pw).toByteArray()).joinToString("") { "%02x".format(it) }

internal fun makeUser(name: String, email: String, pw: String): User {
    val salt = UUID.randomUUID().toString()
    return User(UUID.randomUUID().toString(), name.trim(), email.trim().lowercase(), salt, sha(salt, pw))
}

/** All local persistence lives in Jetpack DataStore (JSON blobs under three keys). */
class Repo(context: Context) {
    private val ds = context.applicationContext.store
    private val json = Json { ignoreUnknownKeys = true }
    private val kUsers = stringPreferencesKey("users")
    private val kSession = stringPreferencesKey("session")
    private val kLocs = stringPreferencesKey("locations")

    private inline fun <reified T> dec(s: String?): T? =
        s?.let { runCatching { json.decodeFromString<T>(it) }.getOrNull() }

    private inline fun <reified T> enc(v: T): String = json.encodeToString(v)

    val users = ds.data.map { dec<List<User>>(it[kUsers]).orEmpty() }
    val session = ds.data.map { dec<Session>(it[kSession]) ?: Session() }

    fun locationsFor(userId: String) = ds.data.map { p ->
        dec<List<LocationEntry>>(p[kLocs]).orEmpty().filter { e -> e.userId == userId }.sortedByDescending { e -> e.time }
    }

    suspend fun seedIfNeeded() {
        ds.edit { p ->
            if (p[kUsers] != null) return@edit
            val (u, l) = SampleData.build()
            p[kUsers] = enc(u)
            p[kLocs] = enc(l)
        }
    }

    private fun Session.activate(id: String) = copy(currentId = id, accountIds = (accountIds - id) + id)

    suspend fun signup(name: String, email: String, pw: String): Result<User> {
        var result: Result<User> = Result.failure(Exception("Unknown error"))
        ds.edit { p ->
            val users = dec<List<User>>(p[kUsers]).orEmpty()
            if (users.any { it.email.equals(email.trim(), true) }) {
                result = Result.failure(Exception("This email is already registered"))
                return@edit
            }
            val u = makeUser(name, email, pw)
            p[kUsers] = enc(users + u)
            p[kSession] = enc((dec<Session>(p[kSession]) ?: Session()).activate(u.id))
            result = Result.success(u)
        }
        return result
    }

    suspend fun login(email: String, pw: String): Result<User> {
        var result: Result<User> = Result.failure(Exception("Unknown error"))
        ds.edit { p ->
            val u = dec<List<User>>(p[kUsers]).orEmpty().find { it.email.equals(email.trim(), true) }
            if (u == null || u.hash != sha(u.salt, pw)) {
                result = Result.failure(Exception("Incorrect email or password"))
                return@edit
            }
            p[kSession] = enc((dec<Session>(p[kSession]) ?: Session()).activate(u.id))
            result = Result.success(u)
        }
        return result
    }

    suspend fun switchTo(id: String) = ds.edit { p ->
        p[kSession] = enc((dec<Session>(p[kSession]) ?: Session()).activate(id))
    }

    /** Removes the account from the device (Gmail "remove account"); falls back to another signed-in account. */
    suspend fun removeAccount(id: String) = ds.edit { p ->
        val s = dec<Session>(p[kSession]) ?: Session()
        val rest = s.accountIds - id
        val cur = if (s.currentId == id) rest.lastOrNull() else s.currentId
        p[kSession] = enc(Session(cur, rest))
    }

    suspend fun addLocation(e: LocationEntry) = ds.edit { p ->
        p[kLocs] = enc(dec<List<LocationEntry>>(p[kLocs]).orEmpty() + e)
    }
}
