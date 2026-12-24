#!/usr/bin/env bash
set -euo pipefail
# Run only on the freshly booted virtual device created for this job.
[[ "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = "1" ]] || exit 2
adb install -t app/build/outputs/apk/debug/app-debug.apk
adb install -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
# Only configure the two test components on an empty, disposable hosted emulator.
[[ "${GITHUB_ACTIONS:-}" = "true" && "${RUNNER_ENVIRONMENT:-}" = "github-hosted" ]] || exit 2
adb install -t fixture/build/outputs/apk/debug/fixture-debug.apk
adb shell pm grant dev.justtalk android.permission.RECORD_AUDIO
adb shell pm grant dev.justtalk.fixture android.permission.RECORD_AUDIO
adb shell pm grant dev.justtalk android.permission.POST_NOTIFICATIONS
adb shell settings put secure voice_recognition_service dev.justtalk.fixture/dev.justtalk.fixture.CannedSpeech
# Starting instrumentation force-stops the target. Wait until its Activity is alive.
adb shell am instrument -w -e fixture 1 -e pace "${PACE:-0}" dev.justtalk.test/dev.justtalk.Smoke >result.txt &
test_pid=$!
for i in {1..80}; do
    kill -0 "$test_pid" 2>/dev/null || break
    if adb shell run-as dev.justtalk ls files/ui-test/ready >/dev/null 2>&1; then break; fi
    sleep 0.35
done
adb shell settings put secure enabled_accessibility_services dev.justtalk/dev.justtalk.BubbleService
adb shell settings put secure accessibility_enabled 1
sleep 1
adb shell dumpsys accessibility | grep -iE "dev.justtalk|Bound services|Enabled services" | head -12 || true
wait "$test_pid"
cat result.txt
if ! grep -q JUST_TALK_SMOKE_OK result.txt || ! grep -q JUST_TALK_FIXTURE_OK result.txt; then
    adb logcat -b crash -d -t 120
    adb logcat -d -t 2100 | grep -Ei "dev.justtalk|recognitionservice|accessibility(inputmethod|manager|service)" | cut -c 1-270 | tail -85 || true
    exit 1
fi
mkdir -p screens
for name in home bubble tools history night; do
    adb exec-out run-as dev.justtalk cat "files/ui-test/$name.png" > "screens/$name.png"
    test -s "screens/$name.png"
done
# Small previews from the empty emulator profile for code review.
for name in home bubble; do
    echo "Begin preview $name"
    adb exec-out run-as dev.justtalk cat "files/ui-test/$name.jpg" | base64 -w 4000
    echo
    echo "End preview $name"
done
