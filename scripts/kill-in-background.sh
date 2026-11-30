#!/bin/sh
# Show the PID, send the app to the background, kill it the way low memory would, and show it's gone.
pkg=dev.shipit.processdeathsavedstate.broken
echo "\$ adb shell pidof $pkg"; adb shell pidof $pkg
echo "\$ adb shell input keyevent KEYCODE_HOME"; adb shell input keyevent KEYCODE_HOME
sleep 2
echo "\$ adb shell am kill $pkg"; adb shell am kill $pkg
sleep 1
echo "\$ adb shell pidof $pkg"; adb shell pidof $pkg || echo "(no process)"
