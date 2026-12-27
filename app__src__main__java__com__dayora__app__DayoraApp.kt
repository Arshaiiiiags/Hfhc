package com.dayora.app

import android.app.Application
import android.app.NotificationManager
import android.content.Context
import com.dayora.app.core.notifications.ReminderWorker

class DayoraApp : Application() {
    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        ReminderWorker.ensureChannel(this, manager)
    }
}
