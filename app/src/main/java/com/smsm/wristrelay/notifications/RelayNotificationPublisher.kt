package com.smsm.wristrelay.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import com.smsm.wristrelay.R
import com.smsm.wristrelay.domain.NormalizedNotification
import com.smsm.wristrelay.domain.SmartRule
import com.smsm.wristrelay.domain.VibrationPreset
import java.util.concurrent.atomic.AtomicInteger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

enum class RelayDelivery { WATCH_POSTED, PHONE_POSTED, FALLBACK_POSTED, PHONE_BLOCKED }

class RelayNotificationPublisher(
    private val context: Context,
    private val notificationIdProvider: () -> Int = DEFAULT_ID_PROVIDER,
    private val directScope: CoroutineScope? = null,
    private val sendToWatch: suspend (Context, String, String) -> Boolean = DirectWatchRelay::deliver,
) {
    private val notificationManager = context.getSystemService(NotificationManager::class.java)

    fun ensureChannels() {
        val notificationAudio = AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .build()
        val notificationSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        if (notificationManager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.relay_channel_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.relay_channel_description)
            enableVibration(true)
            setSound(notificationSound, notificationAudio)
            lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE
        }
        notificationManager.createNotificationChannel(channel)
    }

    fun publish(rule: SmartRule, event: NormalizedNotification) {
        val title = event.title.ifBlank { rule.name }
        val body = event.body
        if (directScope != null && DirectWatchRelay.enabled(context)) {
            directScope.launch { deliver(title, body) }
        } else {
            publishToPhone(title, body, fallback = false)
        }
    }

    suspend fun deliver(title: String, body: String, bridgeOnly: Boolean = false): RelayDelivery {
        val direct = !bridgeOnly && DirectWatchRelay.enabled(context)
        if (direct && sendToWatch(context, title, body)) {
            if (notificationManager.areNotificationsEnabled()) {
                post(title, body, localOnly = true)
            }
            return RelayDelivery.WATCH_POSTED
        }
        return publishToPhone(title, body, fallback = direct)
    }

    private fun publishToPhone(title: String, body: String, fallback: Boolean): RelayDelivery {
        ensureChannels()
        val channel = notificationManager.getNotificationChannel(CHANNEL_ID)
        if (!notificationManager.areNotificationsEnabled() || channel == null ||
            channel.importance == NotificationManager.IMPORTANCE_NONE
        ) return RelayDelivery.PHONE_BLOCKED
        post(title, body, localOnly = false)
        return if (fallback) RelayDelivery.FALLBACK_POSTED else RelayDelivery.PHONE_POSTED
    }

    private fun post(title: String, body: String, localOnly: Boolean) {
        val channelId = if (localOnly) {
            if (notificationManager.getNotificationChannel(DELIVERED_CHANNEL_ID) == null) {
                notificationManager.createNotificationChannel(
                    NotificationChannel(
                        DELIVERED_CHANNEL_ID,
                        context.getString(R.string.relay_delivered_channel),
                        NotificationManager.IMPORTANCE_LOW,
                    ).apply { lockscreenVisibility = NotificationCompat.VISIBILITY_PRIVATE },
                )
            }
            DELIVERED_CHANNEL_ID
        } else CHANNEL_ID
        val publicVersion = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(context.getColor(R.color.relay_notification_accent))
            .setContentTitle(context.getString(R.string.relay_public_title))
            .setContentText(context.getString(R.string.relay_public_text))
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(context.getColor(R.color.relay_notification_accent))
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicVersion)
            .setLocalOnly(localOnly)
            .setOnlyAlertOnce(false)
            .setAutoCancel(true)
            .build()
        notificationManager.notify(notificationIdProvider(), notification)
    }

    companion object {
        private const val CHANNEL_ID = "relay_watch_v3"
        private const val DELIVERED_CHANNEL_ID = "wrist_ping_delivered_on_watch_v1"
        private val notificationSequence = AtomicInteger(10_000)
        private val DEFAULT_ID_PROVIDER: () -> Int = {
            notificationSequence.updateAndGet { current ->
                if (current == Int.MAX_VALUE) 10_000 else current + 1
            }
        }

        // Legacy rules retain their stored preset for database compatibility.
        @Suppress("UNUSED_PARAMETER")
        fun channelId(preset: VibrationPreset): String = CHANNEL_ID
    }
}
