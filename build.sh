#!/bin/bash
set -e
cd "$(dirname "$0")"
export JAVA_HOME="$PWD/tools/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$PWD/tools/sdk/build-tools/34.0.0"
AJAR="$PWD/tools/sdk/platforms/android-34/android.jar"
rm -rf build && mkdir -p build/classes build/dex
cp www/index.html android/assets/index.html
"$BT/aapt2" compile --dir android/res -o build/res.zip
"$BT/aapt2" link -o build/unsigned.apk -I "$AJAR" --manifest android/AndroidManifest.xml -A android/assets build/res.zip --auto-add-overlay
"$JAVA_HOME/bin/javac" -source 17 -target 17 -cp "$AJAR" -d build/classes android/src/com/evoker/codingapp/MainActivity.java
"$BT/d8" --lib "$AJAR" --output build/dex build/classes/com/evoker/codingapp/*.class
cd build/dex && zip -q ../unsigned.apk classes.dex && cd ../..
"$BT/zipalign" -f 4 build/unsigned.apk build/aligned.apk
if [ ! -f release.keystore ]; then
  PASS=$(head -c 18 /dev/urandom | base64 | tr -dc 'A-Za-z0-9' | head -c 20)
  printf 'KEYSTORE_PASSWORD=%s\nKEY_ALIAS=codingapp\nKEY_PASSWORD=%s\n' "$PASS" "$PASS" > keystore-private.txt
  chmod 600 keystore-private.txt
  "$JAVA_HOME/bin/keytool" -genkeypair -keystore release.keystore -alias codingapp \
    -keyalg RSA -keysize 2048 -validity 10000 -storepass "$PASS" -keypass "$PASS" \
    -dname "CN=Evoker, O=Coding App, C=IN" >/dev/null
fi
source keystore-private.txt
"$BT/apksigner" sign --ks release.keystore --ks-pass "pass:$KEYSTORE_PASSWORD" \
  --ks-key-alias "$KEY_ALIAS" --key-pass "pass:$KEY_PASSWORD" \
  --out coding-app-v1.0.apk build/aligned.apk
"$BT/apksigner" verify --verbose coding-app-v1.0.apk
"$BT/aapt2" dump badging coding-app-v1.0.apk | head -5
ls -lh coding-app-v1.0.apk
