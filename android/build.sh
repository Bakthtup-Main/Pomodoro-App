#!/bin/bash
# Builds Pomodoro-App.apk from the web files.
# Needs (Ubuntu): apt install aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 openjdk-17-jdk zip
# Needs: KEYSTORE=/path/to/release.keystore KEYSTORE_PASS_FILE=/path/to/password.txt
set -euo pipefail
cd "$(dirname "$0")"
: "${KEYSTORE:?set KEYSTORE}" "${KEYSTORE_PASS_FILE:?set KEYSTORE_PASS_FILE}"
VERSION_CODE="${VERSION_CODE:-4}"
VERSION_NAME="${VERSION_NAME:-1.1}"
JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
OUT="$(mktemp -d)"
mkdir -p "$OUT/assets" "$OUT/classes"
cp ../index.html ../manifest.webmanifest ../icon-bw-192.png "$OUT/assets/"

aapt2 compile --dir res -o "$OUT/res.zip"
aapt2 link -o "$OUT/unsigned.apk" -I "$JAR" --manifest AndroidManifest.xml -A "$OUT/assets" \
  --min-sdk-version 24 --target-sdk-version 34 \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" "$OUT/res.zip"
javac -nowarn --release 8 -classpath "$JAR" -d "$OUT/classes" java/io/github/bakthtup/pomodoro/*.java
dalvik-exchange --dex --min-sdk-version=24 --output="$OUT/classes.dex" "$OUT/classes"
(cd "$OUT" && zip -q unsigned.apk classes.dex)
zipalign -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
apksigner sign --v4-signing-enabled false --ks "$KEYSTORE" --ks-pass "file:$KEYSTORE_PASS_FILE" --out ../Pomodoro-App.apk "$OUT/aligned.apk"
apksigner verify ../Pomodoro-App.apk
echo "Built Pomodoro-App.apk"
