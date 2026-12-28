#!/bin/sh
# Median of 11 cold starts of the installed release build.
#   sh measure.sh            as it was installed
#   sh measure.sh verify     nothing compiled in advance
#   sh measure.sh speed      everything compiled in advance
app=com.androidaccelerator.p03.ch05.menu
[ -n "$1" ] && adb shell cmd package compile -m "$1" -f $app > /dev/null
adb shell dumpsys package dexopt | grep -A 3 "\[$app\]" | grep -o "status=[a-z-]*"
adb logcat -c
for i in 1 2 3 4 5 6 7 8 9 10 11; do
  adb shell am force-stop $app; sleep 1
  adb shell am start -W -n $app/.MainActivity | grep TotalTime
done | awk '{print $2}' | sort -n | sed -n 6p | sed 's/^/whole start, ms:       /'
adb logcat -d -s FirstLaunch | sed -n 's/.*after \([0-9]*\) ms/\1/p' | sort -n | sed -n 6p | sed 's/^/reading the menu, ms:  /'
