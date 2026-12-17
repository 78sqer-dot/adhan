/* مدن سوريا ولبنان + نصوص الأذكار (مخزّنة داخل التطبيق، بلا إنترنت) */
window.CITIES = [
  { id:'beirut',   name:'بيروت',     country:'لبنان', tz:'Asia/Beirut',   lat:33.8938, lng:35.5018, def:true },
  { id:'damascus', name:'دمشق',      country:'سوريا', tz:'Asia/Damascus', lat:33.5138, lng:36.2765 },
  { id:'rifdimashq', name:'ريف دمشق', country:'سوريا', tz:'Asia/Damascus', lat:33.5718, lng:36.4027 },
  { id:'aleppo',   name:'حلب',       country:'سوريا', tz:'Asia/Damascus', lat:36.2021, lng:37.1343 },
  { id:'homs',     name:'حمص',       country:'سوريا', tz:'Asia/Damascus', lat:34.7308, lng:36.7090 },
  { id:'hama',     name:'حماة',      country:'سوريا', tz:'Asia/Damascus', lat:35.1318, lng:36.7578 },
  { id:'latakia',  name:'اللاذقية',  country:'سوريا', tz:'Asia/Damascus', lat:35.5317, lng:35.7901 },
  { id:'tartus',   name:'طرطوس',     country:'سوريا', tz:'Asia/Damascus', lat:34.8890, lng:35.8866 },
  { id:'idlib',    name:'إدلب',      country:'سوريا', tz:'Asia/Damascus', lat:35.9306, lng:36.6339 },
  { id:'deirezzor',name:'دير الزور', country:'سوريا', tz:'Asia/Damascus', lat:35.3359, lng:40.1408 },
  { id:'raqqa',    name:'الرقة',     country:'سوريا', tz:'Asia/Damascus', lat:35.9594, lng:38.9981 },
  { id:'hasakah',  name:'الحسكة',    country:'سوريا', tz:'Asia/Damascus', lat:36.5024, lng:40.7477 },
  { id:'daraa',    name:'درعا',      country:'سوريا', tz:'Asia/Damascus', lat:32.6189, lng:36.1021 },
  { id:'suwayda',  name:'السويداء',  country:'سوريا', tz:'Asia/Damascus', lat:32.7094, lng:36.5695 },
  { id:'quneitra', name:'القنيطرة',  country:'سوريا', tz:'Asia/Damascus', lat:33.1263, lng:35.8244 },
  { id:'tripoli',  name:'طرابلس',    country:'لبنان', tz:'Asia/Beirut',   lat:34.4367, lng:35.8497 },
  { id:'saida',    name:'صيدا',      country:'لبنان', tz:'Asia/Beirut',   lat:33.5571, lng:35.3729 },
  { id:'tyre',     name:'صور',       country:'لبنان', tz:'Asia/Beirut',   lat:33.2705, lng:35.2038 },
  { id:'zahle',    name:'زحلة',      country:'لبنان', tz:'Asia/Beirut',   lat:33.8463, lng:35.9019 },
  { id:'jounieh',  name:'جونية',     country:'لبنان', tz:'Asia/Beirut',   lat:34.0150, lng:35.6460 },
  { id:'baalbek',  name:'بعلبك',     country:'لبنان', tz:'Asia/Beirut',   lat:34.0058, lng:36.2181 },
  { id:'nabatieh', name:'النبطية',   country:'لبنان', tz:'Asia/Beirut',   lat:33.3789, lng:35.4839 }
];

/* الأذكار: كل مجموعة بمفتاح، ولكل ذكر نصه وعدّه ومصدره */
window.ADHKAR = {
  morning: {
    title: 'الصباح والمساء',
    items: [
      { t:'أَعُوذُ بِاللَّهِ مِنَ الشَّيْطَانِ الرَّجِيمِ. اللَّهُ لَا إِلَهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ، لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ، لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ، مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ، يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ، وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ، وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ، وَلَا يَئُودُهُ حِفْظُهُمَا، وَهُوَ الْعَلِيُّ الْعَظِيمُ', n:1, src:'القرآن — البقرة ٢٥٥' },
      { t:'قُلْ هُوَ اللَّهُ أَحَدٌ … (سورة الإخلاص) وقُلْ أَعُوذُ بِرَبِّ الْفَلَقِ … (الفلق) وقُلْ أَعُوذُ بِرَبِّ النَّاسِ … (الناس)', n:3, src:'القرآن — المعوذات' },
      { t:'اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ لَكَ بِذَنْبِي، فَاغْفِرْ لِي، فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ', n:1, src:'البخاري — سيد الاستغفار' },
      { t:'أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ. رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ، رَبِّ أَعُوذُ بِكَ مِنَ الْكَسَلِ وَسُوءِ الْكِبَرِ، رَبِّ أَعُوذُ بِكَ مِنْ عَذَابٍ فِي النَّارِ وَعَذَابٍ فِي الْقَبْرِ', n:1, src:'مسلم — وتُقال في المساء: أَمْسَيْنَا' },
      { t:'اللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ النُّشُورُ', n:1, src:'الترمذي' },
      { t:'رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا', n:3, src:'أبو داود' },
      { t:'بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ، وَهُوَ السَّمِيعُ الْعَلِيمُ', n:3, src:'أبو داود والترمذي' },
      { t:'حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ، عَلَيْهِ تَوَكَّلْتُ، وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ', n:7, src:'أبو داود' },
      { t:'أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ', n:3, src:'مسلم — تُقال في المساء' },
      { t:'اللَّهُمَّ عَافِنِي فِي بَدَنِي، اللَّهُمَّ عَافِنِي فِي سَمْعِي، اللَّهُمَّ عَافِنِي فِي بَصَرِي، لَا إِلَهَ إِلَّا أَنْتَ', n:3, src:'أبو داود' },
      { t:'سُبْحَانَ اللَّهِ وَبِحَمْدِهِ', n:100, src:'مسلم' },
      { t:'لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ', n:10, src:'البخاري ومسلم' },
      { t:'أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ', n:100, src:'مسلم' },
      { t:'اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ', n:10, src:'حديث' }
    ]
  },
  sleep: {
    title: 'النوم والاستيقاظ',
    items: [
      { t:'بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا', n:1, src:'البخاري' },
      { t:'اللَّهُمَّ أَسْلَمْتُ نَفْسِي إِلَيْكَ، وَوَجَّهْتُ وَجْهِي إِلَيْكَ، وَفَوَّضْتُ أَمْرِي إِلَيْكَ، وَأَلْجَأْتُ ظَهْرِي إِلَيْكَ، رَغْبَةً وَرَهْبَةً إِلَيْكَ، لَا مَلْجَأَ وَلَا مَنْجَا مِنْكَ إِلَّا إِلَيْكَ، آمَنْتُ بِكِتَابِكَ الَّذِي أَنْزَلْتَ، وَبِنَبِيِّكَ الَّذِي أَرْسَلْتَ', n:1, src:'البخاري ومسلم' },
      { t:'سُبْحَانَ اللَّهِ (٣٣) وَالْحَمْدُ لِلَّهِ (٣٣) وَاللَّهُ أَكْبَرُ (٣٤)', n:1, src:'البخاري ومسلم' },
      { t:'اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ', n:3, src:'أبو داود والترمذي' },
      { t:'آيَةُ الْكُرْسِيِّ عِنْدَ النَّوْمِ', n:1, src:'البخاري' },
      { t:'الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ', n:1, src:'البخاري — عند الاستيقاظ' }
    ]
  },
  afterprayer: {
    title: 'بعد كل صلاة',
    items: [
      { t:'أَسْتَغْفِرُ اللَّهَ (٣ مرات). اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ', n:1, src:'مسلم' },
      { t:'لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، اللَّهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ، وَلَا مُعْطِيَ لِمَا مَنَعْتَ، وَلَا يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ', n:1, src:'البخاري ومسلم' },
      { t:'سُبْحَانَ اللَّهِ (٣٣) الْحَمْدُ لِلَّهِ (٣٣) اللَّهُ أَكْبَرُ (٣٣) ثُمَّ: لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ', n:1, src:'مسلم' },
      { t:'آيَةُ الْكُرْسِيِّ (البقرة ٢٥٥)', n:1, src:'القرآن' },
      { t:'اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ', n:1, src:'أبو داود والنسائي' }
    ]
  },
  duas: {
    title: 'أدعية مأثورة',
    items: [
      { t:'اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ وَغَلَبَةِ الرِّجَالِ', n:1, src:'البخاري — للهمّ والحزن' },
      { t:'لَا إِلَهَ إِلَّا اللَّهُ الْعَظِيمُ الْحَلِيمُ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ الْعَرْشِ الْعَظِيمِ، لَا إِلَهَ إِلَّا اللَّهُ رَبُّ السَّمَاوَاتِ وَرَبُّ الْأَرْضِ وَرَبُّ الْعَرْشِ الْكَرِيمِ', n:1, src:'البخاري — دعاء الكرب' },
      { t:'اللَّهُمَّ اكْفِنِي بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِي بِفَضْلِكَ عَمَّنْ سِوَاكَ', n:1, src:'الترمذي — للرزق' },
      { t:'اللَّهُمَّ رَبَّ النَّاسِ، أَذْهِبِ الْبَاسَ، اشْفِ أَنْتَ الشَّافِي، لَا شَافِيَ إِلَّا أَنْتَ، اشْفِهِ شِفَاءً لَا يُغَادِرُ سَقَمًا', n:1, src:'البخاري ومسلم — للشفاء' },
      { t:'أَسْأَلُ اللَّهَ الْعَظِيمَ رَبَّ الْعَرْشِ الْعَظِيمِ أَنْ يَشْفِيَكَ', n:7, src:'أبو داود والترمذي' },
      { t:'سُبْحَانَ الَّذِي سَخَّرَ لَنَا هَذَا وَمَا كُنَّا لَهُ مُقْرِنِينَ، وَإِنَّا إِلَى رَبِّنَا لَمُنْقَلِبُونَ', n:1, src:'مسلم — للسفر' },
      { t:'اللَّهُمَّ إِنِّي أَسْأَلُكَ الْهُدَى وَالتُّقَى وَالْعَفَافَ وَالْغِنَى', n:1, src:'مسلم' },
      { t:'يَا حَيُّ يَا قَيُّومُ، بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ، وَلَا تَكِلْنِي إِلَى نَفْسِي طَرْفَةَ عَيْنٍ', n:1, src:'الحاكم والنسائي' },
      { t:'رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ', n:1, src:'القرآن — البقرة ٢٠١' }
    ]
  }
};

/* نصوص إشعارات الذكر — تتبدّل كل ساعة */
window.DHIKR_POOL = [
  'أستغفر الله وأتوب إليه',
  'سبحان الله وبحمده، سبحان الله العظيم',
  'اللهم صلِّ وسلِّم على نبينا محمد',
  'لا حول ولا قوة إلا بالله',
  'سبحان الله، والحمد لله، ولا إله إلا الله، والله أكبر',
  'لا إله إلا الله وحده لا شريك له، له الملك وله الحمد وهو على كل شيء قدير',
  'حسبي الله ونعم الوكيل',
  'اللهم أعني على ذكرك وشكرك وحسن عبادتك',
  'يا حي يا قيوم، برحمتك أستغيث',
  'ربنا آتنا في الدنيا حسنة وفي الآخرة حسنة وقنا عذاب النار',
  'اللهم إني أسألك العفو والعافية',
  'سبحان الله وبحمده، عدد خلقه، ورضا نفسه، وزنة عرشه، ومداد كلماته',
  'اللهم صلِّ على محمد وعلى آل محمد، كما صليت على إبراهيم وعلى آل إبراهيم',
  'أستغفر الله العظيم الذي لا إله إلا هو الحي القيوم وأتوب إليه',
  'اللهم إني أسألك الهدى والتقى والعفاف والغنى',
  'لا إله إلا الله، محمد رسول الله'
];

/* الترجمات الإنكليزية لمعاني الأذكار — النص العربي هو الأصل ويبقى معروضاً فوقها */
window.ADHKAR_EN = {
  morning: [
    ['I seek refuge in Allah from Satan the accursed. Allah — there is no god but He, the Ever-Living, the Sustainer of all. Neither drowsiness nor sleep overtakes Him. To Him belongs all that is in the heavens and the earth. Who could intercede with Him except by His permission? He knows what lies before them and what is behind them, and they encompass nothing of His knowledge except what He wills. His Throne embraces the heavens and the earth, and their preservation does not tire Him. He is the Most High, the Most Great.', 'Qur\'an — al-Baqarah 2:255'],
    ['Say: He is Allah, the One… (Surah al-Ikhlas); Say: I seek refuge in the Lord of the daybreak… (al-Falaq); Say: I seek refuge in the Lord of mankind… (an-Nas)', 'Qur\'an — the three protective surahs'],
    ['O Allah, You are my Lord; there is no god but You. You created me and I am Your servant, and I keep Your covenant and promise as much as I can. I seek refuge in You from the evil I have done. I acknowledge Your favour upon me and I acknowledge my sin, so forgive me, for none forgives sins but You.', 'Bukhari — the master supplication for forgiveness'],
    ['We have entered the morning and the dominion belongs to Allah, and all praise is for Allah. There is no god but Allah alone, with no partner; His is the dominion and His is all praise, and He is able to do all things. My Lord, I ask You for the good of this day and the good after it, and I seek refuge in You from the evil of this day and the evil after it. My Lord, I seek refuge in You from laziness and the frailty of old age; I seek refuge in You from punishment in the Fire and punishment in the grave.', 'Muslim — in the evening it is said: we have entered the evening'],
    ['O Allah, by You we enter the morning and by You we enter the evening, by You we live and by You we die, and to You is the rising.', 'Tirmidhi'],
    ['I am pleased with Allah as my Lord, with Islam as my religion, and with Muhammad, peace and blessings be upon him, as my prophet.', 'Abu Dawud'],
    ['In the name of Allah, with whose name nothing on earth or in the heaven can cause harm, and He is the All-Hearing, the All-Knowing.', 'Abu Dawud and Tirmidhi'],
    ['Allah is sufficient for me; there is no god but Him. In Him I have put my trust, and He is the Lord of the mighty Throne.', 'Abu Dawud'],
    ['I seek refuge in the perfect words of Allah from the evil of what He has created.', 'Muslim — said in the evening'],
    ['O Allah, grant me health in my body; O Allah, grant me health in my hearing; O Allah, grant me health in my sight; there is no god but You.', 'Abu Dawud'],
    ['Glory be to Allah, and praise be to Him.', 'Muslim'],
    ['There is no god but Allah alone, with no partner. His is the dominion and His is all praise, and He is able to do all things.', 'Bukhari and Muslim'],
    ['I seek Allah\'s forgiveness and I turn to Him in repentance.', 'Muslim'],
    ['O Allah, send blessings and peace upon our Prophet Muhammad.', 'Hadith']
  ],
  sleep: [
    ['In Your name, O Allah, I die and I live.', 'Bukhari'],
    ['O Allah, I surrender myself to You, I turn my face to You, I entrust my affairs to You and I lean my back on You, in hope and in fear of You. There is no refuge and no escape from You except to You. I believe in Your Book which You revealed and in Your Prophet whom You sent.', 'Bukhari and Muslim'],
    ['Glory be to Allah (33), praise be to Allah (33), and Allah is the Greatest (34).', 'Bukhari and Muslim'],
    ['O Allah, protect me from Your punishment on the Day You raise Your servants.', 'Abu Dawud and Tirmidhi'],
    ['Ayat al-Kursi before sleeping.', 'Bukhari'],
    ['Praise be to Allah, who gave us life after He caused us to die, and to Him is the return.', 'Bukhari — on waking']
  ],
  afterprayer: [
    ['I seek Allah\'s forgiveness (three times). O Allah, You are Peace and from You comes peace; blessed are You, Owner of majesty and honour.', 'Muslim'],
    ['There is no god but Allah alone, with no partner. His is the dominion and His is all praise, and He is able to do all things. O Allah, none can withhold what You give and none can give what You withhold, and no fortune can benefit its owner against You.', 'Bukhari and Muslim'],
    ['Glory be to Allah (33), praise be to Allah (33), Allah is the Greatest (33), then: There is no god but Allah alone, with no partner. His is the dominion and His is all praise, and He is able to do all things.', 'Muslim'],
    ['Ayat al-Kursi (al-Baqarah 2:255).', 'Qur\'an'],
    ['O Allah, help me to remember You, to thank You and to worship You well.', 'Abu Dawud and Nasa\'i']
  ],
  duas: [
    ['O Allah, I seek refuge in You from worry and grief, from incapacity and laziness, from miserliness and cowardice, from the burden of debt and from being overpowered by others.', 'Bukhari — for worry and grief'],
    ['There is no god but Allah, the Mighty, the Forbearing; there is no god but Allah, Lord of the mighty Throne; there is no god but Allah, Lord of the heavens and Lord of the earth and Lord of the noble Throne.', 'Bukhari — the supplication in distress'],
    ['O Allah, suffice me with what You have permitted instead of what You have forbidden, and make me independent of all but You by Your bounty.', 'Tirmidhi — for provision'],
    ['O Allah, Lord of mankind, remove the harm; heal, for You are the Healer; there is no healer but You; heal with a healing that leaves no illness.', 'Bukhari and Muslim — for healing'],
    ['I ask Allah the Mighty, Lord of the mighty Throne, to heal you.', 'Abu Dawud and Tirmidhi'],
    ['Glory be to Him who has subjected this to us, though we could never have subdued it, and to our Lord we shall surely return.', 'Muslim — for travel'],
    ['O Allah, I ask You for guidance, piety, chastity and contentment.', 'Muslim'],
    ['O Ever-Living, O Sustainer, by Your mercy I seek help; set right all my affairs and do not leave me to myself for a blink of an eye.', 'Hakim and Nasa\'i'],
    ['Our Lord, give us good in this world and good in the Hereafter, and protect us from the punishment of the Fire.', 'Qur\'an — al-Baqarah 2:201']
  ]
};
