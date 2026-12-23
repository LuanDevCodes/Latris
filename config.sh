# SPDX-License-Identifier: GPL-3.0-only

# Settings for the Galaxy M62 (the phone used to test the app), loaded by the scripts

MODEL_NAME="Galaxy M62"
MODEL_PATTERN="M625F"          # text expected in 'ro.product.model'

# Latris, the flashlight app
PACKAGE="io.github.luandevcodes.latris"
SERVICE="Watcher"
APP_DIR="$PROJECT_DIR/app"
OUTPUT="$APP_DIR/build"

# Android SDK tools
SDK="$PROJECT_DIR/tools/android-sdk"
ANDROID_JAR="$SDK/platforms/android-13/android.jar"
BUILD_TOOLS="$SDK/build-tools/android-16"
ADB="adb"

# Key that signs the app
KEY="$(dirname -- "$PROJECT_DIR")/latris-key/latris.p12"

# Optional file with your own paths (ignored by git), It can replace any value above
if [ -f "$PROJECT_DIR/config.local.sh" ]; then
  . "$PROJECT_DIR/config.local.sh"
fi