package com.smsm.wristrelay.notifications

import android.content.Context
import androidx.core.content.edit
import com.google.android.gms.wearable.CapabilityClient
import com.google.android.gms.wearable.Wearable
import com.google.android.gms.wearable.Node
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import kotlin.coroutines.resume

object DirectWatchRelay {
    private const val CAPABILITY = "wrist_ping_strong_alert_v1"
    private const val PATH = "/wrist-ping/strong-alert/v1"
    private const val PREFERENCES = "wrist_ping_watch_settings"
    private const val ENABLED = "direct_strong_alerts"

    fun enabled(context: Context): Boolean =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getBoolean(ENABLED, false)

    fun setEnabled(context: Context, enabled: Boolean) =
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit { putBoolean(ENABLED, enabled) }

    suspend fun deliver(context: Context, title: String, text: String): Boolean {
        return try {
            withTimeoutOrNull(4_000L) {
                val capabilities = Wearable.getCapabilityClient(context)
                val matches = suspendCancellableCoroutine<Set<Node>> { continuation ->
                    capabilities.getCapability(CAPABILITY, CapabilityClient.FILTER_REACHABLE)
                        .addOnCompleteListener { task ->
                            continuation.resume(if (task.isSuccessful) task.result.nodes else emptySet())
                        }
                }
                val node = matches.filter { it.isNearby }.singleOrNull() ?: return@withTimeoutOrNull false
                if (!enabled(context)) return@withTimeoutOrNull false
                val data = JSONObject()
                    .put("title", title.take(160))
                    .put("body", text.take(800))
                    .put("expiresAt", System.currentTimeMillis() + 3_000L)
                    .toString().toByteArray(Charsets.UTF_8)
                suspendCancellableCoroutine { continuation ->
                    Wearable.getMessageClient(context).sendRequest(node.id, PATH, data)
                        .addOnCompleteListener { task ->
                            continuation.resume(task.isSuccessful && task.result.contentEquals(byteArrayOf(1)))
                        }
                }
            } ?: false
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            false
        }
    }
}
