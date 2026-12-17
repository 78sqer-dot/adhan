package sy.adhan.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.widget.RemoteViews;

public class WidgetRing extends Widgets {
    protected int layoutId() { return R.layout.widget_ring; }

    static Bitmap ring(int size, float progress) {
        Bitmap bm = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bm);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(size * 0.035f);
        p.setColor(0xFF23272D);
        cv.drawCircle(size / 2f, size / 2f, size * 0.44f, p);
        p.setColor(0xFFD9C08C);
        p.setStrokeCap(Paint.Cap.ROUND);
        float sweep = 360f * Math.max(0f, Math.min(1f, progress));
        cv.drawArc(new RectF(size * 0.06f, size * 0.06f, size * 0.94f, size * 0.94f), -90f, sweep, false, p);
        return bm;
    }

    protected void bind(Context c, RemoteViews v, WidgetData d, org.json.JSONObject cfg) {
        long now = System.currentTimeMillis();
        float progress = 0f;
        if (d.nextAt > d.prevAt && d.prevAt > 0) {
            progress = (float) (now - d.prevAt) / (float) (d.nextAt - d.prevAt);
        }
        v.setImageViewBitmap(R.id.w_ring, ring(300, progress));
        v.setTextViewText(R.id.w_name, d.nextName);
        v.setTextViewText(R.id.w_cd, Widgets.num(d.countdown(), cfg));
        v.setTextViewText(R.id.w_time, Widgets.num(d.nextTime, cfg));
        Widgets.ink(v, cfg, R.id.w_cd);
    }
}
