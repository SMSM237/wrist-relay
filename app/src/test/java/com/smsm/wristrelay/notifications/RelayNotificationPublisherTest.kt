package com.smsm.wristrelay.notifications

import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.smsm.wristrelay.domain.NormalizedNotification
import com.smsm.wristrelay.domain.SmartRule
import com.smsm.wristrelay.domain.VibrationPreset
import java.time.Instant
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class RelayNotificationPublisherTest {
    private lateinit var manager: NotificationManager
    private lateinit var publisher: RelayNotificationPublisher

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        manager = context.getSystemService(NotificationManager::class.java)
        publisher = RelayNotificationPublisher(context, notificationIdProvider = { 7001 })
    }

    @Test
    fun legacyPresetsUseOneBridgeableChannelWithDefaultVibration() {
        publisher.ensureChannels()

        val ids = VibrationPreset.entries.map(RelayNotificationPublisher::channelId).toSet()
        assertEquals(setOf("relay_watch_v3"), ids)
        val channel = manager.getNotificationChannel(ids.single())
        assertNotNull(channel)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, channel.importance)
        assertTrue(channel.shouldVibrate())
        assertTrue(channel.sound != null)
    }

    @Test
    fun existingUserChannelSettingsAreNotOverwritten() {
        publisher.ensureChannels()
        val id = RelayNotificationPublisher.channelId(VibrationPreset.SHORT_ONCE)
        val channel = manager.getNotificationChannel(id).apply { enableVibration(false) }
        manager.createNotificationChannel(channel)

        publisher.ensureChannels()

        assertFalse(manager.getNotificationChannel(id).shouldVibrate())
    }

    @Test
    fun relayIsBridgeableAndPublicVersionContainsNoSourceContent() {
        publisher.publish(openDoorRule(), openDoorEvent())

        val notification = manager.activeNotifications.single().notification
        assertEquals(0xFF0062D0.toInt(), notification.color)
        assertEquals(0, notification.flags and Notification.FLAG_LOCAL_ONLY)
        assertEquals(Notification.VISIBILITY_PRIVATE, notification.visibility)
        assertNotNull(notification.publicVersion)
        val publicVersion = requireNotNull(notification.publicVersion)
        val publicText = listOf(
            publicVersion.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty(),
            publicVersion.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty(),
        ).joinToString(" ")
        assertFalse(publicText.contains("차량"))
        assertFalse(publicText.contains("열렸습니다"))
    }

    @Test
    fun acknowledgedDirectDeliveryPostsLocalOnlyOnPhone() {
        assertDirectRouting(acknowledged = true)
    }

    @Test
    fun unavailableCompanionLeavesTheOriginalBridgeEnabled() {
        assertDirectRouting(acknowledged = false)
    }

    @Test
    fun disablingPhoneVibrationDoesNotDisableDirectWatch() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        publisher.ensureChannels()
        val id = RelayNotificationPublisher.channelId(VibrationPreset.SHORT_ONCE)
        manager.createNotificationChannel(manager.getNotificationChannel(id).apply { enableVibration(false) })
        val direct = RelayNotificationPublisher(context, sendToWatch = { _, _, _ -> true })
        DirectWatchRelay.setEnabled(context, true)
        try {
            assertEquals(RelayDelivery.WATCH_POSTED, direct.deliver("Test", "Watch"))
            assertTrue(manager.activeNotifications.single().notification.flags and Notification.FLAG_LOCAL_ONLY != 0)
        } finally {
            DirectWatchRelay.setEnabled(context, false)
        }
    }

    @Test
    fun bridgingTestBypassesDirectMode() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val direct = RelayNotificationPublisher(context, sendToWatch = { _, _, _ -> error("Must not call watch app") })
        DirectWatchRelay.setEnabled(context, true)
        try {
            assertEquals(RelayDelivery.PHONE_POSTED, direct.deliver("Test", "Bridge", bridgeOnly = true))
            assertEquals(0, manager.activeNotifications.single().notification.flags and Notification.FLAG_LOCAL_ONLY)
        } finally {
            DirectWatchRelay.setEnabled(context, false)
        }
    }

    private fun assertDirectRouting(acknowledged: Boolean) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        var offered = false
        val directPublisher = RelayNotificationPublisher(
            context = context,
            notificationIdProvider = { 7349 },
            directScope = CoroutineScope(Dispatchers.Unconfined),
            sendToWatch = { _, title, body ->
                assertEquals(openDoorEvent().title, title)
                assertEquals(openDoorEvent().body, body)
                offered = true
                acknowledged
            },
        )
        DirectWatchRelay.setEnabled(context, true)
        try {
            directPublisher.publish(openDoorRule(), openDoorEvent())
            assertTrue(offered)
            val flags = manager.activeNotifications.single().notification.flags
            assertEquals(acknowledged, flags and Notification.FLAG_LOCAL_ONLY != 0)
        } finally {
            DirectWatchRelay.setEnabled(context, false)
        }
    }

    private fun openDoorEvent() = NormalizedNotification(
        packageName = WALLET_PACKAGE,
        channelId = "digital_key",
        title = "차량 문이 열렸습니다",
        body = "문이 열렸습니다",
        notificationKey = "key-1",
        postedAt = Instant.parse("2026-08-15T00:00:00Z"),
    )

    private fun openDoorRule() = SmartRule(
        id = "rule-open-door",
        name = "차량 문 열림",
        packageName = WALLET_PACKAGE,
        channelId = "digital_key",
        useChannel = true,
        titlePhrase = "차량 문이 열렸습니다",
        useTitle = true,
        bodyPhrase = "문이 열렸습니다",
        useBody = true,
        preset = VibrationPreset.SHORT_TWICE,
        enabled = true,
    )

    private companion object {
        const val WALLET_PACKAGE = "com.samsung.android.spay"
    }
}
