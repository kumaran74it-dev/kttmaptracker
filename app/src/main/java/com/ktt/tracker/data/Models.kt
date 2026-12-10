package com.ktt.tracker.data

import com.google.android.gms.maps.model.LatLng
import kotlinx.serialization.Serializable

@Serializable
data class User(val id: String, val name: String, val email: String, val salt: String, val hash: String)

@Serializable
data class LocationEntry(
    val id: String,
    val userId: String,
    val lat: Double,
    val lng: Double,
    val time: Long,
    val address: String,
    val imageUrl: String,
)

/** Gmail-style session: every signed-in account stays in [accountIds]; [currentId] is the active one. */
@Serializable
data class Session(val currentId: String? = null, val accountIds: List<String> = emptyList())

val LocationEntry.latLng: LatLng get() = LatLng(lat, lng)
