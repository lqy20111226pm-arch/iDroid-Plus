#!/bin/bash
set -u

REPO=/home/user/Doubao/chats/38456567133729026/iDroid
BUILD="$REPO/build/gpu/soft/build"
DRIVER="$REPO/build/gpu/driver"
LOG="$REPO/build/gpu/soft/ninja.log"
STATUS="$REPO/build/gpu/soft/build.status"

export PATH=/home/user/jdk17/bin:$PATH
export ANDROID_HOME=/home/user/android-sdk
export ANDROID_NDK=/home/user/android-sdk/ndk/android-ndk-r29

mkdir -p "$DRIVER"
[ -e "$BUILD/.ninja_log" ] || touch "$BUILD/.ninja_log"

while true; do
    if [ -f "$DRIVER/libvk_swiftshader.so" ] && [ -f "$DRIVER/vk_swiftshader_icd.json" ]; then
        echo SUCCESS > "$STATUS"
        exit 0
    fi

    if pgrep -f 'ninja -j5 -C .*vk_swiftshader' >/dev/null; then
        exit 0
    fi

    if grep -Eq 'FAILED:|error:|undefined reference|ld: error' "$LOG"; then
        echo FAIL:source > "$STATUS"
        exit 1
    fi

    if ninja -j5 -C "$BUILD" vk_swiftshader >> "$LOG" 2>&1; then
        cp "$BUILD/Android/libvk_swiftshader.so" "$DRIVER/libvk_swiftshader.so"
        cp "$BUILD/Android/vk_swiftshader_icd.json" "$DRIVER/vk_swiftshader_icd.json"
        echo SUCCESS > "$STATUS"
        exit 0
    fi

    code=$?
    if grep -Eq 'FAILED:|error:|undefined reference|ld: error' "$LOG"; then
        echo FAIL:source:$code > "$STATUS"
        exit "$code"
    fi

    echo FAIL:interrupted:$code > "$STATUS"
done
