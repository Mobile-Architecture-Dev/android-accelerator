#!/bin/sh
# Builds libbaggage.so twice: once for 4 KB pages, and once for 16 KB pages.
# The results are checked in, so you only need this (and the NDK) if you change baggage.c.
#   ANDROID_NDK=<sdk>/ndk/<version> sh build.sh
set -e
cd "$(dirname "$0")"
bin=$(echo "$ANDROID_NDK"/toolchains/llvm/prebuilt/*/bin)
for page in 4 16; do
  for abi in arm64-v8a:aarch64 x86_64:x86_64; do
    out=../src/align${page}k/jniLibs/${abi%%:*}
    mkdir -p "$out"
    "$bin/${abi##*:}-linux-android26-clang" -shared -fPIC -Os -s baggage.c -o "$out/libbaggage.so" \
      -Wl,-z,max-page-size=$((page * 1024)) -Wl,-z,common-page-size=4096
    echo "$out: $("$bin/llvm-readelf" -lW "$out/libbaggage.so" | awk '/LOAD/ {print $NF}' | sort -u)"
  done
done
