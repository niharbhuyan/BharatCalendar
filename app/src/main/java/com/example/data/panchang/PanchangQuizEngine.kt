package com.example.data.panchang

import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.holidays.PanchangLocalization
import com.example.localization.IndianLanguage

data class PanchangQuizQuestion(
    val id: String,
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val topicTag: String
)

data class DailyPanchangQuizSet(
    val dateIso: String,
    val languageCode: String,
    val title: String,
    val streakBadgeLabel: String,
    val questions: List<PanchangQuizQuestion>
)

data class QuizLearningProgress(
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalXp: Int = 0,
    val totalQuestionsAnswered: Int = 0,
    val totalCorrectAnswers: Int = 0,
    val lastCompletedDateIso: String = "",
    val activeDateIso: String = "",
    val todaySelectedAnswers: Map<Int, Int> = emptyMap()
) {
    val badges: List<String>
        get() = buildList {
            if (totalXp >= 30) add("Tithi Seeker")
            if (currentStreak >= 3 || bestStreak >= 3) add("Sankalp Streak 3d")
            if (totalXp >= 150) add("Panchang Scholar")
            if (bestStreak >= 7) add("Vedic Jyotish Master")
        }
}

/**
 * Generates an auto-updated daily 3-question Vedic Panchang, Regional Calendar & Cultural Quiz
 * grounded in today's astronomical Panchang, era math, and upcoming festivals across all 23 languages.
 */
object PanchangQuizEngine {

    fun generateDailyQuiz(
        year: Int,
        monthOneBased: Int,
        day: Int,
        panchang: PanchangInfo,
        upcomingHolidays: List<HolidayRecord>,
        state: IndianState,
        language: IndianLanguage,
        useNativeNumerals: Boolean = true
    ): DailyPanchangQuizSet {
        val code = language.code.lowercase()
        val seed = year * 10000 + monthOneBased * 100 + day

        // Q1: Today's Live Panchang (Tithi / Nakshatra / Yoga / Rahu Kaal)
        val q1 = buildTodayPanchangQuestion(code, panchang, seed)

        // Q2: Traditional Calendar / Era & Regional Panjika Systems (Vikram Samvat, Shaka, Purnimanta/Amanta)
        val q2 = buildEraAndTraditionQuestion(code, panchang, language, useNativeNumerals, seed)

        // Q3: Upcoming Festival / Vrat Cultural Knowledge anchored to today's month & state
        val q3 = buildCulturalFestivalQuestion(code, upcomingHolidays, panchang, state, seed)

        return DailyPanchangQuizSet(
            dateIso = panchang.dateIso,
            languageCode = language.code,
            title = localizedQuizHeader(code),
            streakBadgeLabel = "${language.nativeName} · Daily Sankalp Quiz",
            questions = listOf(q1, q2, q3)
        )
    }

    private fun buildTodayPanchangQuestion(
        code: String,
        panchang: PanchangInfo,
        seed: Int
    ): PanchangQuizQuestion {
        val askNakshatra = seed % 2 == 0
        return if (askNakshatra) {
            val idx0 = panchang.nakshatraIndex.coerceIn(0, 26)
            val correct = panchang.nakshatraName
            val d1 = PanchangLocalization.nakshatraName(code, (idx0 + 5) % 27)
            val d2 = PanchangLocalization.nakshatraName(code, (idx0 + 11) % 27)
            val d3 = PanchangLocalization.nakshatraName(code, (idx0 + 18) % 27)
            val options = rotatedOptions(correct, listOf(d1, d2, d3), seed)
            PanchangQuizQuestion(
                id = "q_nak_${panchang.dateIso}",
                questionText = localizedNakshatraPrompt(code, panchang.hinduMasaName, panchang.pakshaName),
                options = options.first,
                correctIndex = options.second,
                explanation = "${panchang.nakshatraName} (Pada ${panchang.nakshatraPada}) is active today until ${panchang.nakshatraEndTimeIst}, followed by ${panchang.nextNakshatraName}.",
                topicTag = "Live Nakshatra"
            )
        } else {
            val idx0 = panchang.tithiIndex.coerceIn(0, 29)
            val correct = "${panchang.pakshaName} ${panchang.tithiName}"
            val d1 = "${panchang.pakshaName} ${PanchangLocalization.tithiName(code, (idx0 + 2) % 30)}"
            val d2 = "${panchang.pakshaName} ${PanchangLocalization.tithiName(code, (idx0 + 6) % 30)}"
            val d3 = "${panchang.pakshaName} ${PanchangLocalization.tithiName(code, (idx0 + 10) % 30)}"
            val options = rotatedOptions(correct, listOf(d1, d2, d3), seed)
            PanchangQuizQuestion(
                id = "q_tithi_${panchang.dateIso}",
                questionText = localizedTithiPrompt(code, panchang.hinduMasaName),
                options = options.first,
                correctIndex = options.second,
                explanation = "Today's sunrise Tithi is $correct (Samapti ${panchang.tithiEndTimeIst}), marking ${panchang.moonPhaseName} (${panchang.moonIlluminationPercent}% illuminated).",
                topicTag = "Daily Tithi"
            )
        }
    }

    private fun buildEraAndTraditionQuestion(
        code: String,
        panchang: PanchangInfo,
        language: IndianLanguage,
        useNativeNumerals: Boolean,
        seed: Int
    ): PanchangQuizQuestion {
        val vsStr = language.formatNumber(panchang.vikramSamvat, useNativeNumerals)
        val vsNext = language.formatNumber(panchang.vikramSamvat + 12, useNativeNumerals)
        val vsPrev = language.formatNumber(panchang.vikramSamvat - 57, useNativeNumerals)
        val sakaStr = language.formatNumber(panchang.sakaSamvat, useNativeNumerals)
        val mode = seed % 3
        return when (mode) {
            0 -> {
                val options = rotatedOptions(
                    vsStr,
                    listOf(sakaStr, vsNext, vsPrev),
                    seed + 1
                )
                PanchangQuizQuestion(
                    id = "q_vs_${panchang.dateIso}",
                    questionText = localizedVikramPrompt(code),
                    options = options.first,
                    correctIndex = options.second,
                    explanation = "Vikram Samvat runs ~57 years ahead of Gregorian ($vsStr) while Saka Samvat ($sakaStr) runs ~78 years behind.",
                    topicTag = "Traditional Eras"
                )
            }
            1 -> {
                val correct = panchang.rahuKaal
                val options = rotatedOptions(
                    correct,
                    listOf(panchang.abhijitMuhurat, panchang.brahmaMuhurta, panchang.godhuliMuhurat.ifBlank { "06:00 PM – 06:24 PM" }),
                    seed + 2
                )
                PanchangQuizQuestion(
                    id = "q_rahu_${panchang.dateIso}",
                    questionText = localizedRahuPrompt(code, panchang.varaName.ifBlank { "Today" }),
                    options = options.first,
                    correctIndex = options.second,
                    explanation = "Rahu Kaal occupies one-eighth of daytime (${panchang.rahuKaal}), whereas Abhijit Muhurat (${panchang.abhijitMuhurat}) is midday auspicious.",
                    topicTag = "Muhurat & Kaal"
                )
            }
            else -> {
                val correct = panchang.brahmaMuhurta
                val options = rotatedOptions(
                    correct,
                    listOf(panchang.rahuKaal, panchang.yamagandaKaal.ifBlank { "12:00 PM – 01:30 PM" }, panchang.sunsetTime),
                    seed + 3
                )
                PanchangQuizQuestion(
                    id = "q_brahma_${panchang.dateIso}",
                    questionText = localizedBrahmaPrompt(code),
                    options = options.first,
                    correctIndex = options.second,
                    explanation = "Brahma Muhurta occurs 96 to 48 minutes before local sunrise (${panchang.brahmaMuhurta}), ideal for Sandhya, dhyana, and study.",
                    topicTag = "Sandhya & Muhurta"
                )
            }
        }
    }

    private fun buildCulturalFestivalQuestion(
        code: String,
        upcomingHolidays: List<HolidayRecord>,
        panchang: PanchangInfo,
        state: IndianState,
        seed: Int
    ): PanchangQuizQuestion {
        val nextFest = upcomingHolidays.firstOrNull()
        return if (nextFest != null) {
            val localizedTitle = nextFest.localizedTitle(code)
            val correctDate = "${nextFest.dateIso()} (${nextFest.religion.localizedLabel(code)})"
            val options = rotatedOptions(
                correctDate,
                listOf(
                    "${nextFest.year}-01-01 (${nextFest.religion.localizedLabel(code)})",
                    "${nextFest.year}-08-15 (National)",
                    "${nextFest.year}-12-25 (Winter)"
                ),
                seed + 5
            )
            PanchangQuizQuestion(
                id = "q_fest_${nextFest.id}_${panchang.dateIso}",
                questionText = localizedFestivalPrompt(code, localizedTitle, state.displayName),
                options = options.first,
                correctIndex = options.second,
                explanation = "$localizedTitle falls on ${nextFest.dateIso()} — ${nextFest.description.take(110)}",
                topicTag = "Regional Culture"
            )
        } else {
            val correct = "Ekadashi (11th Tithi of each Paksha)"
            val options = rotatedOptions(
                correct,
                listOf("Chaturthi (4th Tithi)", "Saptami (7th Tithi)", "Trayodashi (13th Tithi)"),
                seed + 5
            )
            PanchangQuizQuestion(
                id = "q_vrat_${panchang.dateIso}",
                questionText = localizedVratTriviaPrompt(code),
                options = options.first,
                correctIndex = options.second,
                explanation = "Ekadashi occurs twice every lunar month on the 11th Tithi of Shukla and Krishna Paksha; Trayodashi is Pradosham Vrat.",
                topicTag = "Vrat Tradition"
            )
        }
    }

    private fun rotatedOptions(correct: String, distractors: List<String>, seed: Int): Pair<List<String>, Int> {
        val unique = (listOf(correct) + distractors).distinct().toMutableList()
        while (unique.size < 4) {
            unique.add("Traditional Option ${unique.size + 1}")
        }
        val list = unique.take(4)
        val shift = ((seed % 4) + 4) % 4
        val rotated = list.indices.map { idx -> list[(idx + shift) % 4] }
        val correctIdx = rotated.indexOf(correct).coerceAtLeast(0)
        return rotated to correctIdx
    }

    private fun localizedQuizHeader(code: String): String = when (code) {
        "hi", "mr", "ne", "sa", "mai", "doi", "kok" -> "दैनिक पंचांग एवं संस्कृति क्विज़"
        "bn", "as" -> "দৈনিক পঞ্জিকা ও সংস্কৃতি কুইজ"
        "te" -> "దైనిక పంచాంగం & సంస్కృతి క్విజ్"
        "ta" -> "தினசரி பஞ்சாங்கம் & கலாச்சார வினாடி வினா"
        "gu" -> "દૈનિક પંચાંગ અને સંસ્કૃતિ ક્વિઝ"
        "kn" -> "ದೈನಂದಿನ ಪಂಚಾಂಗ ಮತ್ತು ಸಂಸ್ಕೃತಿ ರಸಪ್ರಶ್ನೆ"
        "or" -> "ଦୈନିକ ପାଞ୍ଜି ଓ ସଂସ୍କୃତି କୁଇଜ୍"
        "ml" -> "ദൈനംദിന പഞ്ചാംഗം & സംസ്കാര ക്വിസ്"
        "pa" -> "ਰੋਜ਼ਾਨਾ ਪੰਚਾਂਗ ਅਤੇ ਸੱਭਿਆਚਾਰ ਕੁਇਜ਼"
        "ur", "ks", "sd" -> "روزانہ پنچانگ اور ثقافتی کوئز"
        else -> "Daily Panchang & Culture Quiz"
    }

    private fun localizedNakshatraPrompt(code: String, masa: String, paksha: String): String = when (code) {
        "hi", "ne", "sa", "mai", "doi", "kok" -> "$masa मास ($paksha) में आज का प्रमुख नक्षत्र कौन सा है?"
        "mr" -> "$masa महिन्यात ($paksha) आज कोणते नक्षत्र आहे?"
        "bn", "as" -> "$masa মাসে ($paksha) আজকের প্রধান নক্ষত্র কোনটি?"
        "te" -> "$masa మాసంలో ($paksha) నేటి ప్రధాన నక్షత్రం ఏది?"
        "ta" -> "$masa மாதத்தில் ($paksha) இன்றைய நட்சத்திரம் எது?"
        "gu" -> "$masa માસમાં ($paksha) આજનું મુખ્ય નક્ષત્ર કયું છે?"
        "kn" -> "$masa ಮಾಸದಲ್ಲಿ ($paksha) ಇಂದಿನ ನಕ್ಷತ್ರ ಯಾವುದು?"
        "or" -> "$masa ମାସ ($paksha) ରେ ଆଜିର ମୁଖ୍ୟ ନକ୍ଷତ୍ର କ'ଣ?"
        "ml" -> "$masa മാസത്തിൽ ($paksha) ഇന്നത്തെ നക്ഷത്രം ഏതാണ്?"
        "pa" -> "$masa ਮਹੀਨੇ ($paksha) ਵਿੱਚ ਅੱਜ ਦਾ ਮੁੱਖ ਨਕਸ਼ੱਤਰ ਕਿਹੜਾ ਹੈ?"
        "ur", "ks", "sd" -> "آج ($masa · $paksha) کا کون سا نکشتر ہے؟"
        else -> "Which Nakshatra governs today's sunrise Panchang in $masa ($paksha)?"
    }

    private fun localizedTithiPrompt(code: String, masa: String): String = when (code) {
        "hi", "mr", "ne", "sa", "mai", "doi", "kok" -> "$masa मास में आज सूर्योदय की तिथि कौन सी है?"
        "bn", "as" -> "$masa মাসে আজ সূর্যোদয়ের তিথি কোনটি?"
        "te" -> "$masa మాసంలో నేటి సూర్యోదయ తిథి ఏది?"
        "ta" -> "$masa மாதத்தில் இன்றைய சூரியோதய திதி எது?"
        "gu" -> "$masa માસમાં આજની સૂર્યોદય તિથિ કઈ છે?"
        "kn" -> "$masa ಮಾಸದಲ್ಲಿ ಇಂದಿನ ಸೂರ್ಯೋದಯ ತಿಥಿ ಯಾವುದು?"
        "or" -> "$masa ମାସରେ ଆଜିର ସୂର୍ଯ୍ୟୋଦୟ ତିଥି କ'ଣ?"
        "ml" -> "$masa മാസത്തിലെ ഇന്നത്തെ സൂര്യോദയ തിഥി ഏതാണ്?"
        "pa" -> "$masa ਮਹੀਨੇ ਵਿੱਚ ਅੱਜ ਦੀ ਸੂਰਜ ਚੜ੍ਹਨ ਦੀ ਤਿਥੀ ਕਿਹੜੀ ਹੈ?"
        else -> "Which Paksha & Tithi is active at sunrise today in $masa?"
    }

    private fun localizedVikramPrompt(code: String): String = when (code) {
        "hi", "mr", "ne", "sa", "mai", "doi", "kok" -> "आज का सक्रिय विक्रम संवत वर्ष कौन सा है?"
        "bn", "as" -> "আজকের প্রচলিত বিক্রম সম্বৎ বর্ষ কোনটি?"
        "te" -> "ప్రస్తుత విక్రమ సంవత్సరం ఏది?"
        "ta" -> "தற்போதைய விக்ரம் சம்வத் ஆண்டு எது?"
        "gu" -> "આજનું ચાલુ વિક્રમ સંવત વર્ષ કયું છે?"
        "kn" -> "ಇಂದಿನ ವಿಕ್ರಮ ಸಂವತ್ಸರ ಯಾವುದು?"
        "or" -> "ଆଜିର ବିକ୍ରମ ସମ୍ବତ୍ ବର୍ଷ କେତେ?"
        else -> "Which Vikram Samvat year corresponds to today's traditional calendar?"
    }

    private fun localizedRahuPrompt(code: String, vara: String): String = when (code) {
        "hi", "mr", "ne", "sa", "mai", "doi" -> "$vara के लिए आज का राहुकाल समय कौन सा है?"
        "bn", "as" -> "$vara-এর আজকের রাহুকাল সময় কোনটি?"
        "te" -> "$vara నాటి నేటి రాహుకాలం సమయం ఏది?"
        "ta" -> "$vara அன்று இன்றைய ராகு காலம் எப்போது?"
        "gu" -> "$vara માટે આજનો રાહુકાળ સમય કયો છે?"
        "kn" -> "$vara ಇಂದಿನ ರಾಹುಕಾಲ ಸಮಯ ಯಾವುದು?"
        "or" -> "$vara ପାଇଁ ଆଜିର ରାହୁକାଳ ସମୟ କ'ଣ?"
        else -> "Which time window marks today's Rahu Kaal caution for $vara?"
    }

    private fun localizedBrahmaPrompt(code: String): String = when (code) {
        "hi", "mr", "ne", "sa" -> "सूर्योदय से पहले का पवित्र ब्रह्म मुहूर्त कब होता है?"
        "bn", "as" -> "সূর্যোদয়ের পূর্বের পবিত্র ব্রহ্ম মুহূর্তের সময় কোনটি?"
        "te" -> "సూర్యోదయానికి ముందు పవిత్ర బ్రహ్మ ముహూర్తం ఎప్పుడు?"
        "ta" -> "சூரிய உதயத்திற்கு முன் வரும் பிரம்ம முகூர்த்த நேரம் எது?"
        "gu" -> "સૂર્યોદય પહેલાંનો પવિત્ર બ્રહ્મ મુહૂર્ત સમય કયો છે?"
        "kn" -> "ಸೂರ್ಯೋದಯಕ್ಕೂ ಮುನ್ನಿನ ಬ್ರಹ್ಮ ಮುಹೂರ್ತ ಯಾವುದು?"
        "or" -> "ସୂର୍ଯ୍ୟୋଦୟ ପୂର୍ବର ପବିତ୍ର ବ୍ରହ୍ମ ମୁହୂର୍ତ୍ତ କେତେବେଳେ?"
        else -> "Which pre-dawn window marks today's Brahma Muhurta (96–48m before sunrise)?"
    }

    private fun localizedFestivalPrompt(code: String, festName: String, stateName: String): String = when (code) {
        "hi", "mr", "ne", "sa" -> "$stateName क्षेत्र में आगामी पर्व '$festName' किस तिथि को है?"
        "bn", "as" -> "$stateName অঞ্চলে আসন্ন উৎসব '$festName' কবে পালিত হবে?"
        "te" -> "$stateName లో రాబోయే '$festName' పండుగ ఎప్పుడు?"
        "ta" -> "$stateName பகுதியில் '$festName' பண்டிகை எப்போது வருகிறது?"
        "gu" -> "$stateName માં આગામી '$festName' પર્વ કઈ તારીખે છે?"
        "kn" -> "$stateName ನಲ್ಲಿ '$festName' ಹಬ್ಬ ಯಾವ ದಿನದಂದು ಬರುತ್ತದೆ?"
        "or" -> "$stateName ରେ ଆଗାମୀ '$festName' ପର୍ବ କେବେ ପଡ଼ିବ?"
        else -> "When is the upcoming festival '$festName' observed in $stateName?"
    }

    private fun localizedVratTriviaPrompt(code: String): String = when (code) {
        "hi", "mr", "ne", "sa" -> "प्रत्येक पक्ष की 11वीं तिथि को कौन सा प्रमुख उपवास रखा जाता है?"
        "bn", "as" -> "প্রতি পক্ষের ১১শ তিথিতে কোন পবিত্র ব্রত পালিত হয়?"
        "te" -> "ప్రతి పక్షంలోని 11వ తిథి నాడు ఆచరించే ప్రధాన వ్రతం ఏది?"
        "ta" -> "ஒவ்வொரு பக்ஷத்திலும் 11-ம் திதியில் அனுஷ்டிக்கப்படும் விரதம் எது?"
        "gu" -> "દરેક પક્ષની ૧૧મી તિથિએ કયું પવિત્ર વ્રત રાખવામાં આવે છે?"
        "kn" -> "ಪ್ರತಿ ಪಕ್ಷದ 11ನೇ ತಿಥಿಯಂದು ಆಚರಿಸುವ ವ್ರತ ಯಾವುದು?"
        "or" -> "ପ୍ରତି ପକ୍ଷର ୧୧ଶ ତିଥିରେ କେଉଁ ପବିତ୍ର ବ୍ରତ ପାଳନ କରାଯାଏ?"
        else -> "Which sacred fasting observance falls on the 11th Tithi of every lunar Paksha?"
    }
}
