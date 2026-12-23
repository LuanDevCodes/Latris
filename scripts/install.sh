#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-only

# Installs the app on the phone and starts the service
set -eu
PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd) || exit 1
. "$PROJECT_DIR/tools/common.sh"
. "$PROJECT_DIR/config.sh"

[ -f "$OUTPUT/signed.apk" ] || fail "Signed APK not found. Run sign.sh first"
check_phone

# -r updates the app if it is already installed, -g grants the notification permission
"$ADB" install -r -g "$OUTPUT/signed.apk" || fail "Installation failed"

# Sets this app's battery usage to "unrestricted", so Android does not stop it
adb_shell cmd deviceidle whitelist "+$PACKAGE"

adb_shell am start-foreground-service -n "$PACKAGE/.$SERVICE"

echo "To remove it later: $ADB uninstall $PACKAGE"