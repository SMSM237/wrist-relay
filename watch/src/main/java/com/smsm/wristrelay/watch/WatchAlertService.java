package com.smsm.wristrelay.watch;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.android.gms.wearable.WearableListenerService;
import java.nio.charset.StandardCharsets;
import org.json.JSONObject;

public final class WatchAlertService extends WearableListenerService {
    @Override public Task<byte[]> onRequest(String nodeId, String path, byte[] request) {
        if (!"/wrist-ping/strong-alert/v1".equals(path) || request == null ||
                request.length > 8192) return Tasks.forResult(new byte[]{0});
        try {
            JSONObject data = new JSONObject(new String(request, StandardCharsets.UTF_8));
            long remaining = data.getLong("expiresAt") - System.currentTimeMillis();
            if (remaining < 0 || remaining > 10_000) return Tasks.forResult(new byte[]{0});
            String title = data.getString("title");
            String body = data.getString("body");
            if (title.length() > 160 || body.length() > 800) return Tasks.forResult(new byte[]{0});
            return Tasks.forResult(new byte[]{(byte) (WatchAlerts.post(this, title, body) ? 1 : 0)});
        } catch (Exception ignored) {
            return Tasks.forResult(new byte[]{0});
        }
    }
}
