package com.vm.saans

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.webkit.WebViewAssetLoader
import java.util.Locale

/**
 * Hosts the Saans UI and its Web Audio engine (HRTF-spatialised breathing cues, generative
 * ambience) in a WebView. Audio goes to whatever output Android routes media to — with the
 * Ray-Ban Meta Gen 2 paired over Bluetooth, that is the glasses' open-ear speakers.
 */
class MainActivity : ComponentActivity() {

    private lateinit var web: WebView
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    @Volatile private var sessionActive = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC

        web = WebView(this).apply { setBackgroundColor(Color.parseColor("#161618")) }
        val root = android.widget.FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#161618"))
            addView(web)
        }
        setContentView(root)
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        val loader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()

        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true          // routines, history, mixes persist in localStorage
            mediaPlaybackRequiresUserGesture = false
            allowFileAccess = false
            allowContentAccess = false
            textZoom = 100
        }
        web.webChromeClient = WebChromeClient()
        web.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? =
                loader.shouldInterceptRequest(request.url)
        }
        web.addJavascriptInterface(Bridge(), "SaansNative")

        if (savedInstanceState == null) web.loadUrl(START_URL) else web.restoreState(savedInstanceState)

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.getDefault()
                tts?.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                ttsReady = true
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                web.evaluateJavascript(BACK_JS) { handled ->
                    if (handled != "true") {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    }
                }
            }
        })

        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        web.saveState(outState)
    }

    // While a session runs we leave the WebView un-paused so the audio and timers keep going
    // with the screen off; the foreground service keeps the process alive.
    override fun onPause() {
        super.onPause()
        if (!sessionActive) web.onPause()
    }

    override fun onResume() {
        super.onResume()
        web.onResume()
    }

    override fun onDestroy() {
        tts?.shutdown()
        stopService(Intent(this, SessionService::class.java))
        web.destroy()
        super.onDestroy()
    }

    private fun bluetoothOutputName(): String? {
        val am = getSystemService(AudioManager::class.java)
        return am.getDevices(AudioManager.GET_DEVICES_OUTPUTS).firstOrNull {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP || it.type == AudioDeviceInfo.TYPE_BLE_HEADSET
        }?.productName?.toString()
    }

    inner class Bridge {
        @JavascriptInterface
        fun speak(text: String, rate: Double, pitch: Double) {
            if (!ttsReady) return
            tts?.setSpeechRate(rate.toFloat())
            tts?.setPitch(pitch.toFloat())
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "saans")
        }

        @JavascriptInterface
        fun stopSpeaking() { tts?.stop() }

        @JavascriptInterface
        fun sessionActive(active: Boolean) {
            runOnUiThread {
                if (active == sessionActive) return@runOnUiThread
                sessionActive = active
                val svc = Intent(this@MainActivity, SessionService::class.java)
                if (active) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    startForegroundService(svc)
                    if (bluetoothOutputName() == null) {
                        Toast.makeText(this@MainActivity,
                            "Glasses not connected — playing on the phone", Toast.LENGTH_LONG).show()
                    }
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    stopService(svc)
                }
            }
        }

        @JavascriptInterface
        fun audioOutput(): String = bluetoothOutputName() ?: ""
    }

    companion object {
        private const val START_URL = "https://appassets.androidplatform.net/assets/www/index.html"

        /** Mirrors the page's own back buttons; returns true when the page handled it. */
        private val BACK_JS = """
            (function(){
              var vis = function(id){ var e=document.getElementById(id); return e && !e.hidden; };
              var sheet = document.querySelector('.sheet'); if (sheet) { sheet.remove(); return true; }
              if (vis('session')) { document.getElementById('backBtn').click(); return true; }
              if (vis('done')) { document.getElementById('doneBtn').click(); return true; }
              if (vis('builder') || vis('studio')) { document.querySelector('#nav [data-tab=home]').click(); return true; }
              return false;
            })()
        """.trimIndent()
    }
}
