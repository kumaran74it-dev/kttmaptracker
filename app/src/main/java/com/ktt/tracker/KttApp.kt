package com.ktt.tracker

import android.app.Application
import com.ktt.tracker.data.Repo
import com.ktt.tracker.work.LocationWorker

class KttApp : Application() {
    lateinit var repo: Repo
        private set

    override fun onCreate() {
        super.onCreate()
        repo = Repo(this)
        LocationWorker.schedule(this)
    }
}
