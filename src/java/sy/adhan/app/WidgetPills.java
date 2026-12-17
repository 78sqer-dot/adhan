package sy.adhan.app;

import android.content.Context;
import android.widget.RemoteViews;

public class WidgetPills extends Widgets {
    protected int layoutId() { return R.layout.widget_pills; }
    private static final int[] CELL = {R.id.p_fajr, R.id.p_dhuhr, R.id.p_asr, R.id.p_maghrib, R.id.p_isha};
    private static final int[] TXT = {R.id.p_fajr_t, R.id.p_dhuhr_t, R.id.p_asr_t, R.id.p_maghrib_t, R.id.p_isha_t};

    protected void bind(Context c, RemoteViews v, WidgetData d, org.json.JSONObject cfg) {
        v.setTextViewText(R.id.w_city, d.city);
        for (int i = 0; i < CELL.length; i++) {
            v.setTextViewText(TXT[i], Widgets.num(d.times[i], cfg));
            boolean isNext = d.nextName.equals(d.names[i]);
            v.setInt(CELL[i], "setBackgroundResource", isNext ? R.drawable.widget_gold : R.drawable.widget_pill);
        }
    }
}
