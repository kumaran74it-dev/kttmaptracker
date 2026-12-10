package com.ktt.tracker.work

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.ktt.tracker.data.LocationEntry
import com.ktt.tracker.data.Repo
import com.ktt.tracker.data.SampleData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.UUID

object LocationRecorder {
    fun hasPermission(ctx: Context) =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED

    /** Gets one location fix and stores it for the active user. Returns false if nothing was saved. */
    @SuppressLint("MissingPermission")
    suspend fun record(ctx: Context, repo: Repo): Boolean {
        if (!hasPermission(ctx)) return false
        val userId = repo.session.first().currentId ?: return false
        val client = LocationServices.getFusedLocationProviderClient(ctx)
        val loc = runCatching { client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).await() }.getOrNull()
            ?: runCatching { client.lastLocation.await() }.getOrNull()
            ?: return false
        val address = withContext(Dispatchers.IO) {
            runCatching {
                @Suppress("DEPRECATION")
                Geocoder(ctx, Locale.getDefault()).getFromLocation(loc.latitude, loc.longitude, 1)?.firstOrNull()?.getAddressLine(0)
            }.getOrNull()
        } ?: "%.5f, %.5f".format(loc.latitude, loc.longitude)
        val id = UUID.randomUUID().toString()
        repo.addLocation(LocationEntry(id, userId, loc.latitude, loc.longitude, System.currentTimeMillis(), address, SampleData.img(id.take(8))))
        return true
    }
}
