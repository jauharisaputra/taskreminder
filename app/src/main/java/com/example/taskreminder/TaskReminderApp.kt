package com.example.taskreminder

import android.app.Application
import com.example.taskreminder.data.local.db.AppDatabase
import com.example.taskreminder.data.local.pref.PreferenceManager
import com.example.taskreminder.worker.AppExecutors

/**
 * Main Application class for TaskReminder.
 * Initializes singleton instances of Database, Preferences, and Thread Executors.
 */
class TaskReminderApp : Application() {

    val database: AppDatabase by lazy { AppDatabase.getDatabase(this) }
    val preferenceManager: PreferenceManager by lazy { PreferenceManager(this) }
    val appExecutors: AppExecutors by lazy { AppExecutors() }

    override fun onCreate() {
        super.onCreate()
        instance = this
    }

    companion object {
        lateinit var instance: TaskReminderApp
            private set
    }
}
