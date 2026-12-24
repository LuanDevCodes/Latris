#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-only

# Turns the Java code into an unsigned APK. Does not touch the phone
set -eu
PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd) || exit 1
. "$PROJECT_DIR/tools/common.sh"
. "$PROJECT_DIR/config.sh"

command -v javac >/dev/null || fail "Java (JDK) not found. See 'Install the programs' in the README"
[ -f "$ANDROID_JAR" ] && [ -d "$BUILD_TOOLS" ] || fail "Android tools not found. See 'Download the Android tools' in the README"

rm -rf "${OUTPUT:?}"   # leftovers from the previous build
mkdir -p "$OUTPUT/classes" "$OUTPUT/generated"
FOLDER=$(echo "$PACKAGE" | tr . /)   # io.github... -> io/github/...

# aapt2 also creates R.java, the list of resources used by the code (R.drawable.flashlight)
echo "1/4 manifest + resources -> APK without code"
"$BUILD_TOOLS/aapt2" compile --dir "$APP_DIR/res" -o "$OUTPUT/resources.zip"
"$BUILD_TOOLS/aapt2" link -I "$ANDROID_JAR" --java "$OUTPUT/generated" \
  --manifest "$APP_DIR/AndroidManifest.xml" -A "$APP_DIR/screen" \
  -o "$OUTPUT/base.apk" "$OUTPUT/resources.zip"   # -A puts the HTML, CSS and JS in the APK

echo "2/4 Java -> bytecode"
javac --release 11 -Xlint:-options -encoding UTF-8 -classpath "$ANDROID_JAR" \
  -d "$OUTPUT/classes" "$APP_DIR/src/$FOLDER"/*.java "$OUTPUT/generated/$FOLDER"/*.java

echo "3/4 bytecode -> DEX (the format Android understands) -> APK"
"$BUILD_TOOLS/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$OUTPUT" \
  "$OUTPUT/classes/$FOLDER"/*.class
# An APK is a zip file, and jar (included with Java) puts the DEX inside it
jar --update --no-manifest --file "$OUTPUT/base.apk" -C "$OUTPUT" classes.dex

echo "4/4 align the APK data"
"$BUILD_TOOLS/zipalign" -f 4 "$OUTPUT/base.apk" "$OUTPUT/unsigned.apk"

echo "Done. Now run sign.sh"
