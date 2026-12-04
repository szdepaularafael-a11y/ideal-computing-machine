package com.nexus.rebootx

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val host = request?.url?.host ?: return true
                    return host != "appassets.androidplatform.net"
                }
            }
            addJavascriptInterface(NexusAndroidBridge(this@MainActivity), "NexusBridge")
            loadUrl("file:///android_asset/index.html")
        }
        setContentView(webView)
    }

    inner class NexusAndroidBridge(private val ctx: Context) {

        @JavascriptInterface
        fun getDeviceDiagnostics(): String {
            val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val memInfo = ActivityManager.MemoryInfo()
            am.getMemoryInfo(memInfo)

            val batteryIntent = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) ?: -1

            return JSONObject().apply {
                put("model", Build.MODEL)
                put("manufacturer", Build.MANUFACTURER)
                put("androidVersion", Build.VERSION.RELEASE)
                put("apiLevel", Build.VERSION.SDK_INT)
                put("availMemMb", memInfo.availMem / (1024 * 1024))
                put("totalMemMb", memInfo.totalMem / (1024 * 1024))
                put("batteryPct", level)
                put("batteryTempC", if (tempTenths > 0) tempTenths / 10.0 else JSONObject.NULL)
                put("defaultQuality", "EQUILIBRADO")
            }.toString()
        }

        @JavascriptInterface
        fun listLaunchableApps(): String {
            val pm = ctx.packageManager
            val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            val arr = JSONArray()
            for (info in resolved) {
                arr.put(JSONObject().apply {
                    put("label", info.loadLabel(pm).toString())
                    put("packageName", info.activityInfo.packageName)
                })
            }
            return arr.toString()
        }

        @JavascriptInterface
        fun launchApp(packageName: String): Boolean {
            if (!packageName.matches(Regex("^[a-zA-Z0-9_.]+$"))) return false
            val launchIntent = ctx.packageManager.getLaunchIntentForPackage(packageName) ?: return false
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(launchIntent)
            return true
        }

        @JavascriptInterface
        fun openSystemSettings(panel: String): Boolean {
            val action = when (panel) {
                "display" -> Settings.ACTION_DISPLAY_SETTINGS
                "battery" -> Settings.ACTION_BATTERY_SAVER_SETTINGS
                "wifi" -> Settings.ACTION_WIFI_SETTINGS
                "home" -> Settings.ACTION_HOME_SETTINGS
                else -> Settings.ACTION_SETTINGS
            }
            ctx.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return true
        }
    }
}
