// Latris - toggles the flashlight with a double shake
// SPDX-License-Identifier: GPL-3.0-only
// No warranty, see the LICENSE file

package io.github.luandevcodes.latris;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

// Android calls this class when the phone starts, when the app is updated
// and at the time of the daily check. It only makes sure the Watcher is running
public class WakeReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        if (!SettingsProvider.isEnabled(context)) return;   // the person turned Latris off
        try {
            Watcher.sync(context);
        } catch (IllegalStateException e) {
            // Happens if the app's battery usage is not set to "unrestricted"
            Log.e("Latris", "Android did not allow the service to start", e);
            Watcher.scheduleNextCheck(context);   // tries again tomorrow
        }
    }
}