package sy.adhan.app;

import android.content.Context;
import android.widget.RemoteViews;

public class WidgetHijri extends Widgets {
    protected int layoutId() { return R.layout.widget_hijri; }
    protected void bind(Context c, RemoteViews v, WidgetData d) {
        v.setTextViewText(R.id.w_hday, d.hDay.length() == 0 ? "—" : d.hDay);
        v.setTextViewText(R.id.w_hmonth, d.hMonth);
        v.setTextViewText(R.id.w_gdate, d.gDate);
    }
}
