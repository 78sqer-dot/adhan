package sy.adhan.app;

import android.content.Context;
import android.widget.RemoteViews;

public class WidgetSlim extends Widgets {
    protected int layoutId() { return R.layout.widget_slim; }
    protected void bind(Context c, RemoteViews v, WidgetData d, org.json.JSONObject cfg) {
        v.setTextViewText(R.id.w_name, d.nextName);
        v.setTextViewText(R.id.w_city, (d.city == null || d.city.length() == 0 ? "" : d.city + " · ") + (d.nextTime.length() > 0 ? "الأذان " + d.nextTime : ""));
        v.setTextViewText(R.id.w_cd, Widgets.num(d.countdown(), cfg));
        Widgets.ink(v, cfg, R.id.w_cd);
    }
}
