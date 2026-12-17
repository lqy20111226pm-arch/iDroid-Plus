#!/bin/bash
set -u
REPO=/home/user/Doubao/chats/38456567133729026/iDroid
LOG="$REPO/build/gpu/soft/detached.log"

mkdir -p "$REPO/build/gpu/soft"

if pgrep -f 'watch-soft-build.sh' >/dev/null; then
    exit 0
fi

setsid -f bash "$REPO/scripts/watch-soft-build.sh" >> "$LOG" 2>&1
