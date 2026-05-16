package com.altomedia.phoneset

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.provider.Settings
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private var adView: AdView? = null
    private var rewardedAd: RewardedAd? = null
    private val handler = Handler(Looper.getMainLooper())
    private val rewardedRunnable = Runnable { showRewardedAdIfReady() }

    companion object {
        private const val BANNER_AD_UNIT   = "ca-app-pub-6881903056221433/3395932096"
        private const val REWARDED_AD_UNIT = "ca-app-pub-6881903056221433/2715299454"
        private const val REWARDED_INTERVAL = 10 * 60 * 1000L

    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences(App.PREFS_NAME, Context.MODE_PRIVATE)
        val deviceId = prefs.getString(
            App.KEY_DEVICE_ID,
            Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        )

        findViewById<TextView>(R.id.tvDeviceInfo).text =
            "${Build.MANUFACTURER} ${Build.MODEL}\nID: ${deviceId?.take(12)}..."

        val tvSync = findViewById<TextView>(R.id.tvSyncStatus)
        tvSync.text = "Menghubungkan ke Firebase..."

        // Minta battery optimization exemption agar service tidak dibunuh sistem
        requestBatteryExemption()

        // Mulai foreground service
        val serviceIntent = Intent(this, PhoneSetService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }

        tvSync.postDelayed({
            tvSync.text = "PhoneSet aktif — panel kontrol siap digunakan"
        }, 3000)

        // Tombol KUNCI APLIKASI
        findViewById<Button>(R.id.btnHideIcon).setOnClickListener {
            lockApp()
        }

        loadBannerAd()
        loadRewardedAd()
    }

    /** Minta agar app dikecualikan dari battery optimization */
    private fun requestBatteryExemption() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val pm = getSystemService(POWER_SERVICE) as PowerManager
            if (!pm.isIgnoringBatteryOptimizations(packageName)) {
                try {
                    startActivity(
                        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                            .setData(Uri.parse("package:$packageName"))
                    )
                } catch (e: Exception) {
                    // Fallback ke halaman battery settings umum
                    try { startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                    catch (e2: Exception) { /* skip jika tidak tersedia */ }
                }
            }
        }
    }

    /** Keluar dari sesi lokal agar aplikasi meminta login ulang saat dibuka kembali. */
    private fun lockApp() {
        FirebaseAuth.getInstance().signOut()
        Toast.makeText(this, "Aplikasi dikunci. Masuk kembali untuk membuka.", Toast.LENGTH_LONG).show()
        startActivity(
            Intent(this, LoginActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        )
        finish()
    }

    // ── BANNER AD ──────────────────────────────────────────────────────────
    private fun loadBannerAd() {
        adView = AdView(this).apply {
            adUnitId = BANNER_AD_UNIT
            setAdSize(AdSize.BANNER)
        }
        findViewById<FrameLayout>(R.id.bannerContainer).addView(adView)
        adView!!.loadAd(AdRequest.Builder().build())
    }

    // ── REWARDED AD ────────────────────────────────────────────────────────
    private fun loadRewardedAd() {
        RewardedAd.load(this, REWARDED_AD_UNIT, AdRequest.Builder().build(),
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) { rewardedAd = ad }
                override fun onAdFailedToLoad(error: LoadAdError) { rewardedAd = null }
            })
    }

    private fun scheduleNextRewardedAd() {
        handler.removeCallbacks(rewardedRunnable)
        handler.postDelayed(rewardedRunnable, REWARDED_INTERVAL)
    }

    private fun showRewardedAdIfReady() {
        if (rewardedAd != null) {
            rewardedAd!!.show(this) { _ ->
                rewardedAd = null
                loadRewardedAd()
            }
        } else {
            loadRewardedAd()
        }
        scheduleNextRewardedAd()
    }

    // ── LIFECYCLE ──────────────────────────────────────────────────────────
    override fun onResume() {
        super.onResume()
        adView?.resume()
        scheduleNextRewardedAd()
    }

    override fun onPause() {
        adView?.pause()
        handler.removeCallbacks(rewardedRunnable)
        super.onPause()
    }

    override fun onDestroy() {
        adView?.destroy()
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}
