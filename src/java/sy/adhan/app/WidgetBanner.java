package sy.adhan.app;

import android.content.Context;
import android.widget.RemoteViews;

public class WidgetBanner extends Widgets {
    protected int layoutId() { return R.layout.widget_banner; }
    protected void bind(Context c, RemoteViews v, WidgetData d, org.json.JSONObject cfg) {
        String h = d.hDay.length() == 0 ? d.gDate : (d.hDay + " " + d.hMonth);
        v.setTextViewText(R.id.w_hdate, Widgets.num(h, cfg));
        v.setTextViewText(R.id.w_city, d.city);
    }
}
