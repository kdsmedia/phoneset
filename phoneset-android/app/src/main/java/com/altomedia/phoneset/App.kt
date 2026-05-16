package com.altomedia.phoneset

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.android.gms.ads.MobileAds
import com.google.firebase.FirebaseApp

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        MobileAds.initialize(this)
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "PhoneSet Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Layanan perlindungan perangkat"
                setShowBadge(false)
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "phoneset_service"
        const val PREFS_NAME = "phoneset_prefs"
        const val KEY_UID = "uid"
        const val KEY_DEVICE_ID = "device_id"
        const val KEY_EMAIL = "email"
    }
}
