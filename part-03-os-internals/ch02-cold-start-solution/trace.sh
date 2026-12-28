#!/bin/sh
# Records a cold start. Open the result in https://ui.perfetto.dev
set -e
app=com.androidaccelerator.p03.ch02.bakery
file=/data/misc/perfetto-traces/cold-start.pftrace
adb shell am force-stop $app
adb shell perfetto --background-wait -o $file -t 6s -b 64mb --app $app \
  sched freq am wm view gfx dalvik binder_driver res
adb shell am start -W -n $app/.MainActivity
sleep 7
adb exec-out cat $file > cold-start.pftrace
ls -l cold-start.pftrace
