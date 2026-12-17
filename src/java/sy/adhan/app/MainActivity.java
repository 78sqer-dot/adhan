package sy.adhan.app;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.Criteria;
import android.os.Handler;
import android.os.Looper;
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
        s.setGeolocationEnabled(true);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new android.webkit.WebChromeClient() {
            @Override
            public void onGeolocationPermissionsShowPrompt(String origin,
                    android.webkit.GeolocationPermissions.Callback callback) {
                callback.invoke(origin, true, false);
            }
        });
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
            web.evaluateJavascript("window.__onResume && window.__onResume(); window.__reschedule && window.__reschedule();", null);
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
    private boolean locating = false;
    private LocationListener locListener = null;
    private final Handler locHandler = new Handler(Looper.getMainLooper());
    private Runnable locTimeout = null;

    private boolean hasLocationPermission() {
        return checkSelfPermission(android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || checkSelfPermission(android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    private Location lastKnown(LocationManager lm, long maxAgeMs) {
        Location best = null;
        try {
            for (String p : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER}) {
                Location l;
                try { l = lm.getLastKnownLocation(p); } catch (Exception e) { l = null; }
                if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
            }
        } catch (Exception ignored) { }
        if (best != null && maxAgeMs > 0 && System.currentTimeMillis() - best.getTime() > maxAgeMs) return null;
        return best;
    }

    private void stopLocating(LocationManager lm) {
        locating = false;
        if (locTimeout != null) { locHandler.removeCallbacks(locTimeout); locTimeout = null; }
        if (locListener != null && lm != null) {
            try { lm.removeUpdates(locListener); } catch (Exception ignored) { }
        }
        locListener = null;
    }

    private void locate() {
        if (!hasLocationPermission()) {
            requestPermissions(new String[]{
                    android.Manifest.permission.ACCESS_FINE_LOCATION,
                    android.Manifest.permission.ACCESS_COARSE_LOCATION}, 102);
            return;
        }
        final LocationManager lm = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (lm == null) { locationFailed("خدمة الموقع غير متاحة"); return; }

        boolean gpsOn = false, netOn = false;
        try { gpsOn = lm.isProviderEnabled(LocationManager.GPS_PROVIDER); } catch (Exception ignored) { }
        try { netOn = lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER); } catch (Exception ignored) { }
        if (!gpsOn && !netOn) {
            locationFailed("خدمة الموقع مقفلة بالتلفون — افتحها أو اختَر المدينة يدوياً");
            return;
        }

        // آخر موقع معروف (خلال ساعتين) يغني عن الانتظار
        Location cached = lastKnown(lm, 2L * 60L * 60L * 1000L);
        if (cached != null) { sendLocation(cached); return; }

        stopLocating(lm);
        locating = true;
        toast("جاري تحديد الموقع…");

        locListener = new LocationListener() {
            public void onLocationChanged(Location l) {
                if (l != null && locating) { stopLocating(lm); sendLocation(l); }
            }
            public void onStatusChanged(String p, int st, Bundle b) { }
            public void onProviderEnabled(String p) { }
            public void onProviderDisabled(String p) { }
        };
        try {
            if (gpsOn) lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, locListener, getMainLooper());
            if (netOn) lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1000L, 0f, locListener, getMainLooper());
        } catch (Exception ignored) { }

        // مهلة: بعد 20 ثانية نجرّب أي موقع معروف قديم، وإلا نعلن الفشل بوضوح
        locTimeout = new Runnable() {
            public void run() {
                if (!locating) return;
                Location stale = lastKnown(lm, 0);
                stopLocating(lm);
                if (stale != null) sendLocation(stale);
                else locationFailed("تعذّر تحديد الموقع — اختَر المدينة يدوياً");
            }
        };
        locHandler.postDelayed(locTimeout, 20000L);
    }

    private void sendLocation(Location l) {
        final String js = "window.__setLocation && window.__setLocation(" + l.getLatitude() + "," + l.getLongitude() + ")";
        runOnUiThread(new Runnable() {
            public void run() { if (web != null) web.evaluateJavascript(js, null); }
        });
    }

    private void locationFailed(String msg) {
        toast(msg);
        final String js = "window.__locationFailed && window.__locationFailed(" + quote(msg) + ")";
        runOnUiThread(new Runnable() {
            public void run() { if (web != null) web.evaluateJavascript(js, null); }
        });
    }

    private static String quote(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    /* ---------- الجسر بين الواجهة والنظام ---------- */
    class Bridge {
        @JavascriptInterface
        public void setSchedule(String json) {
            Scheduler.store(MainActivity.this, json);
            Scheduler.armAll(MainActivity.this);
            AdhanWidget.updateAll(MainActivity.this);
            if (AdhanWidget.isScreenOn(MainActivity.this)) AdhanWidget.scheduleNextMinute(MainActivity.this);
        }

        @JavascriptInterface
        public void setWidgetCity(String name) {
            getSharedPreferences("adhan", MODE_PRIVATE).edit().putString("widgetCity", name == null ? "" : name).apply();
            AdhanWidget.updateAll(MainActivity.this);
        }

        /* اسم الشركة — الواجهة تعرض نصايح موثوقية مختلفة حسب الجهاز */
        @JavascriptInterface
        public String deviceInfo() {
            String m = Build.MANUFACTURER == null ? "" : Build.MANUFACTURER;
            String mo = Build.MODEL == null ? "" : Build.MODEL;
            return m + "|" + mo + "|" + Build.VERSION.SDK_INT;
        }

        @JavascriptInterface
        public boolean isBatteryExempt() {
            try {
                PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                return pm != null && pm.isIgnoringBatteryOptimizations(getPackageName());
            } catch (Exception e) { return false; }
        }

        @JavascriptInterface
        public boolean canExactAlarm() {
            try {
                AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
                return Build.VERSION.SDK_INT < 31 || (am != null && am.canScheduleExactAlarms());
            } catch (Exception e) { return true; }
        }

        @JavascriptInterface
        public boolean notificationsOn() {
            try {
                NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                return nm != null && nm.areNotificationsEnabled();
            } catch (Exception e) { return true; }
        }

        /* شاشة التشغيل التلقائي على MIUI/HyperOS — وإذا ما انفتحت، إعدادات التطبيق */
        @JavascriptInterface
        public void openAutostart() {
            runOnUiThread(new Runnable() {
                public void run() {
                    String[][] tries = new String[][]{
                            {"com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"},
                            {"com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity"},
                            {"com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"},
                            {"com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"},
                            {"com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity"},
                            {"com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"},
                            {"com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity"}
                    };
                    for (String[] t : tries) {
                        try {
                            Intent i = new Intent();
                            i.setComponent(new ComponentName(t[0], t[1]));
                            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            if (getPackageManager().resolveActivity(i, 0) != null) {
                                startActivity(i);
                                return;
                            }
                        } catch (Exception ignored) { }
                    }
                    toast("افتح إعدادات الجهاز وابحث عن «التشغيل التلقائي» لهذا التطبيق");
                    try {
                        Intent i = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                        i.setData(Uri.parse("package:" + getPackageName()));
                        startActivity(i);
                    } catch (Exception ignored) { }
                }
            });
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
        public void setWidgetMeta(String json) {
            getSharedPreferences("adhan", MODE_PRIVATE).edit().putString("widgetMeta", json).apply();
        }

        @JavascriptInterface
        public void channelSettings() {
            runOnUiThread(new Runnable() {
                public void run() {
                    try {
                        if (Build.VERSION.SDK_INT >= 26) {
                            Intent i = new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS);
                            i.putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName());
                            i.putExtra(Settings.EXTRA_CHANNEL_ID, Notifier.currentPrayerChannel(MainActivity.this));
                            startActivity(i);
                        } else {
                            toast("جهازك ما بيحتاج هالإعداد");
                        }
                    } catch (Exception e) {
                        toast("افتح إعدادات التطبيق ← الإشعارات");
                    }
                }
            });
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
        public void startCompass(final int bearing, final double lat, final double lng) {
            runOnUiThread(new Runnable() {
                public void run() {
                    try {
                        float dec = 0f;
                        try {
                            dec = new android.hardware.GeomagneticField((float) lat, (float) lng, 0f,
                                    System.currentTimeMillis()).getDeclination();
                        } catch (Exception ignored) { }
                        CompassView v = new CompassView(MainActivity.this, bearing, dec);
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
