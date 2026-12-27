#!/bin/bash
# Stage built APK into release/ and package the source archive; print SHA-256.
# Usage: scripts/rel-package.sh <versionName> <versionCode>
set -eu
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
VN="$1"; VC="$2"
cd "$ROOT"
mkdir -p release
cp build/apk/idroid.apk "release/idroid-${VN}-code${VC}.apk"
rm -f "release/iDroid-Plus-source-${VN}-code${VC}.zip"
zip -rq "release/iDroid-Plus-source-${VN}-code${VC}.zip" . \
  -x 'build/*' 'work/*' '.git/*' 'release/*' \
  '__pycache__/' '*/__pycache__/' '__pycache__/*' '*/__pycache__/*' '*.pyc' \
  'scripts/watch-soft-build.sh' 'scripts/start-soft-watch.sh' '*.pid' '*.log'
sha256sum "release/idroid-${VN}-code${VC}.apk" "release/iDroid-Plus-source-${VN}-code${VC}.zip"
ls -l "release/idroid-${VN}-code${VC}.apk" "release/iDroid-Plus-source-${VN}-code${VC}.zip"
