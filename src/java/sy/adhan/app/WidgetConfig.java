package sy.adhan.app;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import org.json.JSONObject;

/** إعدادات كل ودجت على حدة: الخلفية، لون الأرقام، شكل الأرقام، والآية. */
public class WidgetConfig extends Activity {

    private int widgetId = AppWidgetManager.INVALID_APPWIDGET_ID;
    private JSONObject cfg = new JSONObject();

    private static final String[] BG_KEYS = {"glass", "clear", "gold"};
    private static final String[] BG_LABELS = {"زجاج أسود", "شفاف", "ذهبي"};
    private static final String[] INK_KEYS = {"#EDF1F6", "#FFFFFF", "#D9C08C", "#8A93A0"};
    private static final String[] INK_LABELS = {"فضي", "أبيض", "ذهبي", "رمادي"};
    private static final String[] DIG_KEYS = {"latin", "arabic"};
    private static final String[] DIG_LABELS = {"123 لاتيني", "١٢٣ عربي"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setResult(RESULT_CANCELED);
        Intent it = getIntent();
        Bundle ex = it != null ? it.getExtras() : null;
        if (ex != null) widgetId = ex.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID) { finish(); return; }
        cfg = WidgetData.cfg(this, widgetId);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0B0C0E"));
        int pad = (int) (18 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("تخصيص الودجت");
        title.setTextColor(Color.parseColor("#EDF1F6"));
        title.setTextSize(18);
        root.addView(title);

        addRow(root, "الخلفية", BG_LABELS, BG_KEYS, "bg", "glass");
        addRow(root, "لون الأرقام", INK_LABELS, INK_KEYS, "ink", "#EDF1F6");
        addRow(root, "شكل الأرقام", DIG_LABELS, DIG_KEYS, "digits", "latin");

        TextView vl = new TextView(this);
        vl.setText("آية اليوم");
        vl.setTextColor(Color.parseColor("#8A93A0"));
        vl.setTextSize(12);
        vl.setPadding(0, pad, 0, 4);
        root.addView(vl);
        LinearLayout verseRow = new LinearLayout(this);
        verseRow.setOrientation(LinearLayout.HORIZONTAL);
        verseRow.setGravity(Gravity.CENTER_VERTICAL);
        final Button vbtn = new Button(this);
        vbtn.setText(verseLabel());
        vbtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View x) {
                int cur = cfg.optInt("verse", -1);
                cur = cur + 1;
                if (cur >= WidgetVerse.TEXT.length) cur = -1;
                try { cfg.put("verse", cur); } catch (Exception ignored) { }
                persist();
                vbtn.setText(verseLabel());
            }
        });
        verseRow.addView(vbtn);
        root.addView(verseRow);

        Button save = new Button(this);
        save.setText("تم");
        save.setOnClickListener(new View.OnClickListener() {
            public void onClick(View x) { save(); }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = pad;
        root.addView(save, lp);

        setContentView(root);
    }

    private String verseLabel() {
        int cur = cfg.optInt("verse", -1);
        if (cur < 0 || cur >= WidgetVerse.TEXT.length) return "تلقائي — آية اليوم";
        return WidgetVerse.REF[cur];
    }

    private void addRow(LinearLayout root, String title, String[] labels, String[] keys, final String key, String def) {
        TextView t = new TextView(this);
        t.setText(title);
        t.setTextColor(Color.parseColor("#8A93A0"));
        t.setTextSize(12);
        t.setPadding(0, (int) (14 * getResources().getDisplayMetrics().density), 0, 4);
        root.addView(t);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        for (int i = 0; i < keys.length; i++) {
            final String val = keys[i];
            Button btn = new Button(this);
            btn.setText(labels[i]);
            btn.setTextSize(11);
            boolean on = val.equals(cfg.optString(key, def));
            btn.setAlpha(on ? 1f : 0.5f);
            btn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View x) {
                    try { cfg.put(key, val); } catch (Exception ignored) { }
                    persist();
                    rebuild();
                }
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            row.addView(btn, lp);
        }
        root.addView(row);
    }

    private void rebuild() { recreate(); }

    /** يحفظ الاختيار فوراً: recreate() بيعيد قراءة الإعدادات من التخزين، فبدون هالخطوة بينمسح الاختيار. */
    private void persist() {
        try {
            SharedPreferences p = getSharedPreferences("adhan", MODE_PRIVATE);
            p.edit().putString("wcfg_" + widgetId, cfg.toString()).apply();
            Widgets.updateOne(this, widgetId);
        } catch (Exception ignored) { }
    }

    private void save() {
        persist();
        Intent res = new Intent();
        res.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId);
        setResult(RESULT_OK, res);
        finish();
    }
}
