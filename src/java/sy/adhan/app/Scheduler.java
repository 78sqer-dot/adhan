package sy.adhan.app;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

public class Scheduler {

    private static final int MAX_ALARMS = 500;

    public static void store(Context c, String json) {
        SharedPreferences p = c.getSharedPreferences("adhan", Context.MODE_PRIVATE);
        p.edit().putString("schedule", json).apply();
    }

    public static void armAll(Context c) {
        SharedPreferences p = c.getSharedPreferences("adhan", Context.MODE_PRIVATE);
        String json = p.getString("schedule", null);
        AlarmManager am = (AlarmManager) c.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        int prev = p.getInt("armedCount", 0);
        for (int i = 0; i < prev; i++) {
            Intent it = new Intent(c, AlarmReceiver.class);
            PendingIntent pi = PendingIntent.getBroadcast(c, i, it,
                    PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE);
            if (pi != null) {
                am.cancel(pi);
                pi.cancel();
            }
        }
        p.edit().putInt("armedCount", 0).apply();
        if (json == null) return;

        long now = System.currentTimeMillis();
        int code = 0;
        try {
            JSONArray arr = new JSONArray(json);
            for (int i = 0; i < arr.length() && code < MAX_ALARMS; i++) {
                JSONObject o = arr.getJSONObject(i);
                long at = o.optLong("at", 0);
                if (at <= now + 2000) continue;
                Intent it = new Intent(c, AlarmReceiver.class);
                it.putExtra("kind", o.optString("kind", "prayer"));
                it.putExtra("key", o.optString("key", ""));
                it.putExtra("name", o.optString("name", ""));
                it.putExtra("time", o.optString("time", ""));
                it.putExtra("text", o.optString("text", ""));
                it.putExtra("at", at);
                PendingIntent pi = PendingIntent.getBroadcast(c, code, it,
                        PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
                boolean exact = true;
                if (Build.VERSION.SDK_INT >= 31) {
                    exact = am.canScheduleExactAlarms();
                }
                if (exact) {
                    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                } else {
                    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                }
                code++;
            }
            p.edit().putInt("armedCount", code).apply();
        } catch (Exception ignored) { }
    }
}
