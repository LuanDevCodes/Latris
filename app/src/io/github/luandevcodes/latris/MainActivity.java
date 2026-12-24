// Latris - toggles the flashlight with a double shake
// SPDX-License-Identifier: GPL-3.0-only
// No warranty, see the LICENSE file

package io.github.luandevcodes.latris;

import android.app.Activity;
import android.app.ActivityManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import org.json.JSONException;
import org.json.JSONObject;

// The screen. It only shows app/screen/index.html, which is stored inside the app, and
// works as a bridge: the page asks, and this class talks to Android
public class MainActivity extends Activity {

    static int screens = 0;   // how many screens are open in this process

    WebView page;

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        screens++;
        try {
            page = new WebView(this);
        } catch (RuntimeException e) {
            // The WebView can be turned off or in the middle of an update
            Log.e("Latris", "could not open the WebView", e);
            showMissingWebView();
            return;
        }

        page.setBackgroundColor(getColor(R.color.night));   // avoids a white flash
        page.getSettings().setJavaScriptEnabled(true);
        page.getSettings().setAllowFileAccess(false);
        page.getSettings().setAllowContentAccess(false);
        page.addJavascriptInterface(new Bridge(), "Latris");
        page.setWebViewClient(new WebViewClient() {
            // The page never leaves the app
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }

            // Android can close the page to free memory. Opening it again avoids a crash
            @Override
            public boolean onRenderProcessGone(WebView view, RenderProcessGoneDetail detail) {
                recreate();
                return true;
            }
        });
        setContentView(page);
        page.loadUrl("file:///android_asset/index.html");
    }

    void showMissingWebView() {
        TextView message = new TextView(this);
        message.setText(R.string.no_webview);
        message.setTextSize(18);
        message.setPadding(64, 64, 64, 64);
        setContentView(message);
    }

    // The person may be coming back from Android's settings, so the page checks everything again
    @Override
    protected void onResume() {
        super.onResume();
        if (page != null) page.evaluateJavascript("if (window.refresh) refresh()", null);

        // If Android had stopped Latris, opening the app starts it again
        Bundle state = settings("get", null, null);
        if (state != null && state.getBoolean("enabled")) syncService();
    }

    // Closes for real when going back, instead of staying in memory
    @Override
    public void onBackPressed() { finish(); }

    @Override
    protected void onDestroy() {
        if (page != null) page.destroy();
        super.onDestroy();
        screens--;
        if (!isFinishing()) return;

        // The screen has its own process, so ending it does not affect the service
        // It waits a little, because the person may have just opened the app again
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (screens == 0) Process.killProcess(Process.myPid());
        }, 2000);
    }

    Bundle settings(String method, String name, Bundle data) {
        try {
            return getContentResolver().call(SettingsProvider.ADDRESS, method, name, data);
        } catch (RuntimeException e) {
            // Happens if Android could not start the process that keeps the choices
            Log.e("Latris", "could not reach the settings", e);
            return null;
        }
    }

    void syncService() {
        try {
            Watcher.sync(this);
        } catch (IllegalStateException e) {
            Log.e("Latris", "Android did not allow the service to start", e);
        }
    }

    // Tries each settings screen in order, because not every phone has all of them
    void openFirst(String... actions) {
        Uri app = Uri.parse("package:" + getPackageName());
        for (String action : actions) {
            try {
                startActivity(new Intent(action, app));
                return;
            } catch (ActivityNotFoundException | SecurityException e) {
                Log.w("Latris", "not available on this phone: " + action);
            }
        }
    }

    // What the page can ask for. Each method is called in script.js as Latris.name()
    class Bridge {

        @JavascriptInterface
        public String state() { return toJson(settings("get", null, null)); }

        @JavascriptInterface
        public String setEnabled(boolean on) {
            String state = save("enabled", on);
            syncService();
            return state;
        }

        @JavascriptInterface
        public String setVibration(boolean on) { return save("vibration", on); }

        // Vibrates right away, so the person feels the level just chosen
        @JavascriptInterface
        public String setLevel(int level) {
            Bundle data = new Bundle();
            data.putInt("value", level);
            Bundle state = settings("set", "level", data);
            if (state != null) Watcher.vibrate(MainActivity.this,
                    SettingsProvider.VIBRATION_MS[state.getInt("level")]);
            return toJson(state);
        }

        // Android only lets the person make this change: here we just open the right place
        @JavascriptInterface
        public void askUnrestricted(boolean on) {
            runOnUiThread(() -> {
                // While the app is "restricted", Android closes its own window without asking
                boolean restricted = Build.VERSION.SDK_INT >= 28
                        && getSystemService(ActivityManager.class).isBackgroundRestricted();
                if (on && !restricted) openFirst(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                else openFirst(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            });
        }

        // The bar at the top of the phone follows the light: "#RRGGBB" and dark or light icons
        @JavascriptInterface
        public void paintStatusBar(String color, boolean darkIcons) {
            runOnUiThread(() -> {
                getWindow().setStatusBarColor(Color.parseColor(color));
                getWindow().getDecorView().setSystemUiVisibility(
                        darkIcons ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR : 0);
            });
        }

        String save(String name, boolean value) {
            Bundle data = new Bundle();
            data.putBoolean("value", value);
            return toJson(settings("set", name, data));
        }
    }

    static String toJson(Bundle state) {
        JSONObject json = new JSONObject();
        if (state == null) return json.toString();
        try {
            for (String key : state.keySet()) json.put(key, state.get(key));
        } catch (JSONException e) {
            Log.e("Latris", "could not send the state to the page", e);
        }
        return json.toString();
    }
}