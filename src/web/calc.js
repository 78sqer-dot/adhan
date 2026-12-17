/* حساب مواقيت الصلاة محلياً — بلا إنترنت. نسخة مرجعية تُختبر مقابل Aladhan. */
(function (root) {
  var D2R = Math.PI / 180, R2D = 180 / Math.PI;

  function sin(d) { return Math.sin(d * D2R); }
  function cos(d) { return Math.cos(d * D2R); }
  function tan(d) { return Math.tan(d * D2R); }
  function asin(x) { return R2D * Math.asin(x); }
  function acos(x) { return R2D * Math.acos(x); }
  function atan2(y, x) { return R2D * Math.atan2(y, x); }
  function acot(x) { return R2D * Math.atan(1 / x); }
  function fixAngle(a) { a = a - 360 * Math.floor(a / 360); return a < 0 ? a + 360 : a; }
  function fixHour(a) { a = a - 24 * Math.floor(a / 24); return a < 0 ? a + 24 : a; }

  function julian(y, m, d) {
    if (m <= 2) { y -= 1; m += 12; }
    var A = Math.floor(y / 100), B = 2 - A + Math.floor(A / 4);
    return Math.floor(365.25 * (y + 4716)) + Math.floor(30.6001 * (m + 1)) + d + B - 1524.5;
  }

  function sunPosition(jd) {
    var D = jd - 2451545.0;
    var g = fixAngle(357.529 + 0.98560028 * D);
    var q = fixAngle(280.459 + 0.98564736 * D);
    var L = fixAngle(q + 1.915 * sin(g) + 0.020 * sin(2 * g));
    var e = 23.439 - 0.00000036 * D;
    var RA = fixHour(atan2(cos(e) * sin(L), cos(L)) / 15);
    var decl = asin(sin(e) * sin(L));
    var eqt = q / 15 - RA;
    if (eqt > 12) eqt -= 24;
    if (eqt < -12) eqt += 24;
    return { decl: decl, eqt: eqt };
  }

  // الزمن الشمسي لمنتصف النهار (بالساعات، بتوقيت المكان المحلي)
  function midDay(eqt, tz, lng) { return fixHour(12 - eqt - lng / 15 + tz); }

  // الزمن الذي تكون فيه الشمس على ارتفاع angle درجة (قبل/بعد الظهر)
  function sunAngleTime(angle, decl, lat, midDayT, dir) {
    var v = (-sin(angle) - sin(decl) * sin(lat)) / (cos(decl) * cos(lat));
    if (v > 1 || v < -1) return NaN; // ظاهرة خطوط العرض العالية
    return midDayT + dir * acos(v) / 15;
  }

  function asrAngle(shadow, decl, lat) {
    return -acot(shadow + tan(Math.abs(lat - decl)));
  }

  // تصحيح خطوط العرض العالية: نسبة الليل
  function adjustHL(values, nightPortion, night, fajr, isha) {
    var fajrDiff = nightPortion(fajr);
    var ishaDiff = nightPortion(isha);
    if (isNaN(values.fajr) || isNaN(values.isha)) {
      if (isNaN(values.fajr)) values.fajr = values.sunrise - fajrDiff;
      if (isNaN(values.isha)) values.isha = values.sunset + ishaDiff;
      return;
    }
    if (values.fajr > values.sunrise - fajrDiff) values.fajr = values.sunrise - fajrDiff;
    if (values.isha < values.sunset + ishaDiff) values.isha = values.sunset + ishaDiff;
  }

  var METHODS = {
    // درجات الفجر والعشاء المعتمدة لكل طريقة
    mwl:        { fajr: 18, isha: 17, label: 'رابطة العالم الإسلامي (18/17)' },
    syria:      { fajr: 18, isha: 17, label: 'أوقاف سوريا (18/17)' },
    lebanon:    { fajr: 18, isha: 17, label: 'دار الفتوى — لبنان (18/17)' },
    umm_alqura: { fajr: 18.5, isha: 90 / 60, label: 'أم القرى — مكة (18.5 / 90 دقيقة)' },
    isna:       { fajr: 15, isha: 15, label: 'ISNA — أمريكا (15/15)' },
    egypt:      { fajr: 19.5, isha: 17.5, label: 'الهيئة المصرية (19.5/17.5)' },
    karachi:    { fajr: 18, isha: 18, label: 'كراتشي (18/18)' },
    dubai:      { fajr: 18.2, isha: 18.2, label: 'الإمارات (18.2/18.2)' }
  };

  /* opts: {date:{y,m,d}, lat, lng, tz (ساعات), method, asr:'standard'|'hanafi',
            imsakMinutes, adjust:{fajr,dhuhr,asr,maghrib,isha}} */
  function compute(opts) {
    var y = opts.date.y, m = opts.date.m, d = opts.date.d;
    var lat = opts.lat, lng = opts.lng, tz = opts.tz;
    var method = METHODS[opts.method] || METHODS.mwl;
    var shadow = opts.asr === 'hanafi' ? 2 : 1;

    var jd = julian(y, m, d) - lng / (15 * 24);
    var sun = sunPosition(jd);
    var decl = sun.decl;
    var mid = midDay(sun.eqt, tz, lng);

    var sunrise = sunAngleTime(0.833, decl, lat, mid, -1);
    var sunset = sunAngleTime(0.833, decl, lat, mid, 1);
    var dhuhr = mid + 0.0;
    var asr = sunAngleTime(asrAngle(shadow, decl, lat), decl, lat, mid, 1);

    var fajr, isha;
    if (opts.method === 'umm_alqura') {
      fajr = sunAngleTime(method.fajr, decl, lat, mid, -1);
      isha = sunset + method.isha; // 90 دقيقة بعد المغرب
    } else {
      fajr = sunAngleTime(method.fajr, decl, lat, mid, -1);
      isha = sunAngleTime(method.isha, decl, lat, mid, 1);
    }

    var night = fixHour(sunrise + 24 - sunset);
    var portion = function (angle) {
      if (angle === 'angle') return night / 60 * (method.fajr || 18);
      return night / 2;
    };
    adjustHL({ fajr: fajr, isha: isha, sunrise: sunrise, sunset: sunset }, portion, night, method.fajr, method.isha);

    var adj = opts.adjust || {};
    var add = function (v, k) { return v + (adj[k] || 0) / 60; };

    var out = {
      fajr: add(fajr, 'fajr'),
      sunrise: sunrise,
      dhuhr: add(dhuhr, 'dhuhr'),
      asr: add(asr, 'asr'),
      maghrib: add(sunset, 'maghrib'),
      isha: add(isha, 'isha')
    };
    out.imsak = out.fajr - (opts.imsakMinutes == null ? 10 : opts.imsakMinutes) / 60;
    out.iftar = out.maghrib;
    return out;
  }

  function hhmm(h) {
    if (isNaN(h)) return '--:--';
    h = fixHour(h);
    var total = Math.round(h * 60);
    var hh = Math.floor(total / 60) % 24, mm = total % 60;
    return (hh < 10 ? '0' : '') + hh + ':' + (mm < 10 ? '0' : '') + mm;
  }

  var api = { compute: compute, hhmm: hhmm, METHODS: METHODS, julian: julian };
  if (typeof module !== 'undefined' && module.exports) module.exports = api;
  else root.AdhanCalc = api;
})(this);
