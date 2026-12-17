package sy.adhan.app;

import android.content.Context;
import android.widget.RemoteViews;

public class WidgetPair extends Widgets {
    protected int layoutId() { return R.layout.widget_pair; }
    protected void bind(Context c, RemoteViews v, WidgetData d, org.json.JSONObject cfg) {
        v.setTextViewText(R.id.w_name, d.curName.length() == 0 ? "—" : d.curName);
        v.setTextViewText(R.id.w_time, Widgets.num(d.curTime.length() == 0 ? "--:--" : d.curTime, cfg));
        v.setTextViewText(R.id.w_name2, d.nextName);
        v.setTextViewText(R.id.w_time2, Widgets.num(d.nextTime.length() == 0 ? "--:--" : d.nextTime, cfg));
        Widgets.ink(v, cfg, R.id.w_time2);
    }
}
