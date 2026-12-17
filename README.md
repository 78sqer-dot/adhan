# أذان — مواقيت الصلاة لسوريا ولبنان

تطبيق أندرويد عربي (RTL) بلا إنترنت: مواقيت الصلوات الخمس، عدّاد للصلاة القادمة، إشعار قبل الأذان وعند الأذان، أذكار وأدعية مع عدّاد، وإشعار ذكر كل ساعة.

- صفحة التركيب: https://78sqer-dot.github.io/adhan/
- تحميل مباشر: https://github.com/78sqer-dot/adhan/releases/download/adhan-v10.1/adhan.apk
- الحساب: معادلات فلكية محلية (زوايا الفجر/العشاء حسب الطريقة المختارة، مذهب العصر، تعديل ±دقائق)، والمنطقة الزمنية من قاعدة الجهاز (`Asia/Damascus`, `Asia/Beirut`) — بلا أي API.
- الموثوقية: `AlarmManager.setExactAndAllowWhileIdle` + قنوات إشعارات + استثناء البطارية.

## البنية
- `src/web` — واجهة التطبيق (HTML/CSS/JS) وهي نفسها المحزومة في `assets`.
- `src/java` — الطبقة الأصلية: الجدولة، الإشعارات، الموقع، البوصلة.
- `src/build.sh` — بناء APK بلا Gradle (aapt2 + ecj + d8 + apksigner).

## البناء
```
cd src && ./build.sh
```
يتطلب Android SDK build-tools 34 و`android.jar` (API 35) وecj.
