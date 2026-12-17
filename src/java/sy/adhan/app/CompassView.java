package sy.adhan.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.View;

public class CompassView extends View implements SensorEventListener {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path arrow = new Path();
    private final int target;
    private float azimuth = 0f;
    private final SensorManager sm;
    private final float[] gravity = new float[3];
    private final float[] geo = new float[3];
    private boolean hasGravity = false, hasGeo = false;

    public CompassView(Context c, int bearing) {
        super(c);
        target = bearing;
        sm = (SensorManager) c.getSystemService(Context.SENSOR_SERVICE);
        setMinimumHeight((int) dp(280));
        setMinimumWidth((int) dp(280));
    }

    private float dp(float v) { return v * getResources().getDisplayMetrics().density; }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (sm != null) {
            Sensor a = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            Sensor m = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
            if (a != null) sm.registerListener(this, a, SensorManager.SENSOR_DELAY_UI);
            if (m != null) sm.registerListener(this, m, SensorManager.SENSOR_DELAY_UI);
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

    public void onAccuracyChanged(Sensor s, int a) { }

    @Override
    protected void onDraw(Canvas cv) {
        int w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float rad = Math.min(w, h) / 2f - dp(14);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2));
        paint.setColor(0xFF232B36);
        cv.drawCircle(cx, cy, rad, paint);

        paint.setStrokeWidth(dp(3));
        paint.setColor(0xFFE01F2D);
        cv.save();
        cv.rotate(-azimuth, cx, cy);
        paint.setStyle(Paint.Style.FILL);
        arrow.reset();
        arrow.moveTo(cx, cy - rad * 0.72f);
        arrow.lineTo(cx - rad * 0.16f, cy + rad * 0.18f);
        arrow.lineTo(cx, cy + rad * 0.06f);
        arrow.lineTo(cx + rad * 0.16f, cy + rad * 0.18f);
        arrow.close();
        cv.rotate(target, cx, cy);
        cv.drawPath(arrow, paint);
        cv.restore();

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFFF3F5F8);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(dp(15));
        cv.drawText("الكعبة " + target + "°", cx, cy + rad * 0.62f, paint);
        paint.setColor(0xFF8892A0);
        paint.setTextSize(dp(12));
        cv.drawText("وجّه أعلى الشاشة نحو السهم الأحمر", cx, cy + rad * 0.82f, paint);
    }
}
