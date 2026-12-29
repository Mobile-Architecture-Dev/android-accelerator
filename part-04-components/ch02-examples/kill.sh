#!/bin/bash
# Asks a running emulator which marks survive. Usage: ./kill.sh   (first: ./gradlew :part-04-components:ch02-examples:installDebug)
ADB=${ADB:-adb}; APP=com.androidaccelerator.p04.ch02
say() { echo; echo "== $1"; }
marks() { sleep 2; $ADB logcat -d -v raw -s Survival; $ADB logcat -c; }
start() { $ADB shell am start -W -n $APP/.SurvivalScreen -a android.intent.action.MAIN -c android.intent.category.LAUNCHER >/dev/null; }

$ADB shell settings put system accelerometer_rotation 0; $ADB shell settings put system user_rotation 0; $ADB shell cmd uimode night no >/dev/null
$ADB shell am force-stop $APP; $ADB logcat -c
say "first start";                       start; marks
say "rotation";                          $ADB shell settings put system user_rotation 1; marks
say "back to portrait";                  $ADB shell settings put system user_rotation 0; marks
say "dark mode";                         $ADB shell cmd uimode night yes >/dev/null; marks
say "font scale";                        $ADB shell settings put system font_scale 1.3; marks
say "process death: Home, am kill, return"
$ADB shell input keyevent KEYCODE_HOME; sleep 2; $ADB shell am kill $APP; sleep 1; start; marks
say "the user finishes the screen, and starts again"
$ADB shell input keyevent KEYCODE_BACK; sleep 1; start; marks
$ADB shell settings put system font_scale 1.0; $ADB shell cmd uimode night no >/dev/null; $ADB shell am force-stop $APP
