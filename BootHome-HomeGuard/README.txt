Boot Home Guard 1.1 — Redmi Projector 4 Pro / Android 13

Purpose
- Keep the stock com.mitv.tvhome package enabled.
- Re-enable the Projectivy and Boot Home accessibility services at LOCKED_BOOT_COMPLETED,
  BOOT_COMPLETED, and USER_UNLOCKED.
- Watch for com.mitv.tvhome and bring Projectivy to the foreground during the first 6 minutes.
- Keep an early-boot journal in device-protected storage.

Important
This is a best-effort workaround for firmware that clears Accessibility settings at startup.
It is not a guarantee: if the vendor process clears the secure settings after the 6-minute
recovery window, or blocks third-party accessibility binding, firmware-level changes may
still be required. Do not disable or uninstall com.mitv.tvhome while testing.

Build
- Open this folder in Android Studio, or upload the project to a private GitHub repository.
- The included .github/workflows/build.yml builds a debug APK with Gradle 8.7 / AGP 8.5.2.
- GitHub Actions artifact: BootHome-apk, containing app-debug.apk.

Install (Windows CMD)
  adb install -r app-debug.apk
  adb shell pm grant com.local.boothome android.permission.WRITE_SECURE_SETTINGS
  adb shell am start -n com.local.boothome/.MainActivity

If `adb install -r` reports UPDATE_INCOMPATIBLE, the APK was signed with a different debug key.
Then uninstall only the helper, install again, and repeat the two commands above:
  adb uninstall com.local.boothome
  adb install app-debug.apk

Verify before reboot
  adb shell settings get secure enabled_accessibility_services
  adb shell settings get secure accessibility_enabled
  adb shell dumpsys accessibility

Expected enabled_accessibility_services includes:
  com.spocky.projengmenu/com.spocky.projengmenu.services.ProjectivyAccessibilityService
  com.local.boothome/com.local.boothome.BootHomeService

Cold-boot log (after the projector has booted; run-as reads device-protected journal):
  adb shell run-as com.local.boothome sh -c "cat /data/user_de/0/com.local.boothome/files/journal.txt"

Rollback
  adb uninstall com.local.boothome
The native launcher is left untouched throughout.
