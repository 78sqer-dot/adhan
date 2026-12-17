package sy.adhan.app;

import android.content.Context;
import android.widget.RemoteViews;
import java.util.Calendar;

public class WidgetMonth extends Widgets {
    protected int layoutId() { return R.layout.widget_month; }

    private static final int[] IDS = new int[42];
    static {
        int[][] ids = new int[6][7];
        ids[0][0] = R.id.m_0_0; ids[0][1] = R.id.m_0_1; ids[0][2] = R.id.m_0_2; ids[0][3] = R.id.m_0_3;
        ids[0][4] = R.id.m_0_4; ids[0][5] = R.id.m_0_5; ids[0][6] = R.id.m_0_6;
        ids[1][0] = R.id.m_1_0; ids[1][1] = R.id.m_1_1; ids[1][2] = R.id.m_1_2; ids[1][3] = R.id.m_1_3;
        ids[1][4] = R.id.m_1_4; ids[1][5] = R.id.m_1_5; ids[1][6] = R.id.m_1_6;
        ids[2][0] = R.id.m_2_0; ids[2][1] = R.id.m_2_1; ids[2][2] = R.id.m_2_2; ids[2][3] = R.id.m_2_3;
        ids[2][4] = R.id.m_2_4; ids[2][5] = R.id.m_2_5; ids[2][6] = R.id.m_2_6;
        ids[3][0] = R.id.m_3_0; ids[3][1] = R.id.m_3_1; ids[3][2] = R.id.m_3_2; ids[3][3] = R.id.m_3_3;
        ids[3][4] = R.id.m_3_4; ids[3][5] = R.id.m_3_5; ids[3][6] = R.id.m_3_6;
        ids[4][0] = R.id.m_4_0; ids[4][1] = R.id.m_4_1; ids[4][2] = R.id.m_4_2; ids[4][3] = R.id.m_4_3;
        ids[4][4] = R.id.m_4_4; ids[4][5] = R.id.m_4_5; ids[4][6] = R.id.m_4_6;
        ids[5][0] = R.id.m_5_0; ids[5][1] = R.id.m_5_1; ids[5][2] = R.id.m_5_2; ids[5][3] = R.id.m_5_3;
        ids[5][4] = R.id.m_5_4; ids[5][5] = R.id.m_5_5; ids[5][6] = R.id.m_5_6;
        int k = 0;
        for (int r = 0; r < 6; r++) for (int col = 0; col < 7; col++) IDS[k++] = ids[r][col];
    }

    protected void bind(Context c, RemoteViews v, WidgetData d, org.json.JSONObject cfg) {
        Calendar cal = Calendar.getInstance();
        int today = cal.get(Calendar.DAY_OF_MONTH);
        int days = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        cal.set(Calendar.DAY_OF_MONTH, 1);
        int firstCol = cal.get(Calendar.DAY_OF_WEEK) - 1; /* الأحد = 0 */
        int col0 = (firstCol + 1) % 7;                     /* نبدأ بالأحد */
        v.setTextViewText(R.id.w_month, Widgets.num(d.gMonth.length() == 0 ? d.gDate : d.gMonth, cfg));
        v.setTextViewText(R.id.w_hmonth, Widgets.num(d.hMonth, cfg));
        int day = 1;
        for (int i = 0; i < 42; i++) {
            int row = i / 7, col = i % 7;
            boolean filled = (i >= col0) && (day <= days);
            if (filled) {
                v.setTextViewText(IDS[i], Widgets.num(String.valueOf(day), cfg));
                v.setTextColor(IDS[i], day == today ? 0xFFD9C08C : 0xFFEDF1F6);
                day++;
            } else {
                v.setTextViewText(IDS[i], "");
            }
        }
    }
}
