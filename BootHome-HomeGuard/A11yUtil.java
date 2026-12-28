package com.local.boothome;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;

import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

final class A11yUtil {
    private A11yUtil() { }

    // Fully qualified flattened ComponentNames avoid relying on shorthand parsing.
    static final String[] WANTED = {
            "com.spocky.projengmenu/com.spocky.projengmenu.services.ProjectivyAccessibilityService",
            "com.local.boothome/com.local.boothome.BootHomeService"
    };

    static void log(Context c, String msg) {
        try {
            Context dp = c.isDeviceProtectedStorage() ? c : c.createDeviceProtectedStorageContext();
            try (FileOutputStream f = dp.openFileOutput("journal.txt", Context.MODE_APPEND)) {
                String line = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date())
                        + " " + msg + "\n";
                f.write(line.getBytes("UTF-8"));
            }
        } catch (Throwable ignored) { }
    }

    private static boolean containsPackage(String list, String pkg) {
        if (list == null || list.isEmpty()) return false;
        for (String s : list.split(":")) {
            if (s.equals(pkg) || s.startsWith(pkg + "/")) return true;
        }
        return false;
    }

    /** Appends only missing services and turns the global Accessibility switch on. */
    static boolean ensure(Context c) {
        try {
            Context dp = c.createDeviceProtectedStorageContext();
            ContentResolver r = dp.getContentResolver();
            String cur = Settings.Secure.getString(r, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (cur == null) cur = "";
            StringBuilder sb = new StringBuilder(cur);
            boolean changed = false;
            for (String component : WANTED) {
                String pkg = component.substring(0, component.indexOf('/'));
                if (!containsPackage(sb.toString(), pkg)) {
                    if (sb.length() > 0) sb.append(':');
                    sb.append(component);
                    changed = true;
                }
            }
            if (changed) {
                boolean ok = Settings.Secure.putString(r,
                        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES, sb.toString());
                log(dp, "write enabled_services=" + ok + " list=" + sb);
            }
            if (Settings.Secure.getInt(r, Settings.Secure.ACCESSIBILITY_ENABLED, 0) != 1) {
                boolean ok = Settings.Secure.putInt(r, Settings.Secure.ACCESSIBILITY_ENABLED, 1);
                log(dp, "write accessibility_enabled=" + ok);
                changed = true;
            }
            log(dp, "ensure: changed=" + changed + " list=" + sb);
            return changed;
        } catch (Throwable t) {
            log(c, "ensure failed: " + t);
            return false;
        }
    }
}
