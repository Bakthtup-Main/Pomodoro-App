package io.github.bakthtup.pomodoro;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Vibrator;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebSettings;
import android.webkit.WebView;

/** Shows the bundled timer page (assets/index.html). Everything runs on the device. */
public class MainActivity extends Activity {
    /** True while the app is on screen. */
    static volatile boolean visible;
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        boolean night = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        // start in the colors used last time, so there is no flash of another theme
        SharedPreferences ui = getSharedPreferences("ui", MODE_PRIVATE);
        boolean dark = ui.getBoolean("dark", night);
        int background = ui.getInt("background", Color.parseColor(dark ? "#131022" : "#e3e8f8"));

        web = new WebView(this);
        web.setBackgroundColor(background);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);                    // remembers timer lengths and theme
        s.setMediaPlaybackRequiresUserGesture(false);    // allow the chime
        // follow the system font size, but not so far that the wheels break
        s.setTextZoom(Math.min(115, Math.round(getResources().getConfiguration().fontScale * 100)));

        web.addJavascriptInterface(new Bridge(), "AndroidApp");
        setContentView(web);
        setBars(background, dark);
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onStart() {
        super.onStart();
        visible = true;
        Alarms.clearNotification(this);
    }

    @Override
    protected void onStop() {
        visible = false;
        super.onStop();
    }

    /** Android 13+ asks before an app may send notifications. Asked when a timer starts. */
    private void askForNotifications() {
        String permission = "android.permission.POST_NOTIFICATIONS";
        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(permission) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[] {permission}, 1);
        }
    }

    /** Back button: close the color popup if open, else leave the app but keep the timer alive. */
    @Override
    public void onBackPressed() {
        web.evaluateJavascript("!!(window.closeMenu && window.closeMenu())", new ValueCallback<String>() {
            public void onReceiveValue(String closed) {
                if (!"true".equals(closed)) moveTaskToBack(true);
            }
        });
    }

    @Override
    protected void onDestroy() {
        web.destroy();
        super.onDestroy();
    }

    /** Status and navigation bar colours follow the app's theme. */
    @SuppressWarnings("deprecation")
    private void setBars(int color, boolean dark) {
        Window w = getWindow();
        w.setStatusBarColor(color);
        w.setNavigationBarColor(color);
        // 0x10 = SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR (dark icons on a light bar)
        int flags = dark ? 0 : (View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | 0x10);
        w.getDecorView().setSystemUiVisibility(flags);
    }

    /** The few things the page asks Android to do. */
    private class Bridge {
        /** A timer is running: alert when this phase ends, and each one after it. */
        @JavascriptInterface
        public void schedule(String phase, double endAt, double focusMs, double breakMs) {
            Alarms.schedule(MainActivity.this, "focus".equals(phase),
                    (long) endAt, (long) focusMs, (long) breakMs);
            runOnUiThread(new Runnable() {
                public void run() { askForNotifications(); }
            });
        }

        /** Paused or stopped: no more alerts. */
        @JavascriptInterface
        public void cancel() {
            Alarms.cancel(MainActivity.this);
        }

        @JavascriptInterface
        public boolean isVisible() {
            return visible;
        }

        @JavascriptInterface
        public boolean notificationsOn() {
            return Alarms.enabled(MainActivity.this);
        }

        @JavascriptInterface
        public void keepAwake(final boolean on) {
            runOnUiThread(new Runnable() {
                public void run() {
                    if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                }
            });
        }

        @JavascriptInterface
        @SuppressWarnings("deprecation")
        public void buzz() {
            Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (v != null && v.hasVibrator()) v.vibrate(new long[] {0, 250, 120, 250}, -1);
        }

        @JavascriptInterface
        public void setColors(final String background, final boolean dark) {
            final int color;
            try {
                color = Color.parseColor(background);
            } catch (IllegalArgumentException e) {
                return;
            }
            getSharedPreferences("ui", MODE_PRIVATE).edit()
                    .putInt("background", color).putBoolean("dark", dark).apply();
            runOnUiThread(new Runnable() {
                public void run() {
                    web.setBackgroundColor(color);
                    setBars(color, dark);
                }
            });
        }
    }
}
