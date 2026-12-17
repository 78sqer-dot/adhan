package sy.adhan.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.widget.RemoteViews;

/** أساس مشترك لكل ودجت الشاشة الرئيسية: كل ودجت عندها تخطيط وربط بيانات. */
public abstract class Widgets extends AppWidgetProvider {

    protected abstract int layoutId();

    protected abstract void bind(Context c, RemoteViews v, WidgetData d, org.json.JSONObject cfg);

    protected RemoteViews build(Context c, int id) {
        RemoteViews v = new RemoteViews(c.getPackageName(), layoutId());
        org.json.JSONObject cfg = WidgetData.cfg(c, id);
        applyBase(c, v, cfg);
        bind(c, v, WidgetData.load(c), cfg);
        return v;
    }

    /** الخلفية المختارة لكل ودجت. */
    static void applyBase(Context c, RemoteViews v, org.json.JSONObject cfg) {
        String bg = cfg.optString("bg", "glass");
        int res = "clear".equals(bg) ? R.drawable.widget_bg_clear
                : ("gold".equals(bg) ? R.drawable.widget_bg_gold : R.drawable.widget_bg);
        try { v.setInt(R.id.w_root, "setBackgroundResource", res); } catch (Exception ignored) { }
    }

    /** لون الأرقام المختار. */
    static void ink(RemoteViews v, org.json.JSONObject cfg, int... ids) {
        int col;
        try { col = android.graphics.Color.parseColor(cfg.optString("ink", "#EDF1F6")); }
        catch (Exception e) { col = 0xFFEDF1F6; }
        for (int id : ids) {
            try { v.setTextColor(id, col); } catch (Exception ignored) { }
        }
    }

    /** شكل الأرقام: لاتيني أو عربي-هندي — بالاتجاهين حتى لو النص جاي بأرقام عربية. */
    static String num(String s, org.json.JSONObject cfg) {
        if (s == null) return "";
        boolean ar = "arabic".equals(cfg.optString("digits", "latin"));
        char[] d = {'٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩'};
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch >= '0' && ch <= '9') b.append(ar ? d[ch - '0'] : ch);
            else if (ch >= '٠' && ch <= '٩') b.append(ar ? ch : (char) ('0' + (ch - '٠')));
            else b.append(ch);
        }
        return b.toString();
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) m.updateAppWidget(id, build(c, id));
        AdhanWidget.scheduleNextMinute(c);
    }

    /** تحديث ودجت واحدة بعد ما المستخدم يغيّر إعداداتها. */
    public static void updateOne(Context c, int id) {
        try {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            android.appwidget.AppWidgetProviderInfo info = m.getAppWidgetInfo(id);
            if (info == null) return;
            Class<?> cls = Class.forName(info.provider.getClassName());
            if (!Widgets.class.isAssignableFrom(cls)) return;
            Widgets w = (Widgets) cls.newInstance();
            m.updateAppWidget(id, w.build(c, id));
        } catch (Exception ignored) { }
    }

    /** تحديث كل الودجت المسجّلة — بتنادى من منبّه الدقيقة الوحيد. */
    public static void updateAll(Context c) {
        update(c, WidgetSlim.class);
        update(c, WidgetStack.class);
        update(c, WidgetPair.class);
        update(c, WidgetPills.class);
        update(c, WidgetHijri.class);
        update(c, WidgetBanner.class);
        update(c, WidgetRing.class);
        update(c, WidgetRing4.class);
        update(c, WidgetMonth.class);
        update(c, WidgetVerse.class);
        AdhanWidget.updateAll(c);
    }

    private static void update(Context c, Class<? extends AppWidgetProvider> cls) {
        try {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            int[] ids = m.getAppWidgetIds(new ComponentName(c, cls));
            if (ids == null || ids.length == 0) return;
            for (int id : ids) {
                Widgets w = (Widgets) cls.newInstance();
                m.updateAppWidget(id, w.build(c, id));
            }
        } catch (Exception ignored) { }
    }
}
