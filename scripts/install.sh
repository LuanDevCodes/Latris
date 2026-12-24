#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-only

# Installs the app on the phone and opens it
set -eu
PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd) || exit 1
. "$PROJECT_DIR/tools/common.sh"
. "$PROJECT_DIR/config.sh"

[ -f "$OUTPUT/signed.apk" ] || fail "Signed APK not found. Run sign.sh first"
check_phone

# -r updates the app if it is already installed
"$ADB" install -r "$OUTPUT/signed.apk" || fail "Installation failed"

# From here on, everything is decided on the screen of the app
adb_shell am start -n "$PACKAGE/.MainActivity"

echo "To remove it later: $ADB uninstall $PACKAGE"