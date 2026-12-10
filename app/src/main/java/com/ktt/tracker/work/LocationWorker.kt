package com.ktt.tracker.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.ktt.tracker.KttApp
import java.util.concurrent.TimeUnit

/** Runs every 15 minutes (WorkManager's minimum period) even when the app is closed. */
class LocationWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        LocationRecorder.record(applicationContext, (applicationContext as KttApp).repo)
        return Result.success()
    }

    companion object {
        fun schedule(ctx: Context) {
            val req = PeriodicWorkRequestBuilder<LocationWorker>(15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(ctx).enqueueUniquePeriodicWork("ktt_location", ExistingPeriodicWorkPolicy.KEEP, req)
        }
    }
}
