#!/bin/sh
# Builds libcrumble.so. The results are checked in, so you only need this (and the NDK) if you change crumble.c.
#   ANDROID_NDK=<sdk>/ndk/<version> sh build.sh
# The app gets the small library. The big one with the names stays in symbols/, for reading tombstones:
#   $ANDROID_NDK/ndk-stack -sym symbols/arm64-v8a -dump tombstone.txt
set -e
cd "$(dirname "$0")"
bin=$(echo "$ANDROID_NDK"/toolchains/llvm/prebuilt/*/bin)
for abi in arm64-v8a:aarch64 x86_64:x86_64; do
  name=${abi%%:*}; mkdir -p "symbols/$name" "../src/main/jniLibs/$name"
  "$bin/${abi##*:}-linux-android31-clang" -shared -fPIC -O1 -g -fno-inline crumble.c -o "symbols/$name/libcrumble.so" \
    -Wl,-z,max-page-size=16384 -Wl,--build-id=sha1 -ffile-prefix-map="$PWD"=native -ffile-prefix-map="$ANDROID_NDK"=ndk
  "$bin/llvm-strip" --strip-unneeded "symbols/$name/libcrumble.so" -o "../src/main/jniLibs/$name/libcrumble.so"
done
ls -l symbols/*/*.so ../src/main/jniLibs/*/*.so
