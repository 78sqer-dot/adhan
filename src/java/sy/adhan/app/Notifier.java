package sy.adhan.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Build;

public class Notifier {

    /* v2: قنوات جديدة — أندرويد ما بيسمح بتغيير الصوت/الأهمية لقناة موجودة،
       فأي إصلاح بالصوت لازمه معرّف جديد. القديمة بتنحذف بـensureChannels. */
    public static final String CH_PRAYER_APP = "prayer_v2_app";
    public static final String CH_PRAYER_SYS = "prayer_v2_sys";
    public static final String CH_PRE_APP = "pre_v2_app";
    public static final String CH_PRE_SYS = "pre_v2_sys";
    public static final String CH_DHIKR_APP = "dhikr_v2_app";
    public static final String CH_DHIKR_SYS = "dhikr_v2_sys";

    private static final String[] OLD_CHANNELS = {
            "prayer_app_v1", "prayer_sys_v1", "pre_app_v1", "pre_sys_v1", "dhikr_app_v1", "dhikr_sys_v1"
    };

    /** القناة المستعملة حالياً لإشعارات الصلاة — للانتقال لإعداداتها من التطبيق. */
    public static String currentPrayerChannel(Context c) {
        return "app".equals(soundMode(c)) ? CH_PRAYER_APP : CH_PRAYER_SYS;
    }

    /* اسم المورد بدل رقمه: رقم المورد بيتغيّر مع كل بناء، والقناة بتحفظ الـURI،
       فكان الصوت بيضيع بعد أي تحديث. */
    private static Uri toneUri(Context c) {
        return Uri.parse("android.resource://" + c.getPackageName() + "/raw/tone4");
    }

    private static String soundMode(Context c) {
        SharedPreferences p = c.getSharedPreferences("adhan", Context.MODE_PRIVATE);
        return p.getString("sound", "app");
    }

    private static void channel(Context c, String id, String name, String desc, int importance,
                                boolean sound, boolean useAppTone, long[] pattern, int usage) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        NotificationChannel ch = new NotificationChannel(id, name, importance);
        ch.setDescription(desc);
        ch.enableVibration(pattern != null);
        if (pattern != null) ch.setVibrationPattern(pattern);
        ch.setShowBadge(true);
        ch.enableLights(true);
        ch.setLightColor(0xFFD9C08C);
        ch.setLockscreenVisibility(Notification.VISIBILITY_PUBLIC);
        if (sound) {
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(usage)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            ch.setSound(useAppTone ? toneUri(c) : android.provider.Settings.System.DEFAULT_NOTIFICATION_URI, attrs);
        } else {
            ch.setSound(null, null);
        }
        nm.createNotificationChannel(ch);
    }

    public static void ensureChannels(Context c) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;
        long[] pray = new long[]{0, 400, 220, 400};
        long[] soft = new long[]{0, 200};
        boolean en = en(c);
        String chPray = en ? "Prayer notification" : "إشعار الصلاة";
        String chPraySys = en ? "Prayer notification (phone sound)" : "إشعار الصلاة (نغمة التلفون)";
        String chPre = en ? "Before adhan" : "تنبيه قبل الأذان";
        String chPreSys = en ? "Before adhan (phone sound)" : "تنبيه قبل الأذان (نغمة التلفون)";
        String chDhikr = en ? "Dhikr reminders" : "إشعارات الذكر";
        String chDhikrSys = en ? "Dhikr reminders (phone sound)" : "إشعارات الذكر (نغمة التلفون)";
        String dPray = en ? "Adhan time alert" : "تنبيه وقت الأذان";
        String dPre = en ? "Ten minutes before the prayer" : "تنبيه قبل الصلاة بعشر دقائق";
        String dDhikr = en ? "An hourly dhikr" : "ذكر كل ساعة";
        channel(c, CH_PRAYER_APP, chPray, dPray, NotificationManager.IMPORTANCE_HIGH, true, true, pray, AudioAttributes.USAGE_ALARM);
        channel(c, CH_PRAYER_SYS, chPraySys, dPray, NotificationManager.IMPORTANCE_HIGH, true, false, pray, AudioAttributes.USAGE_ALARM);
        channel(c, CH_PRE_APP, chPre, dPre, NotificationManager.IMPORTANCE_HIGH, true, true, soft, AudioAttributes.USAGE_ALARM);
        channel(c, CH_PRE_SYS, chPreSys, dPre, NotificationManager.IMPORTANCE_HIGH, true, false, soft, AudioAttributes.USAGE_ALARM);
        channel(c, CH_DHIKR_APP, chDhikr, dDhikr, NotificationManager.IMPORTANCE_DEFAULT, true, true, soft, AudioAttributes.USAGE_NOTIFICATION);
        channel(c, CH_DHIKR_SYS, chDhikrSys, dDhikr, NotificationManager.IMPORTANCE_DEFAULT, true, false, soft, AudioAttributes.USAGE_NOTIFICATION);
        for (String old : OLD_CHANNELS) {
            try { nm.deleteNotificationChannel(old); } catch (Exception ignored) { }
        }
    }

    private static String channelFor(Context c, String kind) {
        boolean app = "app".equals(soundMode(c));
        if ("pre".equals(kind)) return app ? CH_PRE_APP : CH_PRE_SYS;
        if ("dhikr".equals(kind)) return app ? CH_DHIKR_APP : CH_DHIKR_SYS;
        return app ? CH_PRAYER_APP : CH_PRAYER_SYS;
    }

    /* هل الواجهة إنكليزية؟ (تُقرأ من إعدادات التطبيق المحفوظة) */
    private static boolean en(Context c) {
        try {
            String cfg = c.getSharedPreferences("adhan", Context.MODE_PRIVATE).getString("config", "");
            return cfg != null && cfg.indexOf("\"lang\":\"en\"") >= 0;
        } catch (Exception e) { return false; }
    }

    private static String pNameEN(String key) {
        if ("fajr".equals(key)) return "Fajr";
        if ("dhuhr".equals(key)) return "Dhuhr";
        if ("asr".equals(key)) return "Asr";
        if ("maghrib".equals(key)) return "Maghrib";
        if ("isha".equals(key)) return "Isha";
        return null;
    }

    public static void show(Context c, String kind, String key, String name, String time, String text) {
        ensureChannels(c);
        NotificationManager nm = (NotificationManager) c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return;

        boolean english = en(c);
        String enName = pNameEN(key);
        if (english && enName != null) name = enName;
        String title, body;
        if (english) {
            if ("dhikr".equals(kind)) {
                title = "Hourly dhikr";
                body = text;
            } else if ("pre".equals(kind)) {
                title = "Soon — " + name;
                body = "Adhan at " + time;
            } else if ("imsak".equals(kind)) {
                title = "Imsak " + time;
                body = "Stop eating and drinking";
            } else if ("iftar".equals(kind)) {
                title = "Iftar " + time;
                body = "Time to break the fast";
            } else {
                title = "It is time for " + name;
                body = "Adhan at " + time;
            }
        } else if ("dhikr".equals(kind)) {
            title = "ذكر الساعة";
            body = text;
        } else if ("pre".equals(kind)) {
            title = "بعد قليل — " + name;
            body = "الأذان " + time;
        } else if ("imsak".equals(kind)) {
            title = "الإمساك " + time;
            body = "أمسِك عن الطعام والشراب";
        } else if ("iftar".equals(kind)) {
            title = "الإفطار " + time;
            body = "حان وقت الإفطار";
        } else {
            title = "حان وقت صلاة " + name;
            body = "الأذان " + time;
        }

        Intent open = new Intent(c, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        int smallIcon = R.drawable.ic_notify;
        Notification.Builder b;
        if (Build.VERSION.SDK_INT >= 26) {
            b = new Notification.Builder(c, channelFor(c, kind));
        } else {
            b = new Notification.Builder(c);
            b.setPriority(Notification.PRIORITY_HIGH);
            b.setDefaults(Notification.DEFAULT_VIBRATE);
            boolean app = "app".equals(soundMode(c));
            if (app) b.setSound(toneUri(c));
            else b.setSound(android.provider.Settings.System.DEFAULT_NOTIFICATION_URI);
        }
        b.setContentTitle(title)
                .setContentText(body)
                .setStyle(new Notification.BigTextStyle().bigText(body))
                .setSmallIcon(smallIcon)
                .setAutoCancel(true)
                .setContentIntent(pi)
                .setCategory("dhikr".equals(kind) ? Notification.CATEGORY_REMINDER : Notification.CATEGORY_ALARM)
                .setOnlyAlertOnce(false)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setShowWhen(true);
        // يبان على الشاشة المقفلة متل المنبّه (يحتاج إذن USE_FULL_SCREEN_INTENT على أندرويد 14+)
        if (!"dhikr".equals(kind)) {
            try {
                b.setFullScreenIntent(pi, true);
                b.setPriority(Notification.PRIORITY_MAX);
                if (Build.VERSION.SDK_INT < 26) b.setDefaults(Notification.DEFAULT_VIBRATE | Notification.DEFAULT_LIGHTS);
            } catch (Exception ignored) { }
        }
        if (Build.VERSION.SDK_INT < 26) b.setVibrate(new long[]{0, 400, 220, 400});

        int id = (int) (System.currentTimeMillis() % 100000);
        nm.notify(id, b.build());
    }
}
