package sy.adhan.app;

import android.content.Context;
import android.widget.RemoteViews;

public class WidgetRing4 extends Widgets {
    protected int layoutId() { return R.layout.widget_ring4; }
    protected void bind(Context c, RemoteViews v, WidgetData d, org.json.JSONObject cfg) {
        long now = System.currentTimeMillis();
        float progress = 0f;
        if (d.nextAt > d.prevAt && d.prevAt > 0) {
            progress = (float) (now - d.prevAt) / (float) (d.nextAt - d.prevAt);
        }
        v.setImageViewBitmap(R.id.w_ring, WidgetRing.ring(600, progress));
        v.setTextViewText(R.id.w_name, d.nextName);
        v.setTextViewText(R.id.w_cd, Widgets.num(d.countdown(), cfg));
        v.setTextViewText(R.id.w_time, Widgets.num(d.nextTime, cfg));
        Widgets.ink(v, cfg, R.id.w_cd);
    }
}
