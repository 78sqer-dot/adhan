package sy.adhan.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.View;

/**
 * بوصلة القبلة: حلقة زجاجية، اتجاه الكعبة سهم ذهبي، وتصحيح انحراف البوصلة
 * المغناطيسي (declination) إذا توفرت الإحداثيات. إذا الجهاز بلا مقياس مغناطيسي
 * تظهر رسالة صريحة والاتجاه يُعرض بالنسبة للشمال.
 */
public class CompassView extends View implements SensorEventListener {

    private static final int GOLD = 0xFFD9C08C;
    private static final int INK = 0xFFEDF1F6;
    private static final int MUTED = 0xFF8A93A0;
    private static final int LINE = 0xFF2A2F37;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path arrow = new Path();
    private final Path kaaba = new Path();
    private final int target;
    private final float declination;
    private float azimuth = 0f;
    private final SensorManager sm;
    private final float[] gravity = new float[3];
    private final float[] geo = new float[3];
    private boolean hasGravity = false, hasGeo = false, hasSensor = false, lowAccuracy = false;

    public CompassView(Context c, int bearing, float declinationDeg) {
        super(c);
        target = ((bearing % 360) + 360) % 360;
        declination = declinationDeg;
        sm = (SensorManager) c.getSystemService(Context.SENSOR_SERVICE);
        setMinimumHeight((int) dp(300));
        setMinimumWidth((int) dp(300));
    }

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (sm != null) {
            Sensor a = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            Sensor m = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
            if (m != null) {
                hasSensor = true;
                if (a != null) sm.registerListener(this, a, SensorManager.SENSOR_DELAY_UI);
                sm.registerListener(this, m, SensorManager.SENSOR_DELAY_UI);
            }
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (sm != null) sm.unregisterListener(this);
    }

    public void onSensorChanged(SensorEvent e) {
        if (e.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(e.values, 0, gravity, 0, 3);
            hasGravity = true;
        } else if (e.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(e.values, 0, geo, 0, 3);
            hasGeo = true;
        }
        if (hasGravity && hasGeo) {
            float[] r = new float[9], o = new float[3];
            if (SensorManager.getRotationMatrix(r, null, gravity, geo)) {
                SensorManager.getOrientation(r, o);
                azimuth = (float) Math.toDegrees(o[0]);
                invalidate();
            }
        }
    }

    public void onAccuracyChanged(Sensor s, int a) {
        if (s != null && s.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            lowAccuracy = (a == SensorManager.SENSOR_STATUS_UNRELIABLE);
        }
    }

    @Override
    protected void onDraw(Canvas cv) {
        int w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f - dp(8);
        float rad = Math.min(w, h) / 2f - dp(18);

        // حلقة خارجية رفيعة
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));
        paint.setColor(LINE);
        cv.drawCircle(cx, cy, rad, paint);
        paint.setColor(0x14FFFFFF);
        paint.setStrokeWidth(dp(10));
        cv.drawCircle(cx, cy, rad - dp(6), paint);

        // علامات الدرجات
        for (int i = 0; i < 72; i++) {
            float a = i * 5f;
            boolean major = (i % 9 == 0);
            paint.setColor(major ? 0x66FFFFFF : 0x2EFFFFFF);
            paint.setStrokeWidth(major ? dp(1.6f) : dp(1f));
            float len = major ? dp(9) : dp(5);
            double r1 = Math.toRadians(a);
            float x1 = (float) (cx + Math.sin(r1) * (rad - dp(4)));
            float y1 = (float) (cy - Math.cos(r1) * (rad - dp(4)));
            float x2 = (float) (cx + Math.sin(r1) * (rad - dp(4) - len));
            float y2 = (float) (cy - Math.cos(r1) * (rad - dp(4) - len));
            cv.drawLine(x1, y1, x2, y2, paint);
        }

        // الجهات
        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        paint.setTextSize(dp(11));
        paint.setColor(MUTED);
        cv.drawText("شمال", cx, cy - rad + dp(26), paint);
        cv.drawText("جنوب", cx, cy + rad - dp(12), paint);
        cv.drawText("شرق", cx + rad - dp(24), cy + dp(4), paint);
        cv.drawText("غرب", cx - rad + dp(24), cy + dp(4), paint);

        // دوران القرص: الشمال المغناطيسي + الانحراف = الشمال الحقيقي
        float rotation = hasSensor ? (-azimuth + declination) : 0f;
        cv.save();
        cv.rotate(rotation, cx, cy);

        // سهم القبلة
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(GOLD);
        arrow.reset();
        arrow.moveTo(cx, cy - rad * 0.74f);
        arrow.lineTo(cx - rad * 0.13f, cy + rad * 0.02f);
        arrow.lineTo(cx, cy - rad * 0.08f);
        arrow.lineTo(cx + rad * 0.13f, cy + rad * 0.02f);
        arrow.close();
        cv.rotate(target, cx, cy);
        cv.drawPath(arrow, paint);

        // الكعبة الصغيرة عند رأس السهم
        paint.setColor(0xFF141109);
        kaaba.reset();
        kaaba.moveTo(cx, cy - rad * 0.66f);
        kaaba.lineTo(cx - dp(4), cy - rad * 0.60f);
        kaaba.lineTo(cx + dp(4), cy - rad * 0.60f);
        kaaba.close();
        cv.drawPath(kaaba, paint);
        cv.restore();

        // مركز
        paint.setColor(0xFF3A414B);
        cv.drawCircle(cx, cy, dp(3), paint);

        // النصوص
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        paint.setTextSize(dp(30));
        paint.setColor(INK);
        cv.drawText(target + "°", cx, cy + rad * 0.52f, paint);

        paint.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        paint.setTextSize(dp(11.5f));
        paint.setColor(MUTED);
        if (!hasSensor) {
            cv.drawText("جهازك ما فيه بوصلة مغناطيسية", cx, cy + rad * 0.72f, paint);
            cv.drawText("الاتجاه " + target + "° من الشمال", cx, cy + rad * 0.85f, paint);
        } else if (lowAccuracy) {
            cv.drawText("دقّة البوصلة ضعيفة — حرّك التلفون بشكل ٨", cx, cy + rad * 0.72f, paint);
        } else {
            cv.drawText("وجّه أعلى الشاشة نحو السهم الذهبي", cx, cy + rad * 0.72f, paint);
            if (Math.abs(declination) >= 0.5f) {
                cv.drawText("تصحيح الانحراف المغناطيسي " + String.format("%.1f", declination) + "°", cx, cy + rad * 0.85f, paint);
            }
        }
    }
}
