package com.example

import android.app.Application
import com.example.di.AppContainer
import com.example.di.DefaultAppContainer
import com.example.ui.notifications.StudyReminderHelper

class LumenApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        // Ensure provider and notification channel are registered on app start
        container.securePreferences
        StudyReminderHelper.createNotificationChannel(this)
    }
}
