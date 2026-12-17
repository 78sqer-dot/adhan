/* أذان — منطق الواجهة */
(function () {
  var $ = function (s) { return document.querySelector(s); };
  var $$ = function (s) { return Array.prototype.slice.call(document.querySelectorAll(s)); };
  var bridge = window.Android || null;

  var PRAYERS = [
    { key: 'fajr', name: 'الفجر', icon: 'crescent' },
    { key: 'dhuhr', name: 'الظهر', icon: 'sun' },
    { key: 'asr', name: 'العصر', icon: 'sunlow' },
    { key: 'maghrib', name: 'المغرب', icon: 'sunset' },
    { key: 'isha', name: 'العشاء', icon: 'moon' }
  ];

  var ICONS = {
    crescent: '<path d="M18.6 14.2a6.4 6.4 0 1 1-6.9-8.3 5.4 5.4 0 1 0 6.9 8.3z" fill="currentColor"/>',
    sun: '<circle cx="12" cy="12" r="4.1" fill="currentColor"/><path d="M12 2.6v2.2M12 19.2v2.2M2.6 12h2.2M19.2 12h2.2M5.4 5.4l1.6 1.6M17 17l1.6 1.6M18.6 5.4L17 7M7 17l-1.6 1.6" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/>',
    sunlow: '<circle cx="12" cy="13.4" r="3.9" fill="currentColor"/><path d="M3.2 18.6h17.6M12 3.6v2M5.6 6.6 7 8M18.4 6.6 17 8" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/>',
    sunset: '<circle cx="12" cy="14" r="3.6" fill="currentColor"/><path d="M3.2 18.8h17.6M12 3.8v2.6M5.2 7.4 6.7 8.9M18.8 7.4 17.3 8.9" stroke="currentColor" stroke-width="1.7" stroke-linecap="round"/><path d="M8.6 11.4 12 8l3.4 3.4" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round"/>',
    moon: '<path d="M15.8 3.4a8.6 8.6 0 1 0 4.8 12.9A7.1 7.1 0 0 1 15.8 3.4z" fill="currentColor"/><circle cx="17.4" cy="6.6" r="1.2" fill="currentColor"/>'
  };

  var DEFAULT = {
    cityId: 'beirut',
    method: 'mwl',
    asr: 'standard',
    adjust: { fajr: 0, dhuhr: 0, asr: 0, maghrib: 0, isha: 0 },
    preMinutes: 10,
    imsakOn: true,          /* تنبيه الإمساك — إذا مفعّل بيلغي تنبيه الفجر المسبق */
    sound: 'app',
    notify: { fajr: true, dhuhr: true, asr: true, maghrib: true, isha: true },
    dhikrOn: true,
    dhikrEvery: 1,          /* كل كم ساعة يطلع التذكير */
    dhikrFrom: 'fajr',      /* من ساعة (أو بعد الفجر) */
    dhikrTo: 24,            /* لساعة */
    lang: 'ar',
    numFont: 'didone'
  };

  var state = load();
  window.__lang = state.lang || 'ar';
  var city = CITIES.filter(function (c) { return c.id === state.cityId; })[0] || CITIES[0];

  function load() {
    var s = {};
    try { s = JSON.parse(localStorage.getItem('adhan.settings') || '{}'); } catch (e) { s = {}; }
    if ((!s || !Object.keys(s).length) && bridge && bridge.getConfig) {
      try { var raw = bridge.getConfig(); if (raw && raw.length > 2) s = JSON.parse(raw); } catch (e2) { }
    }
    var out = JSON.parse(JSON.stringify(DEFAULT));
    Object.keys(s || {}).forEach(function (k) { out[k] = s[k]; });
    out.adjust = Object.assign({}, DEFAULT.adjust, s.adjust || {});
    out.notify = Object.assign({}, DEFAULT.notify, s.notify || {});
    return out;
  }
  function save() {
    try { localStorage.setItem('adhan.settings', JSON.stringify(state)); } catch (e) { }
    if (bridge && bridge.saveConfig) bridge.saveConfig(JSON.stringify(state));
    scheduleNative();
  }

  /* ---------- الوقت والتاريخ ---------- */
  function tzOffset(tz, date) {
    try {
      var parts = new Intl.DateTimeFormat('en-US', { timeZone: tz, timeZoneName: 'longOffset' })
        .formatToParts(date).filter(function (p) { return p.type === 'timeZoneName'; })[0].value;
      var m = parts.match(/GMT([+-])(\d{2}):(\d{2})/);
      if (!m) return 0;
      return (m[1] === '-' ? -1 : 1) * (parseInt(m[2], 10) + parseInt(m[3], 10) / 60);
    } catch (e) { return 0; }
  }
  function localNowParts(tz) {
    var f = new Intl.DateTimeFormat('en-CA', { timeZone: tz, year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit', second: '2-digit', hour12: false });
    var o = {};
    f.formatToParts(new Date()).forEach(function (p) { o[p.type] = p.value; });
    return { y: +o.year, m: +o.month, d: +o.day, h: +o.hour % 24, mi: +o.minute, s: +o.second };
  }
  // مواقيت يوم معيّن كساعات محلية عشرية
  function dayTimes(y, m, d) {
    var probe = new Date(Date.UTC(y, m - 1, d, 12));
    var tz = tzOffset(city.tz, probe);
    var lat = city.lat, lng = city.lng;
    if (state.gps && typeof state.gps.lat === 'number') { lat = state.gps.lat; lng = state.gps.lng; }
    return AdhanCalc.compute({
      date: { y: y, m: m, d: d },
      lat: lat, lng: lng, tz: tz,
      method: state.method, asr: state.asr,
      imsakMinutes: 10, adjust: state.adjust
    });
  }
  // يحوّل ساعة محلية عشرية إلى Date مطلق
  function toDate(y, m, d, hours) {
    var probe = new Date(Date.UTC(y, m - 1, d, 12));
    var tz = tzOffset(city.tz, probe);
    var totalMin = Math.round(hours * 60);
    var dayShift = Math.floor(totalMin / 1440);
    totalMin -= dayShift * 1440;
    var utcMs = Date.UTC(y, m - 1, d + dayShift, 0, 0, 0) + (totalMin - tz * 60) * 60000;
    return new Date(utcMs);
  }

  function hijri(date) {
    try {
      var loc = (state.lang === 'en') ? 'en-US-u-ca-islamic-umalqura' : 'ar-SA-u-ca-islamic-umalqura-nu-latn';
      return new Intl.DateTimeFormat(loc, { day: 'numeric', month: 'long', year: 'numeric' }).format(date);
    } catch (e) {
      return new Intl.DateTimeFormat('ar', { day: 'numeric', month: 'long' }).format(date);
    }
  }
  var WEEKDAYS = ['الأحد', 'الإثنين', 'الثلاثاء', 'الأربعاء', 'الخميس', 'الجمعة', 'السبت'];
  function hhmm(h) { return AdhanCalc.hhmm(h); }
  var AR_MONTHS = ['يناير','فبراير','مارس','أبريل','مايو','يونيو','يوليو','أغسطس','سبتمبر','أكتوبر','نوفمبر','ديسمبر'];
  function monthName(m) { return t(AR_MONTHS[m-1]); }

  /* ---------- بناء الجدول ---------- */
  function eventsFor(y, m, d) {
    var tt = dayTimes(y, m, d);
    return PRAYERS.map(function (p) {
      return { key: p.key, name: t(p.name), icon: p.icon, time: tt[p.key], date: toDate(y, m, d, tt[p.key]) };
    });
  }
  function currentAndNext() {
    var now = new Date();
    var lp = localNowParts(city.tz);
    var today = eventsFor(lp.y, lp.m, lp.d);
    var tomorrowDate = new Date(Date.UTC(lp.y, lp.m - 1, lp.d + 1, 12));
    var tp = localNowParts(city.tz);
    var tY = tomorrowDate.getUTCFullYear(), tM = tomorrowDate.getUTCMonth() + 1, tD = tomorrowDate.getUTCDate();
    var tomorrow = eventsFor(tY, tM, tD);
    var all = today.concat(tomorrow);
    var next = null, prev = null;
    for (var i = 0; i < all.length; i++) {
      if (all[i].date.getTime() > now.getTime()) { next = all[i]; prev = all[i - 1] || null; break; }
    }
    if (!next) next = all[0];
    return { now: now, today: today, next: next, prev: prev, tomorrow: tomorrow, lp: lp };
  }

  /* ---------- رسم الشاشة ---------- */
  function buildDial(st) {
    if (!document.getElementById('segments')) return;
    var g = document.getElementById('segments');
    if (!g) return;
    var R = 118, C = 150, n = 5, gap = 7;
    var nextIdx = -1;
    var isToday = st.today.some(function (e) { return e.key === st.next.key; });
    PRAYERS.forEach(function (p, i) { if (p.key === st.next.key && isToday) nextIdx = i; });
    var nowMs = st.now.getTime();
    var html = '';
    PRAYERS.forEach(function (p, i) {
      var a0 = -90 + i * (360 / n) + gap / 2;
      var a1 = -90 + (i + 1) * (360 / n) - gap / 2;
      var r0 = a0 * Math.PI / 180, r1 = a1 * Math.PI / 180;
      var x0 = C + R * Math.cos(r0), y0 = C + R * Math.sin(r0);
      var x1 = C + R * Math.cos(r1), y1 = C + R * Math.sin(r1);
      var cls = 'seg-future';
      if (i === nextIdx) cls = 'seg-next';
      else if (st.today[i] && st.today[i].date.getTime() < nowMs) cls = 'seg-past';
      html += '<path class="seg ' + cls + '" d="M' + x0.toFixed(1) + ' ' + y0.toFixed(1) +
        ' A' + R + ' ' + R + ' 0 0 1 ' + x1.toFixed(1) + ' ' + y1.toFixed(1) + '"/>';
    });
    g.innerHTML = html;
  }


  /* ---------- ملاءمة تلقائية للارتفاع ---------- */
  // تصغّر القرص والصفوف تدريجياً حتى تدخل كل المواقيت مع صف الصيام فوق الشريط السفلي
  var FIT_MIN = 0.78;
  function fitLayout() {
    var root = document.documentElement;
    var app = document.querySelector('.app');
    if (!app) return;
    var vh = window.innerHeight || root.clientHeight;
    root.style.setProperty('--k', '1');
    var k = 1;
    // 100px احتياط للشريط السفلي والزر الدائري
    for (var i = 0; i < 14; i++) {
      if (app.scrollHeight <= vh) break;
      k -= 0.02;
      if (k < FIT_MIN) { k = FIT_MIN; root.style.setProperty('--k', String(k)); break; }
      root.style.setProperty('--k', String(k));
    }
  }

  function render() {
    var st = currentAndNext();
    $('#cityName').textContent = t(city.name) + (state.gps ? ' · ' + t('موقعي') : '');
    $('#hijri').textContent = hijri(st.now);
    $('#nextName').textContent = st.next.name;
    var nt = $('#nextTime'); if (nt) nt.textContent = hhmm(st.next.time);
    var isToday = sameDay(st.next.date, st.now);
    $('#nextDate').textContent = t('الأذان') + ' ' + hhmm(st.next.time);
    $('#nextAt').textContent = (isToday ? '' : t('غداً') + ' · ') + t(WEEKDAYS[new Date(st.next.date).getDay()]);

    buildDial(st);
    fitLayout();
    var fd = isToday ? { y: st.lp.y, m: st.lp.m, d: st.lp.d } : (function () { var t2 = new Date(st.next.date); return { y: t2.getFullYear(), m: t2.getMonth() + 1, d: t2.getDate() }; })();
    var dayT = dayTimes(fd.y, fd.m, fd.d);
    $('#imsak').textContent = hhmm(dayT.imsak);
    $('#sunrise').textContent = hhmm(dayT.sunrise);
    $('#iftar').textContent = hhmm(dayT.iftar);

    var list = $('#prayers');
    list.innerHTML = '';
    var nowMs = st.now.getTime();
    var dayEvents = isToday ? st.today : st.tomorrow;
    var tag = $('#timesTag');
    if (tag) { if (isToday) { tag.hidden = true; } else { tag.hidden = false; tag.textContent = t('غداً'); } }
    dayEvents.forEach(function (p) {
      var li = document.createElement('li');
      li.className = 'p-row';
      var isNext = p.key === st.next.key;
      if (isNext) li.className += ' is-next';
      else if (p.date.getTime() < nowMs) li.className += ' is-past';
      li.innerHTML =
        '<svg class="p-ico" viewBox="0 0 24 24" aria-hidden="true">' + (ICONS[p.icon] || '') + '</svg>' +
        '<span class="p-name">' + p.name + '</span>' +
        (isNext ? '<span class="p-tag">' + t('القادمة') + '</span>' : '') +
        '<span class="p-time">' + hhmm(p.time) + '</span>';
      list.appendChild(li);
    });
    afterPrayer(st);
    tick();
  }

  /* أذكار بعد الصلاة: بطاقة هادئة تظهر بعد وقت الصلاة بنصف ساعة */
  var afterDismissed = null;
  function afterPrayer(st) {
    var card = document.getElementById('afterCard');
    if (!card) return;
    var prev = st.prev;
    if (!prev || !prev.key) { card.hidden = true; return; }
    var since = st.now.getTime() - prev.date.getTime();
    var key = prev.key + '|' + new Date(prev.date).toDateString();
    if (since < 0 || since > 30 * 60000 || afterDismissed === key) { card.hidden = true; return; }
    card.hidden = false;
    var txt = document.getElementById('afterTxt');
    if (txt) txt.textContent = t('أذكار بعد صلاة') + ' ' + prev.name;
    var btn = document.getElementById('afterBtn');
    if (btn) {
      btn.textContent = t('افتح الأذكار');
      btn.onclick = function () {
        afterDismissed = key;
        card.hidden = true;
        adhkarKey = 'afterprayer';
        var tb = document.querySelector('.tab[data-tab="adhkar"]');
        if (tb) tb.click();
      };
    }
  }

  var buzzed = false;
  function tick() {
    var st = currentAndNext();
    var ms = st.next.date.getTime() - st.now.getTime();
    if (ms <= 0 && !buzzed) { buzzed = true; if (bridge && bridge.tap) bridge.tap(); setTimeout(function () { buzzed = false; }, 5000); }
    if (ms < 0) ms = 0;
    var total = Math.floor(ms / 1000);
    var h = Math.floor(total / 3600), mi = Math.floor((total % 3600) / 60), s = total % 60;
    var label = h > 0 ? (h + ':' + pad(mi)) : (mi + ':' + pad(s));
    var cd = document.getElementById('cdVal'); if (cd) cd.textContent = label;
  }
  function pad(n) { return n < 10 ? '0' + n : '' + n; }
  function sameDay(a, b) { var x = new Date(a), y = new Date(b); return x.getFullYear() === y.getFullYear() && x.getMonth() === y.getMonth() && x.getDate() === y.getDate(); }
  function hourLabel(h) {
    if (window.__lang === 'en') {
      if (h === 24) return '12 AM';
      var ampm = h < 12 ? 'AM' : 'PM', h12 = h % 12; if (h12 === 0) h12 = 12;
      return h12 + ' ' + ampm;
    }
    if (h === 24) return '١٢ منتصف الليل';
    var ar = ['١٢', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩', '١٠', '١١', '١٢', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩', '١٠', '١١', '١٢'];
    return ar[h] + (h < 12 ? ' صباحاً' : h < 24 ? ' مساءً' : '');
  }

  /* رسالة قصيرة أسفل الشاشة */
  var snackTimer = null;
  function snack(msg) {
    var d = document.getElementById('snack');
    if (!d) { d = document.createElement('div'); d.id = 'snack'; d.className = 'snack'; document.body.appendChild(d); }
    d.textContent = msg;
    d.classList.add('on');
    clearTimeout(snackTimer);
    snackTimer = setTimeout(function () { d.classList.remove('on'); }, 2800);
  }

  /* ---------- جدول التنبيهات للطبقة الأصلية ---------- */
  function scheduleNative() {
    var __hasBridge = !!(bridge && bridge.setSchedule);
    var imsakOn = state.imsakOn !== false;
    var out = [];
    var lp = localNowParts(city.tz);
    for (var k = 0; k < 7; k++) {
      var dt = new Date(Date.UTC(lp.y, lp.m - 1, lp.d + k, 12));
      var y = dt.getUTCFullYear(), m = dt.getUTCMonth() + 1, d = dt.getUTCDate();
      var dayT = dayTimes(y, m, d);
      PRAYERS.forEach(function (p) {
        if (state.notify[p.key] === false) return;
        out.push({ at: toDate(y, m, d, dayT[p.key]).getTime(), kind: 'prayer', key: p.key, name: p.name, time: hhmm(dayT[p.key]) });
        /* الفجر: إذا الإمساك مفعّل، منبّه الإمساك هو يلي بيسبق الفجر — فما في تنبيه مسبق تاني */
        if (state.preMinutes > 0 && !(p.key === 'fajr' && imsakOn)) {
          out.push({ at: toDate(y, m, d, dayT[p.key]).getTime() - state.preMinutes * 60000, kind: 'pre', key: p.key, name: p.name, time: hhmm(dayT[p.key]) });
        }
      });
      if (imsakOn) out.push({ at: toDate(y, m, d, dayT.imsak).getTime(), kind: 'imsak', name: 'الإمساك', time: hhmm(dayT.imsak) });
      out.push({ at: toDate(y, m, d, dayT.iftar).getTime(), kind: 'iftar', name: 'الإفطار', time: hhmm(dayT.iftar) });
    }
    if (state.dhikrOn) {
      var every = Math.max(1, Math.min(12, Number(state.dhikrEvery) || 1));
      var toH = Number(state.dhikrTo);
      if (!(toH > 0)) toH = 24;
      for (var k2 = 0; k2 < 7; k2++) {
        var dt2 = new Date(Date.UTC(lp.y, lp.m - 1, lp.d + k2, 12));
        var y2 = dt2.getUTCFullYear(), m2 = dt2.getUTCMonth() + 1, d2 = dt2.getUTCDate();
        var fromH = state.dhikrFrom === 'fajr' ? Math.ceil(dayTimes(y2, m2, d2).fajr) : Number(state.dhikrFrom);
        if (!(fromH >= 0)) fromH = 0;
        for (var hr = fromH; hr < toH; hr += every) {
          var text = DHIKR_POOL[((hr + k2 * 3) | 0) % DHIKR_POOL.length];
          out.push({ at: toDate(y2, m2, d2, hr).getTime(), kind: 'dhikr', name: 'ذكر', text: text });
        }
      }
    }
    /* إشعارين بنفس الدقيقة = خلل: منخلّي الأهم بس */
    var __rank = { prayer: 0, imsak: 1, iftar: 1, pre: 2, dhikr: 3 };
    var __byMin = {};
    out.forEach(function (e) {
      var k = Math.floor(e.at / 60000);
      var cur = __byMin[k];
      if (!cur || (__rank[e.kind] != null ? __rank[e.kind] : 9) < (__rank[cur.kind] != null ? __rank[cur.kind] : 9)) __byMin[k] = e;
    });
    out = Object.keys(__byMin).map(function (k) { return __byMin[k]; });
    out = out.filter(function (e) { return e.at > Date.now() + 5000; }).sort(function (a, b) { return a.at - b.at; });
    window.__lastSchedule = out.slice(0, 400);
    if (!__hasBridge) return;
    try { if (bridge.setWidgetCity) bridge.setWidgetCity(t(city.name)); } catch (e) { }
    try {
      if (bridge.setWidgetMeta) {
        var today = dayTimes(lp.y, lp.m, lp.d);
        var hs = String(hijri(new Date())).split(' ');
        var nowD = new Date();
        bridge.setWidgetMeta(JSON.stringify({
          city: t(city.name),
          hDay: hs[0] || '',
          hMonth: ((hs[1] || '') + ' ' + (hs[2] || '')).trim(),
          gDate: nowD.getDate() + ' ' + monthName(nowD.getMonth() + 1),
          gMonth: monthName(nowD.getMonth() + 1) + ' ' + nowD.getFullYear(),
          times: {
            fajr: hhmm(today.fajr), dhuhr: hhmm(today.dhuhr), asr: hhmm(today.asr),
            maghrib: hhmm(today.maghrib), isha: hhmm(today.isha)
          }
        }));
      }
    } catch (e) { }
    bridge.setSchedule(JSON.stringify(out.slice(0, 400)));
  }

  /* ---------- تبويبات ---------- */
  function closeFab() { /* لم يعد هناك زر دائري */ }
  document.getElementById('gearBtn').onclick = function () {
    closeFab();
    $$('.tab').forEach(function (x) { x.classList.remove('active'); });
    ['times', 'adhkar', 'settings'].forEach(function (t) {
      document.getElementById('screen-' + t).classList.toggle('hidden', t !== 'settings');
    });
    renderSettings();
  };

  $$('.tab').forEach(function (b) {
    b.addEventListener('click', function () {
      closeFab();
      $$('.tab').forEach(function (x) { x.classList.remove('active'); });
      b.classList.add('active');
      var tab = b.getAttribute('data-tab');
      ['times', 'adhkar', 'settings'].forEach(function (t) {
        document.getElementById('screen-' + t).classList.toggle('hidden', t !== tab);
      });
      if (tab === 'adhkar') renderAdhkar();
      if (tab === 'settings') renderSettings();
      window.scrollTo(0, 0);
    });
  });

  /* ---------- الأذكار ---------- */
  var adhkarKey = 'morning';
  function renderAdhkar() {
    var chips = $('#adhkarChips');
    chips.innerHTML = '';
    Object.keys(ADHKAR).forEach(function (k) {
      var b = document.createElement('button');
      b.className = 'chip' + (k === adhkarKey ? ' on' : '');
      b.textContent = t(ADHKAR[k].title);
      b.onclick = function () { adhkarKey = k; renderAdhkar(); };
      chips.appendChild(b);
    });
    var wrap = $('#adhkarList');
    wrap.innerHTML = '';
    var counts = {};
    try { counts = JSON.parse(localStorage.getItem('adhan.counts.' + adhkarKey) || '{}'); } catch (e) { counts = {}; }
    ADHKAR[adhkarKey].items.forEach(function (it, i) {
      var d = document.createElement('div');
      d.className = 'dhikr';
      var done = (counts[i] || 0) >= it.n;
      var en = (window.__lang === 'en' && window.ADHKAR_EN && ADHKAR_EN[adhkarKey] && ADHKAR_EN[adhkarKey][i]) ? ADHKAR_EN[adhkarKey][i] : null;
      d.innerHTML = '<div class="dhikr-text">' + it.t + '</div>' +
        (en ? '<div class="dhikr-en"><span class="dhikr-en-tag">' + t('المعنى') + '</span>' + en[0] + '</div>' : '') +
        '<div class="dhikr-meta"><span class="dhikr-src">' + (en ? en[1] : it.src) + '</span>' +
        '<span class="counter-cap">' + (done ? t('تم') : t('التكرار')) + '</span>' +
        '<button class="counter' + (done ? ' done' : '') + '"><b>' + (counts[i] || 0) + '/' + it.n + '</b></button></div>';
      var btn = d.querySelector('.counter');
      btn.onclick = function () {
        counts[i] = ((counts[i] || 0) + 1) % (it.n + 1);
        try { localStorage.setItem('adhan.counts.' + adhkarKey, JSON.stringify(counts)); } catch (e) { }
        renderAdhkar();
        if (bridge && bridge.tap) bridge.tap();
      };
      wrap.appendChild(d);
    });
  }

  /* ---------- الإعدادات ---------- */
  function applyLang() {
    window.__lang = state.lang || 'ar';
    document.documentElement.lang = window.__lang;
    document.documentElement.dir = (window.__lang === 'en') ? 'ltr' : 'rtl';
    document.body.classList.toggle('font-alexandria', state.numFont === 'alex');
    document.body.classList.toggle('font-rubik', state.numFont === 'rubik');
    $$('[data-i18n]').forEach(function (el) { el.textContent = t(el.getAttribute('data-i18n')); });
    render();
    if (!document.getElementById('screen-settings').classList.contains('hidden')) renderSettings();
    if (!document.getElementById('screen-adhkar').classList.contains('hidden')) renderAdhkar();
  }

  /* ---------- موثوقية الإشعارات (MIUI/HyperOS وأمثالها) ---------- */
  function devName() {
    try {
      if (bridge && bridge.deviceInfo) {
        var p = String(bridge.deviceInfo()).split('|');
        var man = (p[0] || '').toLowerCase();
        var m = (p[0] || '') + ' ' + (p[1] || '');
        if (man.indexOf('xiaomi') >= 0 || man.indexOf('redmi') >= 0 || man.indexOf('poco') >= 0) return 'Xiaomi';
        if (man.indexOf('samsung') >= 0) return 'Samsung';
        if (man.indexOf('huawei') >= 0 || man.indexOf('honor') >= 0) return 'Huawei';
        if (man.indexOf('oppo') >= 0 || man.indexOf('realme') >= 0) return 'Oppo';
        if (man.indexOf('vivo') >= 0) return 'Vivo';
        return m.trim() || 'أندرويد';
      }
    } catch (e) { }
    return 'أندرويد';
  }
  function reliabilityGroup() {
    var notifOk = true, exactOk = true, battOk = false;
    try {
      if (bridge && bridge.notificationsOn) notifOk = bridge.notificationsOn();
      if (bridge && bridge.canExactAlarm) exactOk = bridge.canExactAlarm();
      if (bridge && bridge.isBatteryExempt) battOk = bridge.isBatteryExempt();
    } catch (e) { }
    var badge = function (ok) { return ok ? 'مضبوط' : 'يحتاج سماح'; };
    var rows = [
      row('التشغيل التلقائي', 'الأهم — اسمح للتطبيق يشتغل من حالو', function () { if (bridge && bridge.openAutostart) bridge.openAutostart(); else openAutostartHelp(); }),
      row('قفل التطبيق', 'ثبّته في قائمة التطبيقات', function () { openRecentsHelp(); }),
      row('بلا قيود بطارية', badge(battOk), function () { if (bridge && bridge.requestBatteryExemption) bridge.requestBatteryExemption(); }),
      row('المنبّهات الدقيقة', badge(exactOk), function () { if (bridge && bridge.requestExactAlarm) bridge.requestExactAlarm(); }),
      row('إذن الإشعارات', badge(notifOk), function () { if (bridge && bridge.requestNotificationPermission) bridge.requestNotificationPermission(); }),
      row('اختبار المنبّه', 'بعد دقيقة، والتطبيق مسكّر', function () { if (bridge && bridge.testAlarm) bridge.testAlarm(60); })
    ];
    return group('موثوقية الإشعارات — ' + devName(), rows);
  }
  function openAutostartHelp() {
    sheet('التشغيل التلقائي', function (body) {
      var d = document.createElement('div');
      d.className = 'set-card';
      d.innerHTML = '<div class="set-row"><div><div class="set-label">على Xiaomi / Redmi</div>' +
        '<div class="set-sub">الإعدادات ← التطبيقات ← إدارة التطبيقات ← أذان ← التشغيل التلقائي، وفعّله.</div></div></div>' +
        '<div class="set-row"><div><div class="set-label">ليش؟</div>' +
        '<div class="set-sub">بدونو النظام بيوقف التطبيق بعد ما تسكّرو، وما بيوصل الأذان.</div></div></div>';
      body.appendChild(d);
    });
  }
  function openRecentsHelp() {
    sheet('خلّي الإشعارات توصل دايماً', function (body) {
      var d = document.createElement('div');
      d.className = 'set-card';
      d.innerHTML = '<div class="set-row"><div><div class="set-label">١. التشغيل التلقائي</div>' +
        '<div class="set-sub">اسمح للتطبيق يشتغل من حالو بعد إعادة التشغيل.</div></div></div>' +
        '<div class="set-row"><div><div class="set-label">٢. بلا قيود بطارية</div>' +
        '<div class="set-sub">اختر «بلا قيود» بدل «تحسين البطارية».</div></div></div>' +
        '<div class="set-row"><div><div class="set-label">٣. اقفل التطبيق</div>' +
        '<div class="set-sub">افتح قائمة التطبيقات الأخيرة، اسحب بطاقة أذان للأسفل وثبّتها (أيقونة القفل).</div></div></div>';
      body.appendChild(d);
    });
  }

  function renderSettings() {
    var b = $('#settingsBody');
    b.innerHTML = '';
    b.appendChild(reliabilityGroup());
    b.appendChild(group('اللغة والخط', [
      selectRow('اللغة', [{ k: 'ar', label: 'العربية' }, { k: 'en', label: 'English' }], state.lang, function (v) { state.lang = v; save(); applyLang(); }),
      selectRow('خط الأرقام', [{ k: 'didone', label: 'Didone' }, { k: 'rubik', label: 'Rubik' }, { k: 'alex', label: 'Alexandria' }], state.numFont, function (v) { state.numFont = v; save(); applyLang(); })
    ]));
    b.appendChild(group('الموقع', [
      row('المدينة', t(city.name) + ' — ' + t(city.country), function () { openCities(); }),
      row('تحديد بالـGPS', bridge ? (state.gps ? (Math.abs(state.gps.lat).toFixed(3) + ' / ' + Math.abs(state.gps.lng).toFixed(3)) : 'استخدم موقعي الحالي') : 'متاح في التطبيق', function () {
        if (bridge && bridge.requestLocation) bridge.requestLocation();
      })
    ]));
    var methods = Object.keys(AdhanCalc.METHODS).map(function (k) { return { k: k, label: AdhanCalc.METHODS[k].label }; });
    b.appendChild(group('الحساب', [
      selectRow('طريقة الحساب', methods, state.method, function (v) { state.method = v; save(); render(); }),
      selectRow('مذهب العصر', [{ k: 'standard', label: 'الجمهور (ظلّ ١)' }, { k: 'hanafi', label: 'الحنفي (ظلّ ٢)' }], state.asr, function (v) { state.asr = v; save(); render(); })
    ]));
    var adjRows = PRAYERS.map(function (p) {
      return numRow(t('تعديل') + ' ' + t(p.name), state.adjust[p.key] || 0, function (v) { state.adjust[p.key] = v; save(); render(); });
    });
    b.appendChild(group('تعديل يدوي بالدقائق', adjRows));
    b.appendChild(group('التنبيهات', [
      numRow('تنبيه قبل الأذان (دقيقة)', state.preMinutes, function (v) { state.preMinutes = Math.max(0, Math.min(60, v)); save(); render(); }),
      toggleRow('تنبيه الإمساك', state.imsakOn !== false, function (v) { state.imsakOn = v; save(); render(); }),
      toggleRow('إشعار الصلوات', state.notify.fajr !== false, function (v) {
        PRAYERS.forEach(function (p) { state.notify[p.key] = v; }); save();
      }),
      row('نغمة الإشعار', state.sound === 'app' ? 'نغمة التطبيق' : 'من نغمات التلفون', function () { openTones(); }),
      row('صوت الإشعار بإعدادات أندرويد', 'إذا الإشعار ساكت — اضبط الصوت من هون', function () { if (bridge && bridge.channelSettings) bridge.channelSettings(); }),
      row('إشعار فوري', 'اختبار شكل الإشعار والنغمة', function () { if (bridge && bridge.testNotification) bridge.testNotification('prayer'); }),
      row('منبّه بعد دقيقة', 'اختبار المسار الكامل: منبّه ← إشعار والتطبيق مسكّر', function () { if (bridge && bridge.testAlarm) bridge.testAlarm(60); })
    ]));
    var dhikrRows = [
      toggleRow('تشغيل إشعارات الذكر', !!state.dhikrOn, function (v) { state.dhikrOn = v; save(); }),
      selectRow('كل كم ساعة', [
        { k: '1', label: 'كل ساعة' }, { k: '2', label: 'كل ساعتين' }, { k: '3', label: 'كل ٣ ساعات' },
        { k: '4', label: 'كل ٤ ساعات' }, { k: 'custom', label: 'مخصص' }
      ], String(state.dhikrEvery) === '1' || String(state.dhikrEvery) === '2' || String(state.dhikrEvery) === '3' || String(state.dhikrEvery) === '4' ? String(state.dhikrEvery) : 'custom', function (v) {
        if (v === 'custom') { state.dhikrEvery = Math.max(1, Math.min(12, Number(state.dhikrEvery) || 5)); save(); renderSettings(); }
        else { state.dhikrEvery = Number(v); save(); renderSettings(); }
      })
    ];
    var isCustom = ['1', '2', '3', '4'].indexOf(String(state.dhikrEvery)) < 0;
    if (isCustom) {
      dhikrRows.push(numRow('مخصص (ساعات)', state.dhikrEvery, function (v) {
        state.dhikrEvery = Math.max(1, Math.min(12, v || 1)); save(); renderSettings();
      }));
    }
    var hourOpts = [{ k: 'fajr', label: 'بعد الفجر' }];
    for (var hh = 0; hh <= 24; hh++) hourOpts.push({ k: String(hh), label: hourLabel(hh) });
    var toOpts = [];
    for (var hh2 = 1; hh2 <= 24; hh2++) toOpts.push({ k: String(hh2), label: hourLabel(hh2) });
    dhikrRows.push(selectRow('من ساعة', hourOpts, String(state.dhikrFrom), function (v) {
      state.dhikrFrom = v === 'fajr' ? 'fajr' : Number(v); save(); renderSettings();
    }));
    dhikrRows.push(selectRow('إلى ساعة', toOpts, String(state.dhikrTo), function (v) { state.dhikrTo = Number(v); save(); renderSettings(); }));
    b.appendChild(group('إشعارات الذكر', dhikrRows));
    b.appendChild(group('إشعارات الصلوات', PRAYERS.map(function (p) {
      return toggleRow(t(p.name), state.notify[p.key] !== false, function (v) { state.notify[p.key] = v; save(); });
    })));
    if (bridge) {
      b.appendChild(group('موثوقية الإشعارات', [
        row('إذن الإشعارات', 'مطلوب', function () { bridge.requestNotificationPermission(); }),
        row('المنبّهات الدقيقة', 'اسمح للتطبيق بضبط المنبّهات', function () { bridge.requestExactAlarm(); }),
        row('استثناء البطارية', 'أوقف تحسين البطارية لهذا التطبيق', function () { bridge.requestBatteryExemption(); })
      ]));
    }
  }
  function group(title, rows) {
    var wrap = document.createElement('div');
    wrap.className = 'set-group';
    var h = document.createElement('div');
    h.className = 'set-title'; h.textContent = t(title);
    var card = document.createElement('div');
    card.className = 'set-card';
    rows.forEach(function (r) { card.appendChild(r); });
    wrap.appendChild(h); wrap.appendChild(card);
    return wrap;
  }
  function row(label, sub, onclick) {
    var d = document.createElement('div');
    d.className = 'set-row tap';
    d.innerHTML = '<div><span class="set-label">' + t(label) + '</span><span class="set-sub">' + t(sub) + '</span></div>' +
      '<span class="set-val"><svg viewBox="0 0 24 24"><path d="M15 5l-7 7 7 7" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"/></svg></span>';
    d.onclick = onclick;
    return d;
  }
  function selectRow(label, options, value, onchange) {
    var d = document.createElement('div');
    d.className = 'set-row';
    d.innerHTML = '<span class="set-label">' + t(label) + '</span>';
    var s = document.createElement('select');
    options.forEach(function (o) {
      var op = document.createElement('option');
      op.value = o.k; op.textContent = t(o.label);
      if (String(o.k) === String(value)) op.selected = true;
      s.appendChild(op);
    });
    s.onchange = function () { onchange(s.value); };
    d.appendChild(s);
    return d;
  }
  function numRow(label, value, onchange) {
    var d = document.createElement('div');
    d.className = 'set-row';
    d.innerHTML = '<span class="set-label">' + t(label) + '</span>';
    var i = document.createElement('input');
    i.type = 'number'; i.value = value; i.min = -60; i.max = 60;
    i.onchange = function () { onchange(parseInt(i.value, 10) || 0); };
    d.appendChild(i);
    return d;
  }
  function toggleRow(label, on, onchange) {
    var d = document.createElement('div');
    d.className = 'set-row';
    d.innerHTML = '<span class="set-label">' + t(label) + '</span>';
    var b = document.createElement('button');
    b.className = 'switch' + (on ? ' on' : '');
    b.onclick = function () { var v = !b.classList.contains('on'); b.classList.toggle('on', v); onchange(v); };
    d.appendChild(b);
    return d;
  }

  /* ---------- الشرائح ---------- */
  function sheet(title, build) {
    var wrap = document.createElement('div');
    wrap.className = 'sheet open';
    var body = document.createElement('div');
    body.className = 'sheet-body';
    body.innerHTML = '<div class="sheet-head"><h3>' + t(title) + '</h3><button class="sheet-close">' + t('إغلاق') + '</button></div>';
    body.querySelector('.sheet-close').onclick = function () { wrap.remove(); };
    wrap.onclick = function (e) { if (e.target === wrap) wrap.remove(); };
    build(body);
    wrap.appendChild(body);
    document.body.appendChild(wrap);
    return wrap;
  }
  function openCities() {
    sheet('اختر المدينة', function (body) {
      var g = document.createElement('div');
      g.className = 'city-list';
      CITIES.forEach(function (c) {
        var b = document.createElement('button');
        b.className = 'city-item' + (c.id === state.cityId ? ' on' : '');
        b.innerHTML = t(c.name) + '<small>' + t(c.country) + '</small>';
        b.onclick = function () { state.cityId = c.id; state.gps = null; city = c; save(); render(); document.querySelectorAll('.sheet').forEach(function (s) { s.remove(); }); };
        g.appendChild(b);
      });
      body.appendChild(g);
    });
  }
  function openTones() {
    sheet('نغمة الإشعار', function (body) {
      var g = document.createElement('div');
      g.className = 'set-card';
      [['app', 'نغمة التطبيق'], ['default', 'من نغمات التلفون']].forEach(function (o) {
        var d = document.createElement('div');
        d.className = 'set-row';
        d.innerHTML = '<span class="set-label">' + o[1] + '</span>' + (state.sound === o[0] ? '<span class="set-val">' + t('مختارة') + '</span>' : '');
        d.onclick = function () { state.sound = o[0]; save(); if (bridge && bridge.pickSound) bridge.pickSound(o[0]); document.querySelectorAll('.sheet').forEach(function (s) { s.remove(); }); renderSettings(); };
        g.appendChild(d);
      });
      body.appendChild(g);
      var note = document.createElement('p');
      note.className = 'set-sub';
      note.style.padding = '12px 4px 0';
      note.textContent = t('النغمة نفسها تنطبق على إشعارات الصلاة والذكر.');
      body.appendChild(note);
    });
  }
  function openMonth() {
    sheet('التقويم الشهري', function (body) {
      var lp = localNowParts(city.tz);
      var view = { y: lp.y, m: lp.m };
      function draw() {
        var old = body.querySelector('.cal-wrap'); if (old) old.remove();
        var wrap = document.createElement('div');
        wrap.className = 'cal-wrap';
        var nav = document.createElement('div');
        nav.className = 'cal-nav';
        nav.innerHTML = '<button>' + t('السابق') + '</button><b>' + monthName(view.m) + ' ' + view.y + '</b><button>' + t('التالي') + '</button>';
        var btns = nav.querySelectorAll('button');
        btns[0].onclick = function () { view.m--; if (view.m < 1) { view.m = 12; view.y--; } draw(); };
        btns[1].onclick = function () { view.m++; if (view.m > 12) { view.m = 1; view.y++; } draw(); };
        wrap.appendChild(nav);
        var grid = document.createElement('div');
        grid.className = 'cal';
        ['أحد', 'إثن', 'ثلا', 'أرب', 'خمي', 'جمع', 'سبت'].forEach(function (h) {
          var e = document.createElement('div'); e.className = 'cal-h'; e.textContent = t(h); grid.appendChild(e);
        });
        var first = new Date(Date.UTC(view.y, view.m - 1, 1, 12));
        var startDow = first.getUTCDay();
        for (var i = 0; i < startDow; i++) grid.appendChild(document.createElement('div'));
        var days = new Date(Date.UTC(view.y, view.m, 0, 12)).getUTCDate();
        for (var d = 1; d <= days; d++) {
          var calT = dayTimes(view.y, view.m, d);
          var cell = document.createElement('div');
          cell.className = 'cal-d' + (view.y === lp.y && view.m === lp.m && d === lp.d ? ' today' : '');
          cell.innerHTML = '<b>' + d + '</b><span>' + hhmm(calT.fajr) + '</span><span>' + hhmm(calT.maghrib) + '</span>';
          grid.appendChild(cell);
        }
        wrap.appendChild(grid);
        body.appendChild(wrap);
      }
      draw();
    });
  }
  function openQibla() {
    sheet('اتجاه القبلة', function (body) {
      var kaaba = { lat: 21.4225, lng: 39.8262 };
      var toRad = Math.PI / 180, toDeg = 180 / Math.PI;
      var myLat = (state.gps && state.gps.lat) ? state.gps.lat : city.lat;
      var myLng = (state.gps && state.gps.lng) ? state.gps.lng : city.lng;
      var dLng = (kaaba.lng - myLng) * toRad;
      var lat1 = myLat * toRad, lat2 = kaaba.lat * toRad;
      var brg = Math.atan2(Math.sin(dLng), Math.cos(lat1) * Math.tan(lat2) - Math.sin(lat1) * Math.cos(dLng)) * toDeg;
      brg = (brg + 360) % 360;
      var box = document.createElement('div');
      box.style.textAlign = 'center';
      box.style.padding = '2px 0 4px';
      box.innerHTML = '<div class="q-sub">' + t('من') + ' ' + t(city.name) + ' ' + t('إلى الكعبة') + '</div>' +
        compassSVG(Math.round(brg)) +
        '<div class="q-deg">' + Math.round(brg) + '°</div>' +
        '<div class="q-sub">' + t('بالدرجات من الشمال (باتجاه عقارب الساعة)') + '</div>' +
        '';
      body.appendChild(box);
      if (bridge && bridge.startCompass) {
        var b = document.createElement('button');
        b.className = 'q-btn';
        b.textContent = t('البوصلة الحيّة');
        b.onclick = function () { bridge.startCompass(Math.round(brg), myLat, myLng); };
        box.appendChild(b);
        var h = document.createElement('div');
        h.className = 'q-hint';
        h.textContent = t('تتحرك مع حركة الجهاز');
        box.appendChild(h);
      }
    });
  }

  /* حلقة القبلة — نفس شكل البوصلة الأصلية، مرسومة بـSVG */
  function compassSVG(brg) {
    var C = 150, R = 128, s = '';
    s += '<svg class="q-ring" viewBox="0 0 300 300" role="img" aria-label="' + brg + '°">';
    s += '<circle cx="150" cy="150" r="' + R + '" fill="none" stroke="#2A2F37" stroke-width="1.4"/>';
    s += '<circle cx="150" cy="150" r="' + (R - 7) + '" fill="none" stroke="rgba(255,255,255,.07)" stroke-width="9"/>';
    for (var i = 0; i < 72; i++) {
      var ang = i * 5, major = (i % 9 === 0);
      var rad = ang * Math.PI / 180;
      var r1 = R - 5, r2 = r1 - (major ? 9 : 5);
      var x1 = C + Math.sin(rad) * r1, y1 = C - Math.cos(rad) * r1;
      var x2 = C + Math.sin(rad) * r2, y2 = C - Math.cos(rad) * r2;
      s += '<line x1="' + x1.toFixed(1) + '" y1="' + y1.toFixed(1) + '" x2="' + x2.toFixed(1) + '" y2="' + y2.toFixed(1) + '" stroke="' + (major ? 'rgba(255,255,255,.42)' : 'rgba(255,255,255,.16)') + '" stroke-width="' + (major ? 1.6 : 1) + '"/>';
    }
    s += '<text x="150" y="52" text-anchor="middle" class="q-card">' + t('شمال') + '</text>';
    s += '<text x="150" y="258" text-anchor="middle" class="q-card">' + t('جنوب') + '</text>';
    s += '<text x="244" y="155" text-anchor="middle" class="q-card">' + t('شرق') + '</text>';
    s += '<text x="56" y="155" text-anchor="middle" class="q-card">' + t('غرب') + '</text>';
    s += '<g transform="rotate(' + brg + ' 150 150)">' +
      '<path d="M150 42 L131 152 L150 138 L169 152 Z" fill="#D9C08C"/>' +
      '<path d="M150 58 L141 138 L150 131 L159 138 Z" fill="#141109" opacity=".55"/>' +
      '</g>';
    s += '<circle cx="150" cy="150" r="4" fill="#3A414B"/>';
    s += '</svg>';
    return s;
  }

  /* ---------- ربط ---------- */
  document.getElementById('cityChip').onclick = openCities;
  document.getElementById('monthBtn').onclick = function () { closeFab(); openMonth(); };
  document.getElementById('qiblaBtn').onclick = function () { closeFab(); openQibla(); };


  window.__setLocation = function (lat, lng) {
    var best = null, bestD = 1e9;
    CITIES.forEach(function (c) {
      var d = Math.pow(c.lat - lat, 2) + Math.pow(c.lng - lng, 2);
      if (d < bestD) { bestD = d; best = c; }
    });
    if (best) {
      state.cityId = best.id;
      state.gps = { lat: lat, lng: lng };
      city = best; save(); render();
      snack(t('تم تحديد موقعك') + ' — ' + t(best.name));
    }
  };
  window.__locationFailed = function (msg) {
    snack(msg || t('تعذّر تحديد الموقع — اختَر المدينة يدوياً'));
    openCities();
  };
  window.__onDhikrTap = function () { /* placeholder */ };
  window.__reschedule = function () { try { scheduleNative(); } catch (e) { } };

  render();
  var hash = (location.hash || '').replace('#', '');
  if (hash === 'alex') { state.numFont = 'alex'; document.body.classList.add('font-alexandria'); }
  if (hash === 'en') { state.lang = 'en'; }
  if (hash.indexOf('en-') === 0) { state.lang = 'en'; var sub = hash.slice(3);
    setTimeout(function () { var tb = document.querySelector('.tab[data-tab="' + sub + '"]'); if (tb) tb.click(); else document.getElementById('gearBtn').click(); }, 30); }
  applyLang();
  setTimeout(function () { var sp = document.getElementById('splash'); if (sp) sp.remove(); }, 1000);

  if (hash === 'adhkar' || hash === 'settings') {
    var tb = document.querySelector('.tab[data-tab="' + hash + '"]');
    if (tb) tb.click();
  }
  window.addEventListener('resize', function () { fitLayout(); });
  window.addEventListener('orientationchange', function () { setTimeout(fitLayout, 150); });
  setInterval(tick, 1000);
  setInterval(function () { render(); }, 60000);
  scheduleNative();
})();
