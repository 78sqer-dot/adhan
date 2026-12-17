package sy.adhan.app;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {

    private WebView web;
    private static MainActivity current;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        current = this;

        Window w = getWindow();
        w.setStatusBarColor(0xFF080A0D);
        w.setNavigationBarColor(0xFF080A0D);
        w.setFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS,
                WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        if (Build.VERSION.SDK_INT >= 21) {
            w.setStatusBarColor(0xFF080A0D);
        }

        Notifier.ensureChannels(this);

        web = new WebView(this);
        web.setBackgroundColor(0xFF080A0D);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setTextZoom(100);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new Bridge(), "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");

        askNotifications();
        Scheduler.armAll(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        current = this;
        if (web != null) {
            web.evaluateJavascript("window.__onResume && window.__onResume();", null);
        }
        Scheduler.armAll(this);
    }

    private void askNotifications() {
        if (Build.VERSION.SDK_INT >= 33) {
            if (checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 101);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int req, String[] perms, int[] res) {
        super.onRequestPermissionsResult(req, perms, res);
        if (req == 102 && res.length > 0 && res[0] == PackageManager.PERMISSION_GRANTED) {
            locate();
        } else if (req == 102) {
            toast("لم يُسمح بالموقع — اختَر المدينة يدوياً من الإعدادات");
        }
    }

    private void toast(String t) {
        Toast.makeText(this, t, Toast.LENGTH_SHORT).show();
    }

    /* ---------- الموقع ---------- */
    private void locate() {
        if (checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION}, 102);
            return;
        }
        final LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        Location best = null;
        try {
            for (String p : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER}) {
                Location l = lm.getLastKnownLocation(p);
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
        } catch (Exception ignored) { }
        if (best != null && System.currentTimeMillis() - best.getTime() < 30L * 60L * 1000L) {
            sendLocation(best);
            return;
        }
        try {
            final LocationListener[] holder = new LocationListener[1];
            holder[0] = new LocationListener() {
                public void onLocationChanged(Location l) {
                    try { lm.removeUpdates(holder[0]); } catch (Exception ignored) { }
                    sendLocation(l);
                }
                public void onStatusChanged(String p, int st, Bundle b) { }
                public void onProviderEnabled(String p) { }
                public void onProviderDisabled(String p) { }
            };
            lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, holder[0], getMainLooper());
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, holder[0], getMainLooper());
            toast("جاري تحديد الموقع…");
        } catch (Exception e) {
            toast("تعذّر تحديد الموقع — اختَر المدينة يدوياً");
        }
    }

    private void sendLocation(Location l) {
        final String js = "window.__setLocation(" + l.getLatitude() + "," + l.getLongitude() + ")";
        runOnUiThread(new Runnable() {
            public void run() { if (web != null) web.evaluateJavascript(js, null); }
        });
    }

    /* ---------- الجسر بين الواجهة والنظام ---------- */
    class Bridge {
        @JavascriptInterface
        public void setSchedule(String json) {
            Scheduler.store(MainActivity.this, json);
            Scheduler.armAll(MainActivity.this);
        }

        @JavascriptInterface
        public String getConfig() {
            SharedPreferences p = getSharedPreferences("adhan", MODE_PRIVATE);
            return p.getString("config", "");
        }

        @JavascriptInterface
        public void testAlarm(final int seconds) {
            runOnUiThread(new Runnable() {
                public void run() {
                    try {
                        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                        Intent it = new Intent(MainActivity.this, AlarmReceiver.class);
                        it.putExtra("kind", "prayer");
                        it.putExtra("name", "العصر");
                        it.putExtra("time", "14:13");
                        PendingIntent pi = PendingIntent.getBroadcast(MainActivity.this, 9001, it,
                                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                        long at = System.currentTimeMillis() + seconds * 1000L;
                        boolean exact = Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms();
                        if (exact) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                        toast("سيصل الإشعار بعد " + seconds + " ثانية — اقفل التطبيق الآن للتجربة");
                    } catch (Exception e) {
                        toast("تعذّر ضبط المنبّه التجريبي");
                    }
                }
            });
        }

        @JavascriptInterface
        public void saveConfig(String json) {
            SharedPreferences p = getSharedPreferences("adhan", MODE_PRIVATE);
            p.edit().putString("config", json).apply();
        }

        @JavascriptInterface
        public void testNotification(String kind) {
            Notifier.show(MainActivity.this, "prayer", "asr", "صلاة العصر", "14:13", "هذا تنبيه تجريبي — هكذا سيظهر إشعار الصلاة");
        }

        @JavascriptInterface
        public void requestNotificationPermission() {
            runOnUiThread(new Runnable() { public void run() { askNotifications(); } });
        }

        @JavascriptInterface
        public void requestExactAlarm() {
            runOnUiThread(new Runnable() {
                public void run() {
                    if (Build.VERSION.SDK_INT >= 31) {
                        try {
                            Intent i = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                            i.setData(Uri.parse("package:" + getPackageName()));
                            startActivity(i);
                        } catch (Exception e) {
                            toast("افتح إعدادات التطبيق وفعّل «المنبّهات والتذكيرات»");
                        }
                    } else {
                        toast("جهازك لا يحتاج هذا الإذن");
                    }
                }
            });
        }

        @JavascriptInterface
        public void requestBatteryExemption() {
            runOnUiThread(new Runnable() {
                public void run() {
                    try {
                        PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                        if (Build.VERSION.SDK_INT >= 23 && !pm.isIgnoringBatteryOptimizations(getPackageName())) {
                            Intent i = new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS);
                            i.setData(Uri.parse("package:" + getPackageName()));
                            startActivity(i);
                        } else {
                            toast("التطبيق مستثنى من تحسين البطارية");
                        }
                    } catch (Exception e) {
                        toast("افتح إعدادات البطارية واختر «بلا قيود» لهذا التطبيق");
                    }
                }
            });
        }

        @JavascriptInterface
        public void requestLocation() {
            runOnUiThread(new Runnable() { public void run() { locate(); } });
        }

        @JavascriptInterface
        public void pickSound(String mode) {
            SharedPreferences p = getSharedPreferences("adhan", MODE_PRIVATE);
            p.edit().putString("sound", mode).apply();
            Notifier.ensureChannels(MainActivity.this);
        }

        @JavascriptInterface
        public void tap() {
            if (web != null) web.performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP);
        }

        @JavascriptInterface
        public void startCompass(final int bearing) {
            runOnUiThread(new Runnable() {
                public void run() {
                    try {
                        CompassView v = new CompassView(MainActivity.this, bearing);
                        new AlertDialog.Builder(MainActivity.this)
                                .setTitle("اتجاه القبلة — " + bearing + "°")
                                .setView(v)
                                .setPositiveButton("إغلاق", null)
                                .show();
                    } catch (Exception e) {
                        toast("تعذّر فتح البوصلة على هذا الجهاز");
                    }
                }
            });
        }
    }
}
