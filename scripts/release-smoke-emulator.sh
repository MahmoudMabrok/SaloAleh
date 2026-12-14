#!/usr/bin/env bash
# Runs on CI inside android-emulator-runner (one process — do not split across workflow lines).
set -euo pipefail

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
}

APP_APK=current-release.apk
if [ ! -f "$APP_APK" ]; then
  APP_APK=app/build/outputs/apk/release/app-release.apk
fi
TEST_APK=app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
RUNNER=tools.mo3ta.salo.test/androidx.test.runner.AndroidJUnitRunner

log_installed_version() {
  local label=$1
  echo "=== Installed package ($label) ==="
  adb shell dumpsys package tools.mo3ta.salo | grep -E 'versionCode=|versionName=' | head -n2 || true
}

run_instrumented() {
  local out
  # Cap each test so a stuck UiAutomator wait cannot burn the whole job timeout.
  set +e
  out=$(timeout 600 adb shell am instrument -w -r -e class "$1" "$RUNNER" 2>&1)
  code=$?
  set -e
  if [ "$code" -ne 0 ]; then
    echo "$out"
    if [ "$code" -eq 124 ]; then
      echo "::error::Instrumentation timed out (600s) for $1"
    fi
    return 1
  fi
  echo "$out"
  if echo "$out" | grep -qE 'Process crashed|shortMsg=.*[Ff]ail|INSTRUMENTATION_CODE: -1|FAILURES!!!'; then
    echo "::error::Instrumentation failed for $1"
    adb logcat -d | tail -200
    return 1
  fi
}

disable_smoke_receivers() {
  adb shell pm disable tools.mo3ta.salo/.notification.NotificationRescheduleReceiver 2>/dev/null || true
  adb shell pm disable tools.mo3ta.salo/com.google.firebase.iid.FirebaseInstanceIdReceiver 2>/dev/null || true
}

enable_smoke_receivers() {
  adb shell pm enable tools.mo3ta.salo/.notification.NotificationRescheduleReceiver 2>/dev/null || true
  adb shell pm enable tools.mo3ta.salo/com.google.firebase.iid.FirebaseInstanceIdReceiver 2>/dev/null || true
}

pull_screenshots() {
  mkdir -p smoke-screenshots-out
  REMOTE=$(adb shell 'ls -d /sdcard/Android/data/tools.mo3ta.salo/files/smoke-screenshots 2>/dev/null' | tr -d '\r' || true)
  if [ -n "$REMOTE" ]; then
    adb pull "$REMOTE/." smoke-screenshots-out/ || true
  fi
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
# Seed light local activity on the baseline APK without UiAutomator (avoids BOOT_COMPLETED ANRs on CI).
adb shell am start -n tools.mo3ta.salo/.MainActivity
sleep 12
# Best-effort onboarding / dialog dismiss (RTL skip often top-start).
for xy in "200 220" "880 220" "540 2100" "540 2000"; do
  set -- $xy
  adb shell input tap "$1" "$2"
  sleep 0.35
done
w=$(adb shell wm size | tr -d '\r' | awk -F'[:x ]' '{print $(NF-1)}')
h=$(adb shell wm size | tr -d '\r' | awk -F'[:x ]' '{print $NF}')
[ -z "$w" ] && w=1080
[ -z "$h" ] && h=2340
for _ in 1 2 3 4 5; do
  adb shell input tap 540 "$((h * 42 / 100))" 2>/dev/null || adb shell input tap "$((w / 2))" "$((h * 42 / 100))"
  sleep 0.4
done
adb shell input keyevent KEYCODE_HOME
sleep 2
adb install -t "$TEST_APK"

echo "=== Upgrade install: current release APK over baseline ==="
adb install -r "$APP_APK"
log_installed_version "after-upgrade-install"
NEW_CODE=$(adb shell dumpsys package tools.mo3ta.salo | grep -m1 'versionCode=' | sed -n 's/.*versionCode=\([0-9][0-9]*\).*/\1/p')
NEW_CODE=${NEW_CODE:-0}
if [ "$NEW_CODE" -le "$PREV_CODE" ] && [ "$PREV_CODE" -gt 0 ]; then
  echo "::error::versionCode did not increase after upgrade ($PREV_CODE -> $NEW_CODE)"
  exit 1
fi

adb shell am force-stop tools.mo3ta.salo
sleep 3
run_instrumented tools.mo3ta.salo.smoke.ReleaseSmokeWalkTest

if ! adb shell pidof tools.mo3ta.salo >/dev/null; then
  echo "::error::App process not running after smoke walk"
  exit 1
fi

pull_screenshots
adb logcat -d -t 8000 > logcat-smoke.txt

if grep 'FATAL EXCEPTION' logcat-smoke.txt | grep -q tools.mo3ta.salo; then
  echo "::error::FATAL EXCEPTION in logcat for tools.mo3ta.salo"
  grep -A20 'FATAL EXCEPTION' logcat-smoke.txt | tail -40
  exit 1
fi
# Foreground ANR only (skip background JobScheduler noise on slow emulators).
if grep -E 'ANR in tools\.mo3ta\.salo' logcat-smoke.txt | grep -q 'Input dispatching timed out'; then
  echo "::error::ANR in logcat for tools.mo3ta.salo"
  grep -A15 'ANR in tools.mo3ta.salo' logcat-smoke.txt | tail -30
  exit 1
fi
if ! adb shell pidof tools.mo3ta.salo >/dev/null; then
  echo "::error::App process not running after smoke walk"
  exit 1
fi