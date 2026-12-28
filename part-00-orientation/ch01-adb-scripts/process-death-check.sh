#!/usr/bin/env bash
# Chapter 0.1.3: check that a screen survives process death.
# Usage: ./process-death-check.sh com.example.shop .CheckoutActivity
set -euo pipefail
PKG=${1:?package name, for example com.example.shop}
ACTIVITY=${2:?activity name, for example .CheckoutActivity}

adb shell am start -n "$PKG/$ACTIVITY"
read -rp "Fill in the form, then press Enter. "

adb shell input keyevent HOME
sleep 2
adb shell am kill "$PKG"                      # keeps the saved state, unlike force-stop
sleep 1
if adb shell pidof "$PKG" > /dev/null; then echo "Still running"; exit 1; fi

read -rp "Reopen the app from Recents. Is the form still filled in? (y/n) " answer
[[ "$answer" == "y" ]] && echo "PASS" || { echo "FAIL"; exit 1; }
