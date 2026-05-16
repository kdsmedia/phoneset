package com.altomedia.phoneset

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences(App.PREFS_NAME, Context.MODE_PRIVATE)
        val uid = prefs.getString(App.KEY_UID, null)
        val deviceId = prefs.getString(App.KEY_DEVICE_ID, null)
        if (!uid.isNullOrEmpty() && !deviceId.isNullOrEmpty()) {
            val svc = Intent(context, PhoneSetService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(svc)
            } else {
                context.startService(svc)
            }
        }
    }
}
