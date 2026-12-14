#!/usr/bin/env bash
# Runs on CI inside android-emulator-runner (one process — do not split across workflow lines).
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
UI_HELPER="$ROOT/scripts/release-smoke-ui-adb.py"

wait_for_emulator_idle() {
  adb wait-for-device
  for _ in $(seq 1 120); do
    boot=$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')
    if [ "$boot" = "1" ]; then
      break
    fi
    sleep 2
  done
  # BOOT_COMPLETED receivers (notification reschedule, etc.) can ANR a freshly launched app on CI.
  sleep 45
  adb shell input keyevent KEYCODE_WAKEUP 2>/dev/null || true
  adb shell wm dismiss-keyguard 2>/dev/null || true
  # Pixel Launcher ANR on cold boot steals touches from the app on CI.
  adb shell pm disable-user --user 0 com.google.android.apps.nexuslauncher 2>/dev/null || true
  python3 "$UI_HELPER" dismiss-overlays || true
}

APP_APK=current-release.apk
if [ ! -f "$APP_APK" ]; then
  APP_APK=app/build/outputs/apk/release/app-release.apk
fi

screen_size() {
  w=1080
  h=2340
  local line
  line=$(adb shell wm size 2>/dev/null | tr -d '\r' | tail -n1 || true)
  if [[ "$line" =~ ([0-9]+)x([0-9]+) ]]; then
    w="${BASH_REMATCH[1]}"
    h="${BASH_REMATCH[2]}"
  fi
}

tap_home_salawat() {
  screen_size
  for _ in 1 2 3; do
    adb shell input tap "$((w / 2))" "$((h * 42 / 100))"
    sleep 0.45
  done
}

disable_smoke_receivers() {
  adb shell pm disable tools.mo3ta.salo/.notification.NotificationRescheduleReceiver 2>/dev/null || true
  adb shell pm disable tools.mo3ta.salo/com.google.firebase.iid.FirebaseInstanceIdReceiver 2>/dev/null || true
}

enable_smoke_receivers() {
  adb shell pm enable tools.mo3ta.salo/.notification.NotificationRescheduleReceiver 2>/dev/null || true
  adb shell pm enable tools.mo3ta.salo/com.google.firebase.iid.FirebaseInstanceIdReceiver 2>/dev/null || true
}

pull_instrumentation_screenshots() {
  adb pull /sdcard/Android/data/tools.mo3ta.salo/files/smoke-screenshots/. smoke-screenshots-out/ 2>/dev/null || true
}

log_installed_version() {
  local label=$1
  echo "=== Installed package ($label) ==="
  adb shell dumpsys package tools.mo3ta.salo | grep -E 'versionCode=|versionName=' | head -n2 || true
}

launch_main_activity() {
  adb shell am force-stop tools.mo3ta.salo
  adb logcat -c
  adb shell am start -n tools.mo3ta.salo/.MainActivity
  sleep 18
  python3 "$UI_HELPER" dismiss-overlays || true
}

post_upgrade_smoke_walk() {
  mkdir -p smoke-screenshots-out
  disable_smoke_receivers
  launch_main_activity
  python3 "$UI_HELPER" dismiss-overlays
  python3 "$UI_HELPER" assert-not-onboarding
  python3 "$UI_HELPER" screencap smoke-screenshots-out/03-upgraded-home.png

  screen_size
  # Bottom-nav challenges tab (~2nd item RTL layout).
  adb shell input tap "$((w * 62 / 100))" "$((h * 96 / 100))"
  sleep 2
  python3 "$UI_HELPER" tap-desc "التحديات" || true
  sleep 2
  python3 "$UI_HELPER" dismiss-overlays
  python3 "$UI_HELPER" screencap smoke-screenshots-out/04-challenges-tab.png

  python3 "$UI_HELPER" tap-text "الاستعداد لرمضان وأعمال رجب وشعبان" || \
    python3 "$UI_HELPER" tap-text "أعمال رجب" || \
    adb shell input tap "$((w / 2))" "$((h * 28 / 100))"
  sleep 2
  python3 "$UI_HELPER" dismiss-overlays
  python3 "$UI_HELPER" screencap smoke-screenshots-out/05-ramadan-prep-hub.png

  adb shell input tap "$((w * 38 / 100))" "$((h * 96 / 100))"
  python3 "$UI_HELPER" tap-desc "محبو محمد" || true
  sleep 2
  python3 "$UI_HELPER" dismiss-overlays
  tap_home_salawat
  python3 "$UI_HELPER" screencap smoke-screenshots-out/06-home-counter-tapped.png

  adb shell input tap "$((w * 62 / 100))" "$((h * 96 / 100))"
  sleep 1
  python3 "$UI_HELPER" tap-text "المصحف" || \
    adb shell input swipe "$((w * 50 / 100))" "$((h * 75 / 100))" "$((w * 50 / 100))" "$((h * 25 / 100))" 400
  sleep 2
  python3 "$UI_HELPER" dismiss-overlays
  python3 "$UI_HELPER" screencap smoke-screenshots-out/07-mushaf-or-challenges.png

  python3 "$UI_HELPER" tap-desc "محبو محمد" || true
  sleep 2
  python3 "$UI_HELPER" dismiss-overlays
  python3 "$UI_HELPER" assert-not-onboarding

  enable_smoke_receivers
  echo "=== Post-walk settle before logcat ==="
  sleep 10
}

echo "=== Smoke upgrade path: install previous-release.apk (baseline) ==="
[ -f previous-release-ref.txt ] && cat previous-release-ref.txt

wait_for_emulator_idle
adb logcat -c
adb install -r previous-release.apk
log_installed_version "after-previous-install"
PREV_CODE=$(adb shell dumpsys package tools.mo3ta.salo | grep -m1 'versionCode=' | sed -n 's/.*versionCode=\([0-9][0-9]*\).*/\1/p')
PREV_CODE=${PREV_CODE:-0}

adb shell pm grant tools.mo3ta.salo android.permission.POST_NOTIFICATIONS 2>/dev/null || true

echo "=== Baseline: complete onboarding to real home ==="
disable_smoke_receivers
mkdir -p smoke-screenshots-out
TEST_APK=app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
if [ -f "$TEST_APK" ]; then
  adb install -r "$TEST_APK"
  adb shell am instrument -w \
    -e class tools.mo3ta.salo.smoke.OnboardingDismissTest#completeOnboardingToHome \
    tools.mo3ta.salo.test/androidx.test.runner.AndroidJUnitRunner
  pull_instrumentation_screenshots
  python3 "$UI_HELPER" assert-not-onboarding
else
  launch_main_activity
  python3 "$UI_HELPER" complete-onboarding
  sleep 3
  python3 "$UI_HELPER" dismiss-overlays
  python3 "$UI_HELPER" screencap smoke-screenshots-out/00-baseline-pre-assert.png
  python3 "$UI_HELPER" assert-not-onboarding
fi
launch_main_activity
python3 "$UI_HELPER" screencap smoke-screenshots-out/01-old-home-after-onboarding.png
tap_home_salawat
python3 "$UI_HELPER" screencap smoke-screenshots-out/02-old-home-tapped.png
enable_smoke_receivers

echo "=== Upgrade install: current release APK over baseline (persisted app data) ==="
adb install -r "$APP_APK"
log_installed_version "after-upgrade-install"
NEW_CODE=$(adb shell dumpsys package tools.mo3ta.salo | grep -m1 'versionCode=' | sed -n 's/.*versionCode=\([0-9][0-9]*\).*/\1/p')
NEW_CODE=${NEW_CODE:-0}
if [ "$NEW_CODE" -le "$PREV_CODE" ] && [ "$PREV_CODE" -gt 0 ]; then
  echo "::error::versionCode did not increase after upgrade ($PREV_CODE -> $NEW_CODE)"
  exit 1
fi

echo "=== Post-upgrade smoke walk ==="
post_upgrade_smoke_walk
adb logcat -d -t 12000 > logcat-smoke.txt

if grep 'FATAL EXCEPTION' logcat-smoke.txt | grep -q tools.mo3ta.salo; then
  echo "::error::FATAL EXCEPTION in logcat for tools.mo3ta.salo"
  grep -A20 'FATAL EXCEPTION' logcat-smoke.txt | tail -40
  exit 1
fi
if grep -E 'ANR in tools\.mo3ta\.salo' logcat-smoke.txt | grep -q 'Input dispatching timed out'; then
  echo "::error::ANR in logcat for tools.mo3ta.salo"
  grep -A15 'ANR in tools.mo3ta.salo' logcat-smoke.txt | tail -30
  exit 1
fi
if ! adb shell pidof tools.mo3ta.salo >/dev/null; then
  echo "::error::App process not running after smoke walk"
  exit 1
fi

echo "=== Release smoke walk completed successfully ==="