package com.local.boothome;

import android.accessibilityservice.AccessibilityService;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;

/** Home Guard: returns to Projectivy if the firmware opens its native launcher. */
public class BootHomeService extends AccessibilityService {
    private static final String LAUNCHER_PKG = "com.spocky.projengmenu";
    private static final String LAUNCHER_ACTIVITY = "com.spocky.projengmenu.ui.home.MainActivity";
    private static final long ACTIVE_WINDOW_MS = 6 * 60 * 1000L;
    private static final long DEBOUNCE_MS = 1200L;
    private static final int MAX_ATTEMPTS = 5;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long lastAttempt = 0;
    private int attempts = 0;

    private boolean withinBootWindow() {
        return SystemClock.elapsedRealtime() < ACTIVE_WINDOW_MS;
    }

    private void openLauncher() {
        long now = SystemClock.elapsedRealtime();
        if (!withinBootWindow() || attempts >= MAX_ATTEMPTS) return;
        if (now - lastAttempt < DEBOUNCE_MS) return;
        lastAttempt = now;
        attempts++;
        A11yUtil.log(this, "open Projectivy #" + attempts);
        try {
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_HOME);
            intent.setComponent(new ComponentName(LAUNCHER_PKG, LAUNCHER_ACTIVITY));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
        } catch (Exception e) {
            A11yUtil.log(this, "open failed: " + e);
        }
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        A11yUtil.log(this, "service connected");
        A11yUtil.ensure(this);
        handler.postDelayed(this::openLauncher, 1500L);
        handler.postDelayed(this::openLauncher, 10000L);
        handler.postDelayed(this::openLauncher, 30000L);
        handler.postDelayed(this::openLauncher, 75000L);
        handler.postDelayed(this::openLauncher, 150000L);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();
        if (!pkg.equals("com.mitv.tvhome")) return;
        if (!withinBootWindow()) return;
        A11yUtil.log(this, "native launcher seen: " + pkg);
        handler.postDelayed(this::openLauncher, 700L);
    }

    @Override
    public void onInterrupt() { }
}
