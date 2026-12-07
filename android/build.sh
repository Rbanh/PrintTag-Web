#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
sdk=${ANDROID_HOME:-"$HOME/Android/Sdk"}
tools="$sdk/build-tools/35.0.0"
platform="$sdk/platforms/android-35/android.jar"
out="$PWD/build/android"
key=${PRINTTAG_KEYSTORE:-"$HOME/.local/share/printtag-elegoo/signing.jks"}
scratch=$(mktemp -d)
trap 'rm -rf -- "$scratch"' EXIT
mkdir -p "$out" "$scratch/classes" "$(dirname "$key")"

if [[ ! -f "$key" ]]; then
    (umask 077; keytool -genkeypair -keystore "$key" -storepass android -keypass android \
        -alias printtag -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=PrintTag Elegoo local build")
fi

"$tools/aapt2" compile --dir android/res -o "$scratch/resources.zip"
"$tools/aapt2" link -I "$platform" --manifest android/AndroidManifest.xml \
    -A public -o "$scratch/unsigned.apk" "$scratch/resources.zip"
javac --release 11 -classpath "$platform" -d "$scratch/classes" android/MainActivity.java
"$tools/d8" --min-api 28 --lib "$platform" --output "$scratch" "$scratch"/classes/com/printtagweb/elegoou1/*.class
(cd "$scratch" && zip -q unsigned.apk classes.dex)
"$tools/zipalign" -f 4 "$scratch/unsigned.apk" "$scratch/aligned.apk"
"$tools/apksigner" sign --ks "$key" --ks-pass pass:android --key-pass pass:android \
    --out "$out/PrintTag-Elegoo.apk" "$scratch/aligned.apk"
"$tools/apksigner" verify "$out/PrintTag-Elegoo.apk"
printf '%s\n' "$out/PrintTag-Elegoo.apk"
