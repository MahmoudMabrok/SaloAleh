#!/usr/bin/env bash
# Runs on CI inside android-emulator-runner (one process — do not split across workflow lines).
set -euo pipefail

APP_APK=app/build/outputs/apk/release/app-release.apk
TEST_APK=app/build/outputs/apk/androidTest/release/app-release-androidTest.apk
RUNNER=tools.mo3ta.salo.test/androidx.test.runner.AndroidJUnitRunner

run_instrumented() {
  local out
  out=$(adb shell am instrument -w -r -e class "$1" "$RUNNER" 2>&1) || {
    echo "$out"
    return 1
  }
  echo "$out"
  if echo "$out" | grep -qE 'Process crashed|INSTRUMENTATION_RESULT: .*Error'; then
    echo "::error::Instrumentation failed for $1"
    return 1
  fi
  if ! echo "$out" | grep -q 'OK ('; then
    echo "::error::No passing tests reported for $1"
    return 1
  fi
}

adb logcat -c
adb install previous-release.apk
adb shell am start -n tools.mo3ta.salo/.MainActivity
sleep 5
adb install -t "$TEST_APK"
run_instrumented tools.mo3ta.salo.smoke.UpgradePopulationTest
adb install -r "$APP_APK"
adb shell am start -n tools.mo3ta.salo/.MainActivity
sleep 3
run_instrumented tools.mo3ta.salo.smoke.ReleaseSmokeWalkTest
adb logcat -d > logcat-smoke.txt
if grep -E 'FATAL EXCEPTION|ANR in tools\.mo3ta\.salo' logcat-smoke.txt | grep -q .; then
  echo "::error::Fatal logcat entries for tools.mo3ta.salo"
  tail -300 logcat-smoke.txt
  exit 1
fi
if ! adb shell pidof tools.mo3ta.salo >/dev/null; then
  echo "::error::App process not running after smoke walk"
  exit 1
fi