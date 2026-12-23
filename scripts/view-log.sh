#!/bin/sh
# SPDX-License-Identifier: GPL-3.0-only

# Shows the app status and what it has logged. Only reads from the phone
# "view-log.sh readings" shows the accelerometer readings of each gesture
set -eu
PROJECT_DIR=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd) || exit 1
. "$PROJECT_DIR/tools/common.sh"
. "$PROJECT_DIR/config.sh"

check_phone
adb_shell dumpsys activity service "$PACKAGE/.$SERVICE" "$@"