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

APP_APK=app/build/outputs/apk/release/app-release.apk
TEST_APK=app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
RUNNER=tools.mo3ta.salo.test/androidx.test.runner.AndroidJUnitRunner

log_installed_version() {
  local label=$1
  echo "=== Installed package ($label) ==="
  adb shell dumpsys package tools.mo3ta.salo | grep -E 'versionCode=|versionName=' | head -n2 || true
}

run_instrumented() {
  local out
  out=$(adb shell am instrument -w -r -e class "$1" "$RUNNER" 2>&1) || {
    echo "$out"
    return 1
  }
  echo "$out"
  if echo "$out" | grep -qE 'Process crashed|shortMsg=.*[Ff]ail|INSTRUMENTATION_CODE: -1|FAILURES!!!'; then
    echo "::error::Instrumentation failed for $1"
    adb logcat -d | tail -200
    return 1
  fi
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
PREV_CODE=$(adb shell dumpsys package tools.mo3ta.salo | grep versionCode= | head -n1 | tr -d -c '0-9' || echo 0)

adb shell pm grant tools.mo3ta.salo android.permission.POST_NOTIFICATIONS 2>/dev/null || true
adb install -t "$TEST_APK"
run_instrumented tools.mo3ta.salo.smoke.UpgradePopulationTest

echo "=== Upgrade install: current release APK over baseline ==="
adb install -r "$APP_APK"
log_installed_version "after-upgrade-install"
NEW_CODE=$(adb shell dumpsys package tools.mo3ta.salo | grep versionCode= | head -n1 | tr -d -c '0-9' || echo 0)
if [ "$NEW_CODE" -le "$PREV_CODE" ] && [ "$PREV_CODE" -gt 0 ]; then
  echo "::error::versionCode did not increase after upgrade ($PREV_CODE -> $NEW_CODE)"
  exit 1
fi

adb shell am start -n tools.mo3ta.salo/.MainActivity
sleep 5
run_instrumented tools.mo3ta.salo.smoke.ReleaseSmokeWalkTest

pull_screenshots
adb logcat -d > logcat-smoke.txt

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