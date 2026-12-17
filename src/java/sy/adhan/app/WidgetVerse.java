package sy.adhan.app;

import android.content.Context;
import android.widget.RemoteViews;
import java.util.Calendar;

public class WidgetVerse extends Widgets {
    protected int layoutId() { return R.layout.widget_verse; }

    /* نصوص عثمانية كما وردت من مصحف المدينة (تحقّق: api.alquran.cloud — quran-uthmani) */
    static final String[] TEXT = {
            "فَإِنَّ مَعَ ٱلْعُسْرِ يُسْرًا",
            "إِنَّ مَعَ ٱلْعُسْرِ يُسْرًۭا",
            "فَٱذْكُرُونِىٓ أَذْكُرْكُمْ وَٱشْكُرُوا۟ لِى وَلَا تَكْفُرُونِ",
            "وَلَا تَهِنُوا۟ وَلَا تَحْزَنُوا۟ وَأَنتُمُ ٱلْأَعْلَوْنَ إِن كُنتُم مُّؤْمِنِينَ"
    };
    static final String[] REF = {"الشرح ٥", "الشرح ٦", "البقرة ١٥٢", "آل عمران ١٣٩"};

    protected void bind(Context c, RemoteViews v, WidgetData d, org.json.JSONObject cfg) {
        int doy = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);
        int i = Math.abs(doy) % TEXT.length;
        int manual = cfg.optInt("verse", -1);
        if (manual >= 0 && manual < TEXT.length) i = manual;
        v.setTextViewText(R.id.w_verse, TEXT[i]);
        v.setTextViewText(R.id.w_ref, REF[i]);
    }
}
