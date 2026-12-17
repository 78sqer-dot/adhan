package sy.adhan.app;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;

/** بيانات مشتركة لكل الودجت: المدينة، التاريخ الهجري، ومواقيت اليوم والصلوات القادمة. */
public class WidgetData {

    /** إعدادات ودجت معيّنة (لكل appWidgetId إعداداته). */
    public static org.json.JSONObject cfg(Context c, int id) {
        try {
            String raw = c.getSharedPreferences("adhan", Context.MODE_PRIVATE).getString("wcfg_" + id, "");
            if (raw != null && raw.length() > 1) return new org.json.JSONObject(raw);
        } catch (Exception ignored) { }
        return new org.json.JSONObject();
    }

    public String city = "";
    public String hDay = "", hMonth = "", gDate = "", gMonth = "";
    public String[] names = new String[]{"الفجر", "الظهر", "العصر", "المغرب", "العشاء"};
    public String[] keys = new String[]{"fajr", "dhuhr", "asr", "maghrib", "isha"};
    public String[] times = new String[]{"--:--", "--:--", "--:--", "--:--", "--:--"};

    public String nextName = "", nextTime = "";
    public long nextAt = 0;
    public long prevAt = 0;
    public String curName = "", curTime = "";

    public static WidgetData load(Context c) {
        WidgetData d = new WidgetData();
        SharedPreferences p = c.getSharedPreferences("adhan", Context.MODE_PRIVATE);
        d.city = p.getString("widgetCity", "");
        try {
            JSONObject meta = new JSONObject(p.getString("widgetMeta", "{}"));
            d.city = meta.optString("city", d.city);
            d.hDay = meta.optString("hDay", "");
            d.hMonth = meta.optString("hMonth", "");
            d.gDate = meta.optString("gDate", "");
            d.gMonth = meta.optString("gMonth", "");
            JSONObject t = meta.optJSONObject("times");
            if (t != null) {
                for (int i = 0; i < d.keys.length; i++) {
                    String v = t.optString(d.keys[i], "");
                    if (v.length() > 0) d.times[i] = v;
                }
            }
        } catch (Exception ignored) { }

        long now = System.currentTimeMillis();
        long lastPast = 0;
        try {
            JSONArray arr = new JSONArray(p.getString("schedule", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                if (!"prayer".equals(o.optString("kind", ""))) continue;
                long at = o.optLong("at", 0);
                if (at <= now) {
                    lastPast = at;
                    d.prevAt = at;
                    d.curName = o.optString("name", d.curName);
                    d.curTime = o.optString("time", d.curTime);
                    continue;
                }
                if (d.nextAt == 0) {
                    d.nextAt = at;
                    d.nextName = o.optString("name", "");
                    d.nextTime = o.optString("time", "");
                    break;
                }
            }
        } catch (Exception ignored) { }
        if (d.nextAt == 0) { d.nextName = "افتح التطبيق"; d.nextTime = ""; }
        return d;
    }

    /** نص العدّاد المتبقي: ساعات:دقايق إذا باقي أكتر من ساعة، وإلا دقايق:ثواني. */
    public String countdown() {
        if (nextAt <= 0) return "--:--";
        long left = Math.max(0, nextAt - System.currentTimeMillis());
        long mins = left / 60000L;
        long secs = (left / 1000L) % 60;
        if (mins >= 60) {
            long h = mins / 60, m = mins % 60;
            return h + ":" + (m < 10 ? "0" + m : "" + m);
        }
        return mins + ":" + (secs < 10 ? "0" + secs : "" + secs);
    }
}
