package sy.adhan.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.PowerManager;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

/** ودجت الشاشة الرئيسية: اسم الصلاة القادمة، العدّاد المتبقي، ووقت الأذان. */
public class AdhanWidget extends AppWidgetProvider {

    public static final String ACTION_TICK = "sy.adhan.app.WIDGET_TICK";
    private static final int REQ_TICK = 9911;

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) m.updateAppWidget(id, build(c));
        scheduleNextMinute(c);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        super.onReceive(c, i);
        if (ACTION_TICK.equals(i.getAction())) {
            Widgets.updateAll(c);
            if (isScreenOn(c)) scheduleNextMinute(c);
        }
    }

    public static void updateAll(Context c) {
        try {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            int[] ids = m.getAppWidgetIds(new ComponentName(c, AdhanWidget.class));
            if (ids == null || ids.length == 0) return;
            for (int id : ids) m.updateAppWidget(id, build(c));
        } catch (Exception ignored) { }
    }

    static boolean isScreenOn(Context c) {
        try {
            PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
            if (pm == null) return true;
            if (Build.VERSION.SDK_INT >= 20) return pm.isInteractive();
            return pm.isScreenOn();
        } catch (Exception e) { return true; }
    }

    /** تحديث كل دقيقة — بس ولفتح الشاشة، عشان ما يستهلك البطارية بالتطبيق مسكّر. */
    public static void scheduleNextMinute(Context c) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            long now = System.currentTimeMillis();
            long at = now - (now % 60000L) + 60000L;
            PendingIntent pi = tickIntent(c);
            if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
                am.set(AlarmManager.RTC, at, pi);
            } else {
                am.setExact(AlarmManager.RTC, at, pi);
            }
        } catch (Exception ignored) { }
    }

    public static void cancelMinute(Context c) {
        try {
            AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
            if (am != null) am.cancel(tickIntent(c));
        } catch (Exception ignored) { }
    }

    private static PendingIntent tickIntent(Context c) {
        Intent it = new Intent(c, AdhanWidget.class);
        it.setAction(ACTION_TICK);
        return PendingIntent.getBroadcast(c, REQ_TICK, it,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static RemoteViews build(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        SharedPreferences p = c.getSharedPreferences("adhan", Context.MODE_PRIVATE);
        String city = p.getString("widgetCity", "");
        v.setTextViewText(R.id.w_city, city == null ? "" : city);

        long now = System.currentTimeMillis();
        JSONObject next = null;
        try {
            JSONArray arr = new JSONArray(p.getString("schedule", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String kind = o.optString("kind", "");
                if (!"prayer".equals(kind) && !"pre".equals(kind)) continue;
                if ("pre".equals(kind)) continue;
                long at = o.optLong("at", 0);
                if (at > now) { next = o; break; }
            }
        } catch (Exception ignored) { }

        if (next == null) {
            v.setTextViewText(R.id.w_name, "افتح التطبيق");
            v.setTextViewText(R.id.w_cd, "--:--");
            v.setTextViewText(R.id.w_time, "");
            return v;
        }
        long at = next.optLong("at", now);
        long left = Math.max(0, at - now);
        long mins = left / 60000L;
        long h = mins / 60, mi = mins % 60;
        String cd = h > 0 ? (h + ":" + (mi < 10 ? "0" + mi : "" + mi))
                          : (mi + ":" + ((left / 1000L) % 60 < 10 ? "0" + ((left / 1000L) % 60) : "" + ((left / 1000L) % 60)));
        v.setTextViewText(R.id.w_name, next.optString("name", ""));
        v.setTextViewText(R.id.w_cd, cd);
        v.setTextViewText(R.id.w_time, next.optString("time", ""));
        return v;
    }
}
