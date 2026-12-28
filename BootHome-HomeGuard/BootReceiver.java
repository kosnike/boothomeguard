package com.local.boothome;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

/** Re-enables the launcher guard during direct boot and again after user unlock. */
public class BootReceiver extends BroadcastReceiver {
    static final String ACTION_RECHECK = "com.local.boothome.RECHECK";
    private static final long KEEP_CHECKING_MS = 6 * 60 * 1000L;
    private static final long RECHECK_EVERY_MS = 5 * 1000L;

    @Override
    public void onReceive(Context ctx, Intent intent) {
        // Use device-protected storage so this also works before the first unlock.
        Context dp = ctx.createDeviceProtectedStorageContext();
        String action = intent == null ? "null" : String.valueOf(intent.getAction());
        A11yUtil.log(dp, "receiver: " + action);
        A11yUtil.ensure(dp);

        // Some vendor services rewrite Accessibility settings later in startup.
        // Re-apply them for a short window, including after USER_UNLOCKED.
        if (SystemClock.elapsedRealtime() < KEEP_CHECKING_MS) {
            try {
                AlarmManager am = (AlarmManager) dp.getSystemService(Context.ALARM_SERVICE);
                Intent again = new Intent(dp, BootReceiver.class).setAction(ACTION_RECHECK);
                PendingIntent pi = PendingIntent.getBroadcast(dp, 1, again,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                am.set(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                        SystemClock.elapsedRealtime() + RECHECK_EVERY_MS, pi);
            } catch (Throwable t) {
                A11yUtil.log(dp, "alarm schedule failed: " + t);
            }
        }
    }
}
