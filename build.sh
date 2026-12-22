#!/bin/bash
set -eu
cd "$(dirname "$0")"
umask 077
mkdir -p build/{tmp,classes,tests,dex} dist private
export TMPDIR="$PWD/build/tmp"
export JAVA_TOOL_OPTIONS="-Djava.io.tmpdir=$TMPDIR -XX:-UsePerfData"
sdk="${ANDROID_HOME:-$HOME/Library/Android/sdk}"
tools="$sdk/build-tools/35.0.1"
api="$sdk/platforms/android-35/android.jar"
javac --release 8 -encoding UTF-8 -d build/tests src/Gesture.java tests/GestureTest.java
java -ea -cp build/tests local.han.qingbo.GestureTest
"$tools/aapt2" compile --dir res -o build/resources.zip
"$tools/aapt2" link -I "$api" --manifest AndroidManifest.xml --java build/generated \
    -o build/app.apk build/resources.zip
javac --release 8 -encoding UTF-8 -g:none -classpath "$api" -d build/classes \
    src/*.java build/generated/local/han/qingbo/R.java
"$tools/d8" --min-api 26 --lib "$api" --output build/dex build/classes/local/han/qingbo/*.class
zip -qj build/app.apk build/dex/classes.dex
"$tools/zipalign" -f 4 build/app.apk build/aligned.apk
if [[ ! -e private/release.p12 && ! -e private/password && ! -e dist/qingbo.apk ]]; then
    openssl rand -hex 32 >private/password
    keytool -genkeypair -alias qingbo -storetype PKCS12 -keystore private/release.p12 \
        -storepass:file private/password -keyalg RSA -keysize 3072 -validity 12000 -dname "CN=Qingbo"
fi
"$tools/apksigner" sign --ks private/release.p12 --ks-pass file:private/password \
    --v4-signing-enabled false --out dist/qingbo.apk build/aligned.apk
"$tools/apksigner" verify --verbose dist/qingbo.apk
"$tools/aapt2" dump permissions dist/qingbo.apk
shasum -a 256 dist/qingbo.apk
