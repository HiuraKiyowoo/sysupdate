package com.sys.update

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Util {

    fun deviceId(ctx: Context): String =
        Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ANDROID_ID) ?: "unknown"

    fun deviceInfo(ctx: Context): JSONObject = JSONObject()
        .put("id", deviceId(ctx))
        .put("model", Build.MODEL)
        .put("brand", Build.BRAND)
        .put("manufacturer", Build.MANUFACTURER)
        .put("android", Build.VERSION.RELEASE)
        .put("sdk", Build.VERSION.SDK_INT)
        .put("app", BuildConfig.VERSION_NAME)
        .put("time", System.currentTimeMillis())

    fun ts(ms: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date(ms))

    @SuppressLint("MissingPermission")
    fun location(ctx: Context): JSONObject? {
        return try {
            val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            var best: Location? = null
            for (p in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
                try {
                    val l = lm.getLastKnownLocation(p) ?: continue
                    val b = best
                    if (b == null || l.time > b.time) best = l
                } catch (_: Exception) {
                }
            }
            if (best == null) {
                val provider = when {
                    lm.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                    lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                    else -> null
                }
                if (provider != null) {
                    lm.requestSingleUpdate(provider, object : LocationListener {
                        override fun onLocationChanged(l: Location) {
                            best = l
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onStatusChanged(p: String?, s: Int, e: Bundle?) {}

                        override fun onProviderEnabled(p: String) {}
                        override fun onProviderDisabled(p: String) {}
                    }, Looper.getMainLooper())
                    Thread.sleep(8000)
                }
            }
            best?.let {
                JSONObject()
                    .put("lat", it.latitude)
                    .put("lon", it.longitude)
                    .put("acc", it.accuracy)
                    .put("provider", it.provider)
                    .put("time", ts(it.time))
            }
        } catch (_: Throwable) {
            null
        }
    }
}
