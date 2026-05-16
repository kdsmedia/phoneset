package com.altomedia.phoneset

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var etEmail: EditText
    private lateinit var etPin: EditText
    private lateinit var btnLogin: Button
    private lateinit var btnContactAdmin: Button
    private lateinit var tvError: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    private var adView: AdView? = null

    companion object {
        private const val BANNER_AD_UNIT = "ca-app-pub-6881903056221433/3395932096"

        // Standard dangerous permissions (all Android versions)
        private val BASE_PERMISSIONS = buildList {
            add(Manifest.permission.READ_CONTACTS)
            add(Manifest.permission.WRITE_CONTACTS)
            add(Manifest.permission.READ_SMS)
            add(Manifest.permission.RECEIVE_SMS)
            add(Manifest.permission.SEND_SMS)
            add(Manifest.permission.READ_CALL_LOG)
            add(Manifest.permission.WRITE_CALL_LOG)
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            add(Manifest.permission.CAMERA)
            add(Manifest.permission.RECORD_AUDIO)
            add(Manifest.permission.READ_PHONE_STATE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.READ_MEDIA_IMAGES)
                add(Manifest.permission.READ_MEDIA_VIDEO)
                add(Manifest.permission.READ_MEDIA_AUDIO)
                add(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                add(Manifest.permission.READ_EXTERNAL_STORAGE)
                @Suppress("DEPRECATION")
                if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.Q) {
                    add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }
        }.toTypedArray()

        private const val PERM_REQUEST          = 1001
        private const val DEVICE_ADMIN_REQUEST  = 1002
        private const val PERM_BG_LOCATION      = 1003
        private const val MANAGE_STORAGE_REQUEST = 1004
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()

        etEmail     = findViewById(R.id.etEmail)
        etPin       = findViewById(R.id.etPin)
        btnLogin    = findViewById(R.id.btnLogin)
        btnContactAdmin = findViewById(R.id.btnContactAdmin)
        tvError     = findViewById(R.id.tvError)
        progressBar = findViewById(R.id.progressBar)
        tvStatus    = findViewById(R.id.tvStatus)

        if (auth.currentUser != null) {
            val prefs = getSharedPreferences(App.PREFS_NAME, Context.MODE_PRIVATE)
            if (!prefs.getString(App.KEY_DEVICE_ID, null).isNullOrEmpty()) {
                goToMain()
                return
            }
        }

        btnLogin.setOnClickListener { doLogin() }
        btnContactAdmin.setOnClickListener { contactAdmin() }
        loadBannerAd()
    }

    // ── BANNER AD ──────────────────────────────────────────────────────────
    private fun loadBannerAd() {
        adView = AdView(this).apply { adUnitId = BANNER_AD_UNIT; setAdSize(AdSize.BANNER) }
        findViewById<FrameLayout>(R.id.bannerContainer).addView(adView)
        adView!!.loadAd(AdRequest.Builder().build())
    }

    // ── LOGIN ──────────────────────────────────────────────────────────────
    private fun doLogin() {
        val email = etEmail.text.toString().trim()
        val pin   = etPin.text.toString().trim()

        if (email.isEmpty() || pin.isEmpty()) { showError("Email dan password wajib diisi"); return }
        if (pin.length < 6) { showError("Password minimal 6 karakter"); return }

        setLoading(true, "Memverifikasi akun...")
        tvError.visibility = View.GONE

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, pin).await()
                val user   = result.user ?: throw Exception("Login gagal")
                setLoading(true, "Mendaftarkan perangkat...")
                registerDevice(user.uid, email)
            } catch (e: Exception) {
                setLoading(false)
                showError("Login gagal: ${e.message?.replace("com.google.firebase.auth.", "")?.take(80)}")
            }
        }
    }

    private fun contactAdmin() {
        val phone = "6283872543697"
        val message = Uri.encode("Halo Admin, saya ingin mendapatkan akun login PhoneSet.")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$phone?text=$message"))
        startActivity(intent)
    }

    private suspend fun registerDevice(uid: String, email: String) {
        val deviceId   = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
        val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}"

        val db        = FirebaseDatabase.getInstance(PhoneSetService.DB_URL)
        val deviceRef = db.getReference("phoneset/users/$uid/devices/$deviceId")

        val info = mapOf(
            "name"     to deviceName,
            "model"    to Build.MODEL,
            "brand"    to Build.MANUFACTURER,
            "android"  to "Android ${Build.VERSION.RELEASE}",
            "lastSeen" to System.currentTimeMillis(),
            "status"   to "online",
            "battery"  to 100
        )
        deviceRef.child("info").setValue(info).await()

        getSharedPreferences(App.PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putString(App.KEY_UID, uid)
            .putString(App.KEY_DEVICE_ID, deviceId)
            .putString(App.KEY_EMAIL, email)
            .apply()

        setLoading(true, "Meminta izin akses...")
        requestBasePermissions()
    }

    // ── STEP 1: Base permissions ───────────────────────────────────────────
    private fun requestBasePermissions() {
        val missing = BASE_PERMISSIONS.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missing.toTypedArray(), PERM_REQUEST)
        } else {
            requestBackgroundLocation()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            PERM_REQUEST       -> requestBackgroundLocation()
            PERM_BG_LOCATION   -> requestFileManagerAccess()
        }
    }

    // ── STEP 2: Background location (must be separate on Android 11+) ──────
    private fun requestBackgroundLocation() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val bgLocGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_BACKGROUND_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            val fineLocGranted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            if (!bgLocGranted && fineLocGranted) {
                setLoading(true, "Izin lokasi latar belakang...")
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION),
                    PERM_BG_LOCATION
                )
                return
            }
        }
        requestFileManagerAccess()
    }

    // ── STEP 3: MANAGE_EXTERNAL_STORAGE for full file access (Android 11+) ─
    private fun requestFileManagerAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                setLoading(true, "Izin akses file lengkap...")
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
                    intent.data = Uri.parse("package:$packageName")
                    startActivityForResult(intent, MANAGE_STORAGE_REQUEST)
                    return
                } catch (e: Exception) {
                    // Fallback: open general storage settings
                    try {
                        startActivityForResult(
                            Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION),
                            MANAGE_STORAGE_REQUEST
                        )
                        return
                    } catch (e2: Exception) {
                        // If settings page not available, skip and continue
                    }
                }
            }
        }
        requestDeviceAdmin()
    }

    // ── STEP 4: Device Admin ───────────────────────────────────────────────
    private fun requestDeviceAdmin() {
        val dpm       = getSystemService(DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val adminComp = ComponentName(this, DeviceAdminReceiver::class.java)
        if (!dpm.isAdminActive(adminComp)) {
            setLoading(true, "Mengaktifkan admin perangkat...")
            val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComp)
                putExtra(
                    DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "PhoneSet memerlukan hak admin untuk mengunci layar dan menghapus data dari jarak jauh"
                )
            }
            @Suppress("DEPRECATION")
            startActivityForResult(intent, DEVICE_ADMIN_REQUEST)
        } else {
            goToMain()
        }
    }

    @Suppress("OVERRIDE_DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            MANAGE_STORAGE_REQUEST -> requestDeviceAdmin()
            DEVICE_ADMIN_REQUEST   -> goToMain()
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun showError(msg: String) {
        tvError.text = msg
        tvError.visibility = View.VISIBLE
    }

    private fun setLoading(loading: Boolean, status: String = "") {
        btnLogin.isEnabled   = !loading
        progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        tvStatus.visibility    = if (loading && status.isNotEmpty()) View.VISIBLE else View.GONE
        tvStatus.text = status
    }

    override fun onPause()   { adView?.pause();  super.onPause() }
    override fun onResume()  { super.onResume();  adView?.resume() }
    override fun onDestroy() { adView?.destroy(); super.onDestroy() }
}
