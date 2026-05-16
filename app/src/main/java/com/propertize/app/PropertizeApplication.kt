package com.propertize.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PropertizeApplication : Application(), ImageLoaderFactory {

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
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .crossfade(true)
            .memoryCachePolicy(CachePolicy.ENABLED)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCachePolicy(CachePolicy.ENABLED)
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("coil_cache"))
                    .maxSizeBytes(100 * 1024 * 1024)
                    .build()
            }
            .build()
    }
}