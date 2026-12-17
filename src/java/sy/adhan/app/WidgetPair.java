package sy.adhan.app;

import android.content.Context;
import android.widget.RemoteViews;

public class WidgetPair extends Widgets {
    protected int layoutId() { return R.layout.widget_pair; }
    protected void bind(Context c, RemoteViews v, WidgetData d) {
        v.setTextViewText(R.id.w_name, d.curName.length() == 0 ? "—" : d.curName);
        v.setTextViewText(R.id.w_time, d.curTime.length() == 0 ? "--:--" : d.curTime);
        v.setTextViewText(R.id.w_name2, d.nextName);
        v.setTextViewText(R.id.w_time2, d.nextTime.length() == 0 ? "--:--" : d.nextTime);
    }
}
