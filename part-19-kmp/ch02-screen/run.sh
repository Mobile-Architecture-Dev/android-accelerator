#!/bin/bash
# Builds a small iPhone app around the shared screen, and starts it on a simulator.
# Needs a Mac with Xcode. There is no Xcode project, so that you can see all the steps.
set -euo pipefail
cd "$(dirname "$0")"
(cd ../.. && ./gradlew -q :part-19-kmp:ch02-screen:linkDebugFrameworkIosSimulatorArm64)
id=com.androidaccelerator.menu
app=build/Menu.app
rm -rf "$app" && mkdir -p "$app"
xcrun --sdk iphonesimulator swiftc swift/App.swift -parse-as-library \
  -target arm64-apple-ios16.0-simulator -swift-version 5 \
  -F build/bin/iosSimulatorArm64/debugFramework -framework MenuScreen \
  -lsqlite3 -lc++ -Xlinker -dead_strip -o "$app/Menu"
plutil -create xml1 "$app/Info.plist"
plutil -insert CFBundleIdentifier -string "$id" "$app/Info.plist"
plutil -insert CFBundleExecutable -string Menu "$app/Info.plist"
plutil -insert CFBundlePackageType -string APPL "$app/Info.plist"
plutil -insert UILaunchScreen -dictionary "$app/Info.plist"
plutil -insert CADisableMinimumFrameDurationOnPhone -bool true "$app/Info.plist"
codesign --force --sign - "$app"
phone=${PHONE:-iPhone 17}
xcrun simctl bootstatus "$phone" -b > /dev/null
xcrun simctl install "$phone" "$app"
xcrun simctl launch "$phone" "$id"
