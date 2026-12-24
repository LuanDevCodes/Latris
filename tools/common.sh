# SPDX-License-Identifier: GPL-3.0-only

# Functions used by the project scripts

fail() { echo "ERROR: $*" >&2; exit 1; }

# Runs a command in the phone's shell
adb_shell() { "$ADB" shell "$@" </dev/null 2>&1; }

# Stops unless there is exactly one authorized phone connected
check_phone() {
  command -v "$ADB" >/dev/null || fail "ADB not found. See 'Install the programs' in the README"
  state=$("$ADB" get-state </dev/null 2>&1) || fail "Phone not available (or more than one connected): $state"
  [ "$state" = device ] || fail "Unexpected phone state: $state"
}