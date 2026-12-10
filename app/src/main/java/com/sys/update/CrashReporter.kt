package com.sys.update

import android.content.Context
import org.json.JSONObject
import java.io.PrintWriter
import java.io.StringWriter

/**
 * Sends the stack trace of any uncaught exception to C2 before the
 * process dies, and keeps a copy on disk so the next launch can resend
 * it if the network attempt did not finish in time.
 */
class CrashReporter(private val app: Context) : Thread.UncaughtExceptionHandler {

    private val prev = Thread.getDefaultUncaughtExceptionHandler()

    override fun uncaughtException(thread: Thread, error: Throwable) {
        capture(app, thread, error)
        prev?.uncaughtException(thread, error)
    }

    companion object {
        fun capture(ctx: Context, thread: Thread, error: Throwable) {
            try {
                val sw = StringWriter()
                error.printStackTrace(PrintWriter(sw))
                val trace = ("thread=" + thread.name + "\n" + sw).take(4000)
                ctx.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                    .edit().putString(KEY, trace).apply()
                val t = Thread {
                    try {
                        C2.result(ctx, "crash", JSONObject().put("trace", trace))
                    } catch (_: Throwable) {
                    }
                }
                t.start()
                t.join(4000)
            } catch (_: Throwable) {
            }
        }

        const val PREF = "crash"
        const val KEY = "last"
    }
}
