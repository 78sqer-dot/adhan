package sy.adhan.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** يشغّل تحديث الودجت كل دقيقة وقت ما تكون الشاشة مولّعة، ويوقف لما تنطفي. */
public class WidgetTicker extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        String a = i.getAction();
        if (a == null) return;
        if (Intent.ACTION_SCREEN_ON.equals(a) || Intent.ACTION_USER_PRESENT.equals(a)
                || Intent.ACTION_TIME_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) {
            AdhanWidget.updateAll(c);
            AdhanWidget.scheduleNextMinute(c);
        } else if (Intent.ACTION_SCREEN_OFF.equals(a)) {
            AdhanWidget.cancelMinute(c);
        }
    }
}
