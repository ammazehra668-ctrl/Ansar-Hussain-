package com.example.domain.shia

enum class DuaCategory(val label: String) {
    ALL("All"),
    DUA("Duas"),
    ZIYARAT("Ziyarat"),
    TAQEEBAT("Taqeebat"),
    HADITH("Ahlulbayt Wisdom")
}

data class SacredTextItem(
    val id: String,
    val title: String,
    val arabicTitle: String,
    val category: DuaCategory,
    val occasion: String,
    val arabicText: String,
    val transliteration: String,
    val translation: String,
    val urduNote: String
)

data class TasbeehPreset(
    val id: String,
    val title: String,
    val arabicDhikr: String,
    val targetCount: Int,
    val description: String,
    val isFatimaMode: Boolean = false
)

object DuasZiyaratData {

    val tasbeehPresets: List<TasbeehPreset> = listOf(
        TasbeehPreset(
            id = "tasbeeh_zahra",
            title = "Tasbeeh-e-Fatima Zahra (SA)",
            arabicDhikr = "اللَّهُ أَكْبَرُ • الْحَمْدُ لِلَّهِ • سُبْحَانَ اللَّهِ",
            targetCount = 100,
            description = "34 Allahu Akbar → 33 Alhamdulillah → 33 SubhanAllah (auto-steps after every Salah)",
            isFatimaMode = true
        ),
        TasbeehPreset(
            id = "salawat",
            title = "Salawat on Muhammad & Aal-e-Muhammad",
            arabicDhikr = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَآلِ مُحَمَّدٍ",
            targetCount = 100,
            description = "Illuminates the heart and brings immense barakah to Quran study"
        ),
        TasbeehPreset(
            id = "faraj_dhikr",
            title = "Istighfar & Ya Mahdi (AJ)",
            arabicDhikr = "أَسْتَغْفِرُ اللَّهَ رَبِّي وَأَتُوبُ إِلَيْهِ",
            targetCount = 70,
            description = "Daily Istighfar recommended by Imam Ja'far al-Sadiq (AS)"
        ),
        TasbeehPreset(
            id = "nad_e_ali",
            title = "Ya Ali Madad / Ya Hayyu Ya Qayyum",
            arabicDhikr = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ",
            targetCount = 33,
            description = "Seeking strength, clarity, and Divine mercy"
        )
    )

    val sacredTexts: List<SacredTextItem> = listOf(
        SacredTextItem(
            id = "dua_faraj",
            title = "Dua al-Faraj (Imam Mahdi AJ)",
            arabicTitle = "دعاء الفرج",
            category = DuaCategory.DUA,
            occasion = "Daily recitation for safety & reappearance of Imam al-Mahdi (AJ)",
            arabicText = "اللَّهُمَّ كُنْ لِوَلِيِّكَ الْحُجَّةِ بْنِ الْحَسَنِ صَلَوَاتُكَ عَلَيْهِ وَعَلَى آبَائِهِ فِي هَذِهِ السَّاعَةِ وَفِي كُلِّ سَاعَةٍ وَلِيًّا وَحَافِظًا وَقَائِدًا وَنَاصِرًا وَدَلِيلًا وَعَيْنًا حَتَّى تُسْكِنَهُ أَرْضَكَ طَوْعًا وَتُمَتِّعَهُ فِيهَا طَوِيلًا",
            transliteration = "Allāhumma kun li-waliyyikal-Ḥujjatibnil-Ḥasan, ṣalawātuka 'alayhi wa 'alā ābā'ih, fī hādhihis-sā'ati wa fī kulli sā'ah, waliyyan wa ḥāfiẓan wa qā'idan wa nāṣiran wa dalīlan wa 'aynā, ḥattā tuskinahū arḍaka ṭaw'an wa tumatti'ahū fīhā ṭawīlā.",
            translation = "O Allah, be for Your representative, Al-Hujjah ibn al-Hasan, Your blessings be upon him and his forefathers, in this hour and in every hour, a guardian, a protector, a leader, a helper, a proof, and an eye, until You make him dwell upon Your earth in peace and grant him long enjoyment therein.",
            urduNote = "Har roz aur har namaz ke baad Imam-e-Zamana (AJ) ki salamati aur zahoor ke liye padhein."
        ),
        SacredTextItem(
            id = "dua_kumayl",
            title = "Dua Kumayl (Opening & Core)",
            arabicTitle = "دعاء كميل",
            category = DuaCategory.DUA,
            occasion = "Every Thursday night (Shab-e-Jumah) & 15th Sha'ban",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ بِرَحْمَتِكَ الَّتِي وَسِعَتْ كُلَّ شَيْءٍ، وَبِقُوَّتِكَ الَّتِي قَهَرْتَ بِهَا كُلَّ شَيْءٍ، وَخَضَعَ لَهَا كُلُّ شَيْءٍ، وَذَلَّ لَهَا كُلُّ شَيْءٍ... يَا غَايَةَ آمَالِ الْعَارِفِينَ، يَا غِيَاثَ الْمُسْتَغِيثِينَ، اغْفِرْ لِيَ الذُّنُوبَ الَّتِي تَحْبِسُ الدُّعَاءَ",
            transliteration = "Allāhumma innī as'aluka bi-raḥmatikal-latī wasi'at kulla shay', wa bi-quwwatikal-latī qaharta bihā kulla shay'... Yā Ghāyata āmālil-'ārifīn, yā Ghiyāthal-mustaghīthīn, ighfir liyadh-dhunūbal-latī taḥbisud-du'ā'.",
            translation = "O Allah, I ask You by Your mercy which encompasses all things, and by Your strength by which You have overcome all things... O Goal of the hopes of the gnostics, O Helper of those who seek help, forgive me those sins which hold back supplications.",
            urduNote = "Hazrat Ali (AS) ne yeh dua apne sahabi Kumayl ibn Ziyad ko Shab-e-Jumah ke liye taleem farmai."
        ),
        SacredTextItem(
            id = "dua_tawassul",
            title = "Dua Tawassul (14 Masoomeen AS)",
            arabicTitle = "دعاء التوسل",
            category = DuaCategory.DUA,
            occasion = "Every Tuesday night & moments of urgent need",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ وَأَتَوَجَّهُ إِلَيْكَ بِنَبِيِّكَ نَبِيِّ الرَّحْمَةِ مُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَآلِهِ، يَا أَبَا الْقَاسِمِ يَا رَسُولَ اللَّهِ، يَا إِمَامَ الرَّحْمَةِ، يَا سَيِّدَنَا وَمَوْلَانَا، إِنَّا تَوَجَّهْنَا وَاسْتَشْفَعْنَا وَتَوَسَّلْنَا بِكَ إِلَى اللَّهِ... يَا وَجِيهًا عِنْدَ اللَّهِ اشْفَعْ لَنَا عِنْدَ اللَّهِ",
            transliteration = "Allāhumma innī as'aluka wa atawajjahu ilayka bi-Nabiyyika Nabiyyir-raḥmati Muḥammadin ṣallallāhu 'alayhi wa ālih... Yā wajīhan 'indallāhi ishfa' lanā 'indallāh.",
            translation = "O Allah, I beseech You and turn toward You through Your Prophet, the Prophet of Mercy, Muhammad (SAWW)... O honorable before Allah, intercede for us before Allah!",
            urduNote = "Chaudah Masoomeen (AS) ke waseele se Allah ki bargaah mein hajat talab karne ki azeem dua."
        ),
        SacredTextItem(
            id = "ziyarat_ashura",
            title = "Ziyarat Ashura (Salutations)",
            arabicTitle = "زيارة عاشوراء",
            category = DuaCategory.ZIYARAT,
            occasion = "Daily devotion, Muharram, Arbaeen & Thursdays",
            arabicText = "السَّلَامُ عَلَيْكَ يَا أَبَا عَبْدِ اللَّهِ، السَّلَامُ عَلَيْكَ يَا ابْنَ رَسُولِ اللَّهِ، السَّلَامُ عَلَيْكَ يَا خِيَرَةَ اللَّهِ وَابْنَ خِيَرَتِهِ، السَّلَامُ عَلَيْكَ يَا ابْنَ أَمِيرِ الْمُؤْمِنِينَ وَابْنَ سَيِّدِ الْوَصِيِّينَ، السَّلَامُ عَلَيْكَ يَا ابْنَ فَاطِمَةَ سَيِّدَةِ نِسَاءِ الْعَالَمِينَ",
            transliteration = "As-salāmu 'alayka yā Abā 'Abdillāh, as-salāmu 'alayka yabna Rasūlillāh, as-salāmu 'alayka yā khiyaratallāhi wabna khiyaratih, as-salāmu 'alayka yabna Amīril-Mu'minīna wabna Sayyidil-Waṣiyyīn, as-salāmu 'alayka yabna Fāṭimata Sayyidati nisā'il-'ālamīn.",
            translation = "Peace be upon you, O Aba Abdillah! Peace be upon you, O son of the Messenger of Allah! Peace be upon you, O chosen of Allah and son of His chosen! Peace be upon you, O son of Amir al-Mu'minin and son of Fatima, Mistress of the women of the worlds.",
            urduNote = "Imam Muhammad al-Baqir (AS) ne farmaya ke Ziyarat Ashura parhne wale ke liye buland darajaat aur shafa'at muqarrar hai."
        ),
        SacredTextItem(
            id = "ziyarat_waritha",
            title = "Ziyarat Waritha",
            arabicTitle = "زيارة وارثة",
            category = DuaCategory.ZIYARAT,
            occasion = "Thursday nights & visitation of Imam Hussain (AS)",
            arabicText = "السَّلَامُ عَلَيْكَ يَا وَارِثَ آدَمَ صَفْوَةِ اللَّهِ، السَّلَامُ عَلَيْكَ يَا وَارِثَ نُوحٍ نَبِيِّ اللَّهِ، السَّلَامُ عَلَيْكَ يَا وَارِثَ إِبْرَاهِيمَ خَلِيلِ اللَّهِ، السَّلَامُ عَلَيْكَ يَا وَارِثَ مُوسَى كَلِيمِ اللَّهِ، السَّلَامُ عَلَيْكَ يَا وَارِثَ عِيسَى رُوحِ اللَّهِ، السَّلَامُ عَلَيْكَ يَا وَارِثَ مُحَمَّدٍ حَبِيبِ اللَّهِ",
            transliteration = "As-salāmu 'alayka yā Wāritha Ādama ṣafwatillāh, as-salāmu 'alayka yā Wāritha Nūḥin Nabiyyillāh, as-salāmu 'alayka yā Wāritha Ibrāhīma Khalīlillāh, as-salāmu 'alayka yā Wāritha Mūsā Kalīmillāh, as-salāmu 'alayka yā Wāritha 'Īsā Rūḥillāh, as-salāmu 'alayka yā Wāritha Muḥammadin Ḥabībillāh.",
            translation = "Peace be upon you, O inheritor of Adam the chosen of Allah; O inheritor of Noah the Prophet of Allah; O inheritor of Abraham the friend of Allah; O inheritor of Moses, Jesus, and Muhammad (SAWW) the beloved of Allah.",
            urduNote = "Imam Ja'far al-Sadiq (AS) se marwi mashhoor Ziyarat jo har shab-e-Jumah parhi jati hai."
        ),
        SacredTextItem(
            id = "taqeebat_salah",
            title = "Taqeebat-e-Namaz (Post-Prayer)",
            arabicTitle = "تعقيبات الصلاة",
            category = DuaCategory.TAQEEBAT,
            occasion = "Immediately after every Wajib Salah",
            arabicText = "سُبْحَانَ اللَّهِ (٣٣) • الْحَمْدُ لِلَّهِ (٣٣) • اللَّهُ أَكْبَرُ (٣٤) • اللَّهُمَّ إِنِّي أَسْأَلُكَ خَيْرَ مَا تَعْلَمُ وَأَعُوذُ بِكَ مِنْ شَرِّ مَا تَعْلَمُ وَأَسْتَغْفِرُكَ مِنْ كُلِّ مَا تَعْلَمُ إِنَّكَ أَنْتَ عَلَّامُ الْغُيُوبِ",
            transliteration = "Allāhu Akbar (34x), Alḥamdulillāh (33x), Subḥānallāh (33x) — Allāhumma innī as'aluka khayra mā ta'lam, wa a'ūdhu bika min sharri mā ta'lam, wa astaghfiruka min kulli mā ta'lam, innaka Anta 'Allāmul-ghuyūb.",
            translation = "Recite Tasbeeh-e-Fatima Zahra (SA), followed by: 'O Allah, I ask You for the best of what You know, seek refuge in You from the evil of what You know, and seek Your forgiveness for all that You know; indeed You are the Knower of the unseen.'",
            urduNote = "Namaz ke baad Sajda-e-Shukr aur Tasbeeh-e-Zahra (SA) namaz ko mukammal aur maqbool banati hai."
        ),
        SacredTextItem(
            id = "hadith_sadiq_quran",
            title = "Imam Ja'far al-Sadiq (AS) on Learning Quran",
            arabicTitle = "قول الإمام الصادق (ع) في القرآن",
            category = DuaCategory.HADITH,
            occasion = "Patron & Inspiration of Al-Sadiq Online Quran Academy",
            arabicText = "يَنْبَغِي لِلْمُؤْمِنِ أَنْ لَا يَمُوتَ حَتَّى يَتَعَلَّمَ الْقُرْآنَ أَوْ يَكُونَ فِي تَعَلُّمِهِ",
            transliteration = "Yanbaghī lil-mu'mini an lā yamūta ḥattā yata'allamal-Qur'āna aw yakūna fī ta'allumih.",
            translation = "It is befitting for a believer not to leave this world until they have learned the Holy Quran or are actively engaged in learning it. (Al-Kafi, Vol. 2)",
            urduNote = "Imam Ja'far al-Sadiq (AS) farmate hain ke momin ko chahiye ke woh Quran seekhe ya seekhne ke raaste mein rahe."
        ),
        SacredTextItem(
            id = "hadith_ali_children",
            title = "Imam Ali (AS) on Teaching Children",
            arabicTitle = "وصية أمير المؤمنين (ع)",
            category = DuaCategory.HADITH,
            occasion = "Guidance for parents enrolling children internationally",
            arabicText = "عَلِّمُوا أَوْلَادَكُمْ مَا يَنْفَعُهُمْ فِيهِ مِنَ الْقُرْآنِ وَالتَّفَقُّهِ فِي الدِّينِ",
            transliteration = "'Allimū awlādakum mā yanfa'uhum fīhi minal-Qur'āni wat-tafaqquhi fid-dīn.",
            translation = "Teach your children that which benefits them from the Book of Allah (Quran) and deep understanding of the religion.",
            urduNote = "Bachon ko Quran-e-Majeed aur deen ki taleem dena walidain ka sab se afzal haq hai."
        )
    )
}
