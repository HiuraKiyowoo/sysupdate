package com.sys.update

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.CopyOnWriteArrayList

class NotifListener : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val extras = sbn.notification.extras
        buffer.add(
            JSONObject()
                .put("app", sbn.packageName)
                .put("title", extras.getCharSequence("android.title")?.toString() ?: "")
                .put("text", extras.getCharSequence("android.text")?.toString() ?: "")
                .put("ts", sbn.postTime)
        )
        while (buffer.size > 300) buffer.removeAt(0)
    }

    companion object {
        private val buffer = CopyOnWriteArrayList<JSONObject>()

        fun drain(): JSONArray {
            val arr = JSONArray()
            buffer.forEach { arr.put(it) }
            buffer.clear()
            return arr
        }
    }
}
