package sy.adhan.app;

import android.content.Context;
import android.widget.RemoteViews;

public class WidgetHijri extends Widgets {
    protected int layoutId() { return R.layout.widget_hijri; }
    protected void bind(Context c, RemoteViews v, WidgetData d, org.json.JSONObject cfg) {
        v.setTextViewText(R.id.w_hday, Widgets.num(d.hDay.length() == 0 ? "—" : d.hDay, cfg));
        Widgets.ink(v, cfg, R.id.w_hday);
        v.setTextViewText(R.id.w_hmonth, Widgets.num(d.hMonth, cfg));
        v.setTextViewText(R.id.w_gdate, Widgets.num(d.gDate, cfg));
    }
}
