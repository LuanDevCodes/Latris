#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-only

# Signs the APK. The first time, it creates the key and asks you to choose a password
set -eu
PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd) || exit 1
. "$PROJECT_DIR/tools/common.sh"
. "$PROJECT_DIR/config.sh"

[ -f "$OUTPUT/unsigned.apk" ] || fail "APK not found. Run build.sh first"

# Creates the key only if it does not exist yet
if [ ! -f "$KEY" ]; then
  echo "Creating the key. Choose a password (6 characters or more) and keep it safe."
  mkdir -p "$(dirname -- "$KEY")"
  chmod 700 "$(dirname -- "$KEY")"
  keytool -genkeypair -keystore "$KEY" -storetype PKCS12 -alias latris \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Latris"
fi

echo "Enter the key password to sign the APK."
"$BUILD_TOOLS/apksigner" sign --ks "$KEY" --out "$OUTPUT/signed.apk" "$OUTPUT/unsigned.apk"
"$BUILD_TOOLS/apksigner" verify "$OUTPUT/signed.apk"

echo "Signed. Now run install.sh"