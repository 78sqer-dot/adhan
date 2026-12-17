package sy.adhan.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class AlarmReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        String kind = i.getStringExtra("kind");
        String name = i.getStringExtra("name");
        String time = i.getStringExtra("time");
        String text = i.getStringExtra("text");
        Notifier.show(c, kind == null ? "prayer" : kind, name == null ? "" : name,
                time == null ? "" : time, text == null ? "" : text);
    }
}
