#!/bin/bash
# Asks a running emulator what the system does with services and receivers. Usage: ./probe.sh restart|background|timeouts|receiver|quota
# First: ./gradlew :part-04-components:ch05-examples:installDebug
# The time limits of an emulator can be longer than those of a phone: adb shell getprop ro.hw_timeout_multiplier
ADB=${ADB:-adb}; APP=com.androidaccelerator.p04.ch05
say() { echo; echo "== $1"; }
log() { sleep "${1:-2}"; $ADB logcat -d -v time -s Backstage AndroidRuntime:E ActivityManager:E | grep -vE "beginning of|^\s*$|\tat |E/ActivityManager.*(CPU|%|Load|IO|---)" | cut -c7-300; $ADB logcat -c; }
fresh() { $ADB shell am force-stop $APP; $ADB logcat -c; $ADB shell am start -W -n $APP/.MainActivity >/dev/null; sleep 1; }
remote() { $ADB shell am broadcast -n $APP/.Remote --es do "$1" ${2:+--es target "$2"} "${@:3}" >/dev/null; }
background() { $ADB shell input keyevent KEYCODE_HOME; sleep 12; $ADB shell am make-uid-idle $APP; $ADB logcat -c; }

case $1 in
restart)
  for s in StickyService RedeliverService NotStickyService; do
    say "$s: start with file=song.mp3, then the process dies"; fresh; remote start $s --es file song.mp3; sleep 1; remote die; log 8
  done ;;
background)
  say "the app isn't visible any more: startService()"; fresh; background; remote start StartedService; log
  say "the same with startForegroundService()"; fresh; background; remote startForeground UploadService; log 4 ;;
timeouts)
  say "startForegroundService() without startForeground()"; fresh; remote startForeground ForgetfulService; log 40 ;;
receiver)
  say "a receiver blocks, broadcast with FLAG_RECEIVER_FOREGROUND"; fresh; remote broadcast SlowReceiver --el ms 45000 --ei flags 268435456; log 40; $ADB logcat -b events -d -v time -s am_anr | tail -1 | cut -c7-300
  say "goAsync(), and nobody calls finish()"; fresh; remote broadcast AsyncReceiver --ez forget true --ei flags 268435456; log 40; $ADB logcat -b events -d -v time -s am_anr | tail -1 | cut -c7-300 ;;
quota)
  say "dataSync, limit set to 15 seconds: polite and stubborn"
  for s in ${SERVICES:-UploadService StubbornUploadService}; do
    $ADB shell device_config put activity_manager data_sync_fgs_timeout_duration 15000; fresh; remote startForeground $s; sleep 1; $ADB shell input keyevent KEYCODE_HOME; log 40; done
  $ADB shell device_config delete activity_manager data_sync_fgs_timeout_duration ;;
esac
$ADB shell am force-stop $APP
