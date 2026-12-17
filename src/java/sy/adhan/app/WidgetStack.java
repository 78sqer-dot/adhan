package sy.adhan.app;

import android.content.Context;
import android.widget.RemoteViews;

public class WidgetStack extends Widgets {
    protected int layoutId() { return R.layout.widget_stack; }
    protected void bind(Context c, RemoteViews v, WidgetData d, org.json.JSONObject cfg) {
        v.setTextViewText(R.id.w_name, d.nextName);
        v.setTextViewText(R.id.w_cd, Widgets.num(d.countdown(), cfg));
        v.setTextViewText(R.id.w_time, Widgets.num(d.nextTime, cfg));
        Widgets.ink(v, cfg, R.id.w_cd);
    }
}
