package com.example.domain.shia

data class QuranAyah(
    val number: Int,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val urduRoman: String,
    val tajweedTip: String
)

data class QuranSurah(
    val number: Int,
    val englishName: String,
    val arabicName: String,
    val revelationPlace: String,
    val totalAyahs: Int,
    val virtueNote: String,
    val ayahs: List<QuranAyah>
)

data class TajweedLesson(
    val id: String,
    val title: String,
    val arabicTerm: String,
    val level: String,
    val summary: String,
    val examples: List<String>
)

object QuranRepositoryData {

    val surahs: List<QuranSurah> = listOf(
        QuranSurah(
            number = 1,
            englishName = "Al-Fatihah",
            arabicName = "الفاتحة",
            revelationPlace = "Makkah",
            totalAyahs = 7,
            virtueNote = "Recited in every Rak'ah of Salah; Bismillah is the 1st Ayah in Fiqh Ja'fari.",
            ayahs = listOf(
                QuranAyah(
                    1,
                    "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    "Bismillāhir-Raḥmānir-Raḥīm",
                    "In the name of Allah, the Most Compassionate, the Most Merciful.",
                    "Allah ke naam se shuru jo bada meharban nihayat reham karne wala hai.",
                    "Madd Arid lis-Sukun on Raḥīm (2, 4, or 6 counts on pause)."
                ),
                QuranAyah(
                    2,
                    "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                    "Al-ḥamdu lillāhi Rabbil-'ālamīn",
                    "All praise is due to Allah, Lord of all the worlds.",
                    "Tamam tareefein Allah hi ke liye hain jo tamam jahanon ka Rab hai.",
                    "Clear throat articulation on 'Ain (ع) in Al-'ālamīn."
                ),
                QuranAyah(
                    3,
                    "الرَّحْمَٰنِ الرَّحِيمِ",
                    "Ar-Raḥmānir-Raḥīm",
                    "The Most Compassionate, the Most Merciful.",
                    "Jo bada meharban aur nihayat reham farmane wala hai.",
                    "Idgham Shamsi: Laam merges into heavy Raa (ر)."
                ),
                QuranAyah(
                    4,
                    "مَالِكِ يَوْمِ الدِّينِ",
                    "Māliki yawmid-dīn",
                    "Master of the Day of Judgment.",
                    "Jo roz-e-jaza (Qayamat) ka malik hai.",
                    "Natural Madd (Madd Tabi'i) of 2 counts on Mā-liki."
                ),
                QuranAyah(
                    5,
                    "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                    "Iyyāka na'budu wa iyyāka nasta'īn",
                    "You alone we worship, and You alone we ask for help.",
                    "Hum sirf Teri hi ibadat karte hain aur sirf Tujh hi se madad mangte hain.",
                    "Strong Shaddah (doubling) on Yaa in Iyyāka."
                ),
                QuranAyah(
                    6,
                    "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                    "Ihdinaṣ-ṣirāṭal-mustaqīm",
                    "Guide us along the Straight Path.",
                    "Humein seedhe raaste (Sirat-e-Mustaqeem) ki hidayat farma.",
                    "Tafkheem (full mouth heaviness) on Ṣād (ص) and Ṭā (ط)."
                ),
                QuranAyah(
                    7,
                    "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
                    "Ṣirāṭalladhīna an'amta 'alayhim ghayril-maghḍūbi 'alayhim wa laḍ-ḍāllīn",
                    "The path of those You have blessed, not of those who earned anger nor those who went astray.",
                    "Un logon ka raasta jin par Tu ne in'aam kiya, na ke unka jin par ghazab hua aur na gumrahon ka.",
                    "Madd Lazim Kalimi Muthaqqal (6 full counts) on ḍāllīn."
                )
            )
        ),
        QuranSurah(
            number = 2,
            englishName = "Ayat al-Kursi",
            arabicName = "آية الكرسي",
            revelationPlace = "Madinah",
            totalAyahs = 3,
            virtueNote = "Imam Ali (AS) & Imam al-Sadiq (AS) strongly emphasized reciting Ayat al-Kursi after prayers and before travel/sleep.",
            ayahs = listOf(
                QuranAyah(
                    255,
                    "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
                    "Allāhu lā ilāha illā Huwal-Ḥayyul-Qayyūm, lā ta'khudhuhū sinatuw-wa lā nawm...",
                    "Allah! There is no deity except Him, the Ever-Living, the Sustainer of all existence. Neither drowsiness overtakes Him nor sleep...",
                    "Allah ke siwa koi mabood nahi, Woh hamesha zinda aur qayim rakhne wala hai; na Use oongh aati hai na neend...",
                    "Ikhfa Haqiqi on 'man dhā' and Idgham with Ghunnah on 'sinatuw-wa'."
                ),
                QuranAyah(
                    256,
                    "لَا إِكْرَاهَ فِي الدِّينِ ۖ قَدْ تَبَيَّنَ الرُّشْدُ مِنَ الْغَيِّ ۚ فَمَنْ يَكْفُرْ بِالطَّاغُوتِ وَيُؤْمِنْ بِاللَّهِ فَقَدِ اسْتَمْسَكَ بِالْعُرْوَةِ الْوُثْقَىٰ لَا انْفِصَامَ لَهَا ۗ وَاللَّهُ سَمِيعٌ عَلِيمٌ",
                    "Lā ikrāha fid-dīn, qad tabayyanar-rushdu minal-ghayy...",
                    "There is no compulsion in religion; true guidance has become distinct from error. Whoever rejects false deities and believes in Allah has grasped the most trustworthy handhold.",
                    "Deen mein koi zabardasti nahi; hidayat gumrahi se wazeh ho chuki hai...",
                    "Qalqalah Sughra on Dāl in 'qad' and subtle bounce on 'ik-rāha' Kāf Hams."
                )
            )
        ),
        QuranSurah(
            number = 36,
            englishName = "Yaseen (Opening)",
            arabicName = "يس",
            revelationPlace = "Makkah",
            totalAyahs = 83,
            virtueNote = "Heart of the Quran; widely recited on Thursday nights and for marhumeen.",
            ayahs = listOf(
                QuranAyah(
                    1,
                    "يس",
                    "Yā-Sīn",
                    "Ya-Sin.",
                    "Ya-Seen (Huruf-e-Muqatta'at — iska haqeeqi ilm Allah aur Ahlulbayt AS ke paas hai).",
                    "Madd Lazim Harfi Mukhaffaf: hold 'Sīn' for 6 counts."
                ),
                QuranAyah(
                    2,
                    "وَالْقُرْآنِ الْحَكِيمِ",
                    "Wal-Qur'ānil-Ḥakīm",
                    "By the Wise Quran.",
                    "Hikmat se bhare hue Quran ki qasam.",
                    "Heavy Raa with Sukun after Dammah in Qur'ān."
                ),
                QuranAyah(
                    3,
                    "إِنَّكَ لَمِنَ الْمُرْسَلِينَ",
                    "Innaka laminal-mursalīn",
                    "Indeed, you (O Muhammad) are among the Messengers.",
                    "Beshak aap (SAWW) Rasoolon mein se hain.",
                    "Ghunnah of 2 counts on Noon Mushaddadah in Innaka."
                ),
                QuranAyah(
                    4,
                    "عَلَىٰ صِرَاطٍ مُسْتَقِيمٍ",
                    "'Alā ṣirāṭim-mustaqīm",
                    "Upon a Straight Path.",
                    "Seedhe raaste par qayam hain.",
                    "Idgham Kamil with Ghunnah: Tanween on ṭin merges into Mīm."
                ),
                QuranAyah(
                    58,
                    "سَلَامٌ قَوْلًا مِنْ رَبٍّ رَحِيمٍ",
                    "Salāmun qawlam-mir-Rabbir-Raḥīm",
                    "'Peace!' — a word from a Merciful Lord.",
                    "Meharban Rab ki taraf se Salam hoga.",
                    "Idgham without Ghunnah on 'mir-Rabbir-Raḥīm'."
                )
            )
        ),
        QuranSurah(
            number = 97,
            englishName = "Al-Qadr",
            arabicName = "القدر",
            revelationPlace = "Makkah",
            totalAyahs = 5,
            virtueNote = "Imam al-Baqir (AS) & Imam al-Sadiq (AS) taught that Surah Al-Qadr is among the most blessed Surahs for Laylatul Qadr and daily Salah.",
            ayahs = listOf(
                QuranAyah(
                    1,
                    "إِنَّا أَنْزَلْنَاهُ فِي لَيْلَةِ الْقَدْرِ",
                    "Innā anzalnāhu fī laylatil-qadr",
                    "Indeed, We revealed it (the Quran) in the Night of Decree.",
                    "Beshak Hum ne is Quran ko Shab-e-Qadr mein nazil kiya.",
                    "Madd Munfasil (4-5 counts) on Innā before Hamza, and Qalqalah on Dāl at stop."
                ),
                QuranAyah(
                    2,
                    "وَمَا أَدْرَاكَ مَا لَيْلَةُ الْقَدْرِ",
                    "Wa mā adrāka mā laylatul-qadr",
                    "And what can make you know what the Night of Decree is?",
                    "Aur aap kya jaanein ke Shab-e-Qadr kya hai?",
                    "Qalqalah Sughra on Dāl in adrāka."
                ),
                QuranAyah(
                    3,
                    "لَيْلَةُ الْقَدْرِ خَيْرٌ مِنْ أَلْفِ شَهْرٍ",
                    "Laylatul-qadri khayrum-min alfi shahr",
                    "The Night of Decree is better than a thousand months.",
                    "Shab-e-Qadr ek hazar maheenon se behtar hai.",
                    "Izhar Halqi on 'min alfi' (Noon Sakinah before Hamza)."
                ),
                QuranAyah(
                    4,
                    "تَنَزَّلُ الْمَلَائِكَةُ وَالرُّوحُ فِيهَا بِإِذْنِ رَبِّهِمْ مِنْ كُلِّ أَمْرٍ",
                    "Tanazzalul-malā'ikatu war-rūḥu fīhā bi-idhni Rabbihim min kulli amr",
                    "The angels and the Spirit descend therein by permission of their Lord for every matter.",
                    "Is raat mein farishte aur Rooh apne Rab ke hukm se har amr lekar utarte hain.",
                    "Madd Muttasil (4-5 counts) on malā'ikatu; Idgham Shafawi on 'Rabbihim min'."
                ),
                QuranAyah(
                    5,
                    "سَلَامٌ هِيَ حَتَّىٰ مَطْلَعِ الْفَجْرِ",
                    "Salāmun hiya ḥattā maṭla'il-fajr",
                    "Peace it is until the emergence of dawn.",
                    "Yeh raat tuloo-e-fajr tak sarasar salamti hai.",
                    "Qalqalah on Ṭā in maṭla' and Raa resonance at Fajr."
                )
            )
        ),
        QuranSurah(
            number = 108,
            englishName = "Al-Kawthar",
            arabicName = "الكوثر",
            revelationPlace = "Makkah",
            totalAyahs = 3,
            virtueNote = "Honors the Prophet (SAWW) and his blessed lineage through Sayyida Fatima al-Zahra (SA).",
            ayahs = listOf(
                QuranAyah(
                    1,
                    "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ",
                    "Innā a'ṭaynākal-kawthar",
                    "Indeed, We have granted you Al-Kawthar (Abundance).",
                    "Beshak Hum ne aap ko Kausar ata farmaya.",
                    "Ghunnah on Innā; soft Thā (ث) tip of tongue in kawthar."
                ),
                QuranAyah(
                    2,
                    "فَصَلِّ لِرَبِّكَ وَانْحَرْ",
                    "Faṣalli li-Rabbika wanḥar",
                    "So pray to your Lord and offer sacrifice.",
                    "Pas apne Rab ke liye namaz padhein aur qurbani dein.",
                    "Izhar on Noon Sakinah before Ḥā in wanḥar."
                ),
                QuranAyah(
                    3,
                    "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ",
                    "Inna shāni'aka huwal-abtar",
                    "Indeed, your enemy is the one cut off.",
                    "Beshak aap ka dushman hi be-naam-o-nishan rahega.",
                    "Qalqalah Sughra on Bā in al-abtar."
                )
            )
        ),
        QuranSurah(
            number = 112,
            englishName = "Al-Ikhlas",
            arabicName = "الإخلاص",
            revelationPlace = "Makkah",
            totalAyahs = 4,
            virtueNote = "Tawhid in purest form; Imam al-Sadiq (AS) equated its reward to one-third of the Quran.",
            ayahs = listOf(
                QuranAyah(
                    1,
                    "قُلْ هُوَ اللَّهُ أَحَدٌ",
                    "Qul Huwallāhu Aḥad",
                    "Say, 'He is Allah, [who is] One,'",
                    "Keh dijiye: Woh Allah ek hai,",
                    "Qalqalah Kubra on Dāl in Aḥad when pausing."
                ),
                QuranAyah(
                    2,
                    "اللَّهُ الصَّمَدُ",
                    "Allāhuṣ-Ṣamad",
                    "Allah, the Eternal Refuge.",
                    "Allah be-niyaz hai (sab uske mohtaj hain).",
                    "Heavy Ṣād with Shaddah; Qalqalah on Dāl."
                ),
                QuranAyah(
                    3,
                    "لَمْ يَلِدْ وَلَمْ يُولَدْ",
                    "Lam yalid wa lam yūlad",
                    "He neither begets nor is born,",
                    "Na Us ne kisi ko jana aur na Woh kisi se jana gaya,",
                    "Izhar Shafawi on Mīm Sakinah in 'Lam yalid'."
                ),
                QuranAyah(
                    4,
                    "وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ",
                    "Wa lam yakul-lahū kufuwan aḥad",
                    "Nor is there to Him any equivalent.",
                    "Aur Us ka koi hamsar (barabar) nahi.",
                    "Idgham without Ghunnah on 'yakul-lahū'."
                )
            )
        ),
        QuranSurah(
            number = 113,
            englishName = "Al-Falaq",
            arabicName = "الفلق",
            revelationPlace = "Makkah",
            totalAyahs = 5,
            virtueNote = "One of the Mu'awwidhatayn — daily protection taught by Ahlulbayt (AS).",
            ayahs = listOf(
                QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ", "Qul a'ūdhu bi-Rabbil-falaq", "Say, 'I seek refuge in the Lord of daybreak,'", "Kaho: Main subah ke Rab ki panah mangta hoon,", "Strong Qalqalah on Qāf at pause."),
                QuranAyah(2, "مِنْ شَرِّ مَا خَلَقَ", "Min sharri mā khalaq", "From the evil of that which He created,", "Har us cheez ke shar se jo Us ne paida ki,", "Ikhfa on 'min sharri'."),
                QuranAyah(3, "وَمِنْ شَرِّ غَاسِقٍ إِذَا وَقَبَ", "Wa min sharri ghāsiqin idhā waqab", "And from the evil of darkness when it settles,", "Aur andheri raat ke shar se jab woh chha jaye,", "Qalqalah on Bā in waqab."),
                QuranAyah(4, "وَمِنْ شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ", "Wa min sharrin-naffāthāti fil-'uqad", "And from the evil of the blowers in knots,", "Aur girahon mein phoonkne walon ke shar se,", "Ghunnah on Noon Mushaddadah in an-naffāthāti."),
                QuranAyah(5, "وَمِنْ شَرِّ حَاسِدٍ إِذَا حَسَدَ", "Wa min sharri ḥāsidin idhā ḥasad", "And from the evil of an envier when he envies.", "Aur hasad karne wale ke shar se jab woh hasad kare.", "Izhar on 'ḥāsidin idhā'; Qalqalah on Dāl.")
            )
        ),
        QuranSurah(
            number = 114,
            englishName = "An-Nas",
            arabicName = "الناس",
            revelationPlace = "Makkah",
            totalAyahs = 6,
            virtueNote = "Closing Surah of the Holy Quran seeking refuge from all whispers.",
            ayahs = listOf(
                QuranAyah(1, "قُلْ أَعُوذُ بِرَبِّ النَّاسِ", "Qul a'ūdhu bi-Rabbin-nās", "Say, 'I seek refuge in the Lord of mankind,'", "Kaho: Main insanon ke Rab ki panah mangta hoon,", "2-count Ghunnah on Noon Mushaddadah in an-nās."),
                QuranAyah(2, "مَلِكِ النَّاسِ", "Malikin-nās", "The Sovereign of mankind,", "Insanon ke Badshah ki,", "Keep Kāf light and crisp before an-nās."),
                QuranAyah(3, "إِلَٰهِ النَّاسِ", "Ilāhin-nās", "The God of mankind,", "Insanon ke Mabood ki,", "Natural Madd on Ilāhi."),
                QuranAyah(4, "مِنْ شَرِّ الْوَسْوَاسِ الْخَنَّاسِ", "Min sharril-waswāsil-khannās", "From the evil of the retreating whisperer,", "Waswasa dalne wale peeche hatne wale ke shar se,", "Ikhfa on 'min sharril'; Ghunnah on khannās."),
                QuranAyah(5, "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ", "Alladhī yuwaswisu fī ṣudūrin-nās", "Who whispers into the breasts of mankind,", "Jo logon ke seenon mein waswase dalta hai,", "Heavy Ṣād in ṣudūr with clear Dammah."),
                QuranAyah(6, "مِنَ الْجِنَّةِ وَالنَّاسِ", "Minal-jinnati wan-nās", "From among the jinn and mankind.", "Chahe woh jinnat mein se ho ya insanon mein se.", "Ghunnah on both jinnati and wan-nās.")
            )
        )
    )

    val tajweedLessons: List<TajweedLesson> = listOf(
        TajweedLesson(
            id = "qaida_makharij",
            title = "Makharij al-Huroof (Articulation Points)",
            arabicTerm = "مَخَارِجُ الْحُرُوف",
            level = "Qaida Foundation",
            summary = "Correct pronunciation of every Arabic letter from its exact anatomical origin: Al-Jawf (throat/mouth cavity), Al-Halq (throat), Al-Lisan (tongue), Ash-Shafataan (lips), and Al-Khayshum (nasal passage).",
            examples = listOf(
                "Throat letters (Halqi): ء هـ • ع ح • غ خ",
                "Heavy letters (Musta'liyah): خ ص ض غ ط ق ظ",
                "Lip letters: ب م و ف"
            )
        ),
        TajweedLesson(
            id = "noon_sakinah",
            title = "Noon Sakinah & Tanween (4 Core Rules)",
            arabicTerm = "أَحْكَامُ النُّونِ السَّاكِنَةِ",
            level = "Intermediate Tajweed",
            summary = "Whenever Noon with Sukun (نْ) or Tanween (ً ٍ ٌ) appears, it follows one of four rules depending on the next letter: Izhar (clear), Idgham (merge), Iqlab (turn to Meem), or Ikhfa (conceal with nasalization).",
            examples = listOf(
                "Izhar: مَنْ آمَنَ (clear Noon before ء)",
                "Idgham: مِنْ رَبِّهِمْ (merge into ر)",
                "Iqlab: مِنْ بَعْدِ (Noon becomes Meem before ب)",
                "Ikhfa: مِنْ شَرِّ (soft nasal Ghunnah before ش)"
            )
        ),
        TajweedLesson(
            id = "madd_rules",
            title = "Ahkam al-Madd (Elongation)",
            arabicTerm = "أَحْكَامُ الْمَدّ",
            level = "Qirat Mastery",
            summary = "Stretching vowel sounds (Alif, Waw, Yaa) precisely in counts (Harakaat): Natural Madd (2 counts), Connected/Separated Madd (4–5 counts), and Compulsory Madd Lazim (6 counts).",
            examples = listOf(
                "Madd Tabi'i (2): قَالَ • يَقُولُ • قِيلَ",
                "Madd Muttasil (4-5): الْمَلَائِكَةُ",
                "Madd Lazim (6): وَلَا الضَّالِّينَ"
            )
        ),
        TajweedLesson(
            id = "qalqalah",
            title = "Qalqalah (Echoing Resonance)",
            arabicTerm = "قَلْقَلَة — قُطْبُ جَدّ",
            level = "Nazra & Hifz",
            summary = "A crisp echoing bounce applied to the five letters (ق ط ب ج د) whenever they carry Sukun in the middle of a word (Sughra) or when pausing at the end of an Ayah (Kubra).",
            examples = listOf(
                "Sughra: يَجْعَلُونَ • أَبْتَرُ",
                "Kubra: قُلْ هُوَ اللَّهُ أَحَدْ"
            )
        )
    )
}
