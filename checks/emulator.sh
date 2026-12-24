#!/usr/bin/env bash
set -euo pipefail
# Run only on the freshly booted virtual device created for this job.
[[ "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" = "1" ]] || exit 2
adb install -t app/build/outputs/apk/debug/app-debug.apk
adb install -t app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb shell am instrument -w dev.justtalk.test/dev.justtalk.Smoke | tee result.txt
if ! grep -q JUST_TALK_SMOKE_OK result.txt; then
    adb logcat -b crash -d -t 120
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
