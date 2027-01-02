#!/bin/bash
# Compiles swift/main.swift against the framework, and runs it on an iPhone simulator.
# Needs a Mac with Xcode. Usage: ./run.sh [arguments for the Swift program]
set -euo pipefail
cd "$(dirname "$0")"
module=$(basename "$PWD")
(cd ../.. && ./gradlew -q ":part-19-kmp:$module:linkDebugFrameworkIosSimulatorArm64")
xcrun --sdk iphonesimulator swiftc swift/main.swift \
  -target arm64-apple-ios16.0-simulator -swift-version 5 \
  -F build/bin/iosSimulatorArm64/debugFramework -framework KitchenKit \
  -lsqlite3 -lc++ -Xlinker -dead_strip -o build/kitchen-demo
phone=${PHONE:-iPhone 17}
xcrun simctl bootstatus "$phone" -b > /dev/null
xcrun simctl spawn "$phone" "$PWD/build/kitchen-demo" "$@"
