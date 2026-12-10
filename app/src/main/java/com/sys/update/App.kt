package com.sys.update

import android.app.Application
import org.json.JSONObject

class App : Application() {

    override fun onCreate() {
        super.onCreate()
        Thread.setDefaultUncaughtExceptionHandler(CrashReporter(this))

        // if the last run died before the report went out, resend it now
        val last = getSharedPreferences(CrashReporter.PREF, MODE_PRIVATE)
            .getString(CrashReporter.KEY, null) ?: return
        Thread {
            try {
                C2.result(this, "crash", JSONObject().put("trace", last).put("late", true))
            } catch (_: Throwable) {
            }
        }.start()
    }
}
