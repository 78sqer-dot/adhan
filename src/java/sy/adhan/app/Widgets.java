package sy.adhan.app;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.widget.RemoteViews;

/** أساس مشترك لكل ودجت الشاشة الرئيسية: كل ودجت عندها تخطيط وربط بيانات. */
public abstract class Widgets extends AppWidgetProvider {

    protected abstract int layoutId();

    protected abstract void bind(Context c, RemoteViews v, WidgetData d);

    protected RemoteViews build(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), layoutId());
        bind(c, v, WidgetData.load(c));
        return v;
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) m.updateAppWidget(id, build(c));
        AdhanWidget.scheduleNextMinute(c);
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
                m.updateAppWidget(id, w.build(c));
            }
        } catch (Exception ignored) { }
    }
}
