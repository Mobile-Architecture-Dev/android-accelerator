#!/bin/sh
# Records five seconds of one case: ./record.sh A
# Install the app first: ./gradlew :part-05-views:ch03-detective-solution:installDebug
CASE=${1:-A}
ADB=${ADB:-adb}
APP=com.androidaccelerator.p05.ch03.detective
$ADB shell am force-stop $APP
$ADB shell am start -W -n $APP/.CaseActivity --es case "$CASE" > /dev/null
sleep 1
$ADB shell perfetto --txt -c - -o /data/misc/perfetto-traces/case.pftrace <<CONFIG
duration_ms: 5000
buffers { size_kb: 65536 }
data_sources { config { name: "android.surfaceflinger.frametimeline" } }
data_sources { config { name: "linux.process_stats" } }
data_sources { config { name: "linux.ftrace" ftrace_config {
  ftrace_events: "sched/sched_switch"
  atrace_categories: "gfx" atrace_categories: "view" atrace_categories: "dalvik"
  atrace_apps: "$APP"
} } }
CONFIG
$ADB exec-out cat /data/misc/perfetto-traces/case.pftrace > "case-$CASE.pftrace"
$ADB shell am force-stop $APP
echo "case-$CASE.pftrace is ready. Open it on https://ui.perfetto.dev"
