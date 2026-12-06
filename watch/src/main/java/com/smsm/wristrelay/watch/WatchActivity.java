package com.smsm.wristrelay.watch;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public final class WatchActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean previewPending = false;
    private final Runnable preview = () -> {
        previewPending = false;
        if (!WatchAlerts.post(this, "Wrist Ping", "워치 진동 테스트")) {
            startActivity(new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName())
                    .putExtra(Settings.EXTRA_CHANNEL_ID, WatchAlerts.CHANNEL));
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        WatchAlerts.ensureChannel(this);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.BLACK);
        LinearLayout body = new LinearLayout(this);
        body.setGravity(Gravity.CENTER);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(26), dp(27), dp(26), dp(25));
        ImageView icon = new ImageView(this);
        icon.setImageResource(R.mipmap.ic_launcher);
        body.addView(icon, new LinearLayout.LayoutParams(dp(38), dp(38)));
        body.addView(label("Wrist Ping", 20, Color.WHITE, true));
        body.addView(label("휴대전화에서 강한 진동을 켜세요.", 12, 0xFFABADBA, false));
        Button test = new Button(this);
        test.setAllCaps(false);
        test.setText("진동 테스트");
        test.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 33 &&
                    checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
            } else if (!previewPending) {
                previewPending = true;
                handler.postDelayed(preview, 250);
            }
        });
        body.addView(test);
        body.addView(label("SMSM", 11, 0xFFABADBA, false));
        scroll.addView(body);
        setContentView(scroll);
    }

    @Override protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private TextView label(String text, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setGravity(Gravity.CENTER);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private int dp(int value) { return Math.round(value * getResources().getDisplayMetrics().density); }
}
