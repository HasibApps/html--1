#!/usr/bin/env bash
set -uo pipefail
APK=app/build/outputs/apk/debug/app-debug.apk
BT="$ANDROID_HOME/build-tools/35.0.0"
{
  echo "### APK check"
  echo '```'
  ls -l "$APK"
  "$BT/aapt2" dump badging "$APK" 2>/dev/null | head -8
  echo '--- permissions ---'
  "$BT/aapt2" dump permissions "$APK" 2>/dev/null | head -10
  echo '--- contents ---'
} > /tmp/r.md
python3 tools/apk_list.py "$APK" >> /tmp/r.md
echo '```' >> /tmp/r.md
cat /tmp/r.md
gh issue comment 1 --repo "$GITHUB_REPOSITORY" --body-file /tmp/r.md || true
