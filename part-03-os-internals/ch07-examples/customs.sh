#!/bin/sh
# Shows the APK to the "customs officer" (the installer) in seven conditions, and prints the answers.
# Needs a running device or emulator, and ANDROID_HOME. Installs and removes only this example app.
#   ./gradlew :part-03-os-internals:ch07-examples:assembleDebug && sh customs.sh
cd "$(dirname "$0")" || exit 1
tools=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
app=com.androidaccelerator.p03.ch07
apk=$PWD/build/outputs/apk/align16k/debug/ch07-examples-align16k-debug.apk
old=$PWD/build/outputs/apk/align4k/debug/ch07-examples-align4k-debug.apk
work=$(mktemp -d); trap 'rm -rf "$work"' EXIT; cd "$work" || exit 1

key() { keytool -genkeypair -keystore "$1.jks" -alias k -storepass secret -keyalg RSA -dname "CN=$1" 2>/dev/null; }
sign() { "$tools/apksigner" sign --ks "$1.jks" --ks-pass pass:secret "$2"; }
try() { printf '%-34s' "$1"; shift; "$@" 2>&1 | grep -o 'Success\|INSTALL_[A-Z_]*\|requires the resources.arsc[^]]*' | head -1; }

key owner; key stranger
cp "$apk" good.apk; sign owner good.apk
adb uninstall $app >/dev/null 2>&1

try "1 signed, all fine" adb install good.apk
try "2 update, same key" adb install -r good.apk

cp "$apk" other.apk; sign stranger other.apk
try "3 update, other key" adb install -r other.apk

cp good.apk tampered.apk; printf 'X' | dd of=tampered.apk bs=1 seek=300000 conv=notrunc 2>/dev/null
try "4 one byte changed" adb install -r tampered.apk

"$tools/zipalign" -f -P 16 4 "$apk" unsigned.apk      # writes a new ZIP, without the signing block
try "5 not signed" adb install -r unsigned.apk

unzip -q good.apk resources.arsc; cp good.apk packed.apk; zip -q -d packed.apk resources.arsc; zip -q -9 packed.apk resources.arsc
"$tools/zipalign" -f -P 16 4 packed.apk compressed.apk; sign owner compressed.apk
try "6 resources.arsc is compressed" adb install -r compressed.apk

cp "$old" older.apk; sign owner older.apk
try "7 an older version" adb install -r older.apk
adb uninstall $app >/dev/null 2>&1
