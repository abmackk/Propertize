package com.propertize.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PropertizeApplication : Application() {

    companion object {
        const val CHANNEL_NEARBY_PROPERTIES = "nearby_properties"
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        initNotifications()
    }

    private fun createNotificationChannels() {
        val nearbyChannel = NotificationChannel(
            CHANNEL_NEARBY_PROPERTIES,
            "Nearby Properties",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Notifications for properties near you"
        }

        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(nearbyChannel)
    }

    fun initNotifications() {
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful) {
                return@addOnCompleteListener
            }
            // Token retrieved successfully, can be used for push notifications
        }
    }
}