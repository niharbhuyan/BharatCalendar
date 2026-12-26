package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.holidays.HolidayRecord
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangInfo
import com.example.data.local.GuestCalendarStore
import com.example.localization.I18nFormatter
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalizationFramework
import kotlin.math.abs

data class DailyPanchangNotificationContent(
    val title: String,
    val summaryLine: String,
    val bigTextBody: String,
    val dateIso: String,
    val tithiHighlight: String,
    val nakshatraHighlight: String
)

data class FestivalNotificationContent(
    val title: String,
    val body: String,
    val bigTextBody: String,
    val religionLabel: String,
    val regionLabel: String
)

data class AuspiciousMuhuratNotificationContent(
    val title: String,
    val summaryLine: String,
    val bigTextBody: String,
    val dateIso: String,
    val reminderId: String,
    val timeWindow: String
)

data class FcmRouteResolution(
    val channelId: String,
    val openTab: String,
    val notificationPriority: Int
)

data class LocalizedFcmChannelLabels(
    val groupName: String,
    val festivalChannelName: String,
    val festivalChannelDescription: String,
    val dailyPanchangChannelName: String,
    val dailyPanchangChannelDescription: String,
    val muhuratChannelName: String,
    val timedPushChannelName: String,
    val personalEventChannelName: String
)

object FestivalNotificationHelper {
    const val FCM_CHANNEL_GROUP_ID = "bharat_fcm_festival_panchang_group"
    const val CHANNEL_ID = "bharat_regional_festivals_channel"
    const val EVENT_CHANNEL_ID = "bharat_personal_event_reminders_channel"
    const val DAILY_PANCHANG_CHANNEL_ID = "bharat_daily_panchang_channel"
    const val AUSPICIOUS_MUHURAT_CHANNEL_ID = "bharat_auspicious_muhurat_channel"
    const val TIMED_AUSPICIOUS_PUSH_CHANNEL_ID = "bharat_timed_auspicious_push_channel"
    const val SUNRISE_SUNSET_VRAT_CHANNEL_ID = "bharat_sunrise_sunset_vrat_channel"
    const val EXTRA_FESTIVAL_DATE_ISO = "extra_festival_date_iso"
    const val EXTRA_OPEN_TAB = "extra_open_tab"
    const val TAB_PANJIKA = "panjika"
    const val TAB_FESTIVALS = "festivals"
    const val TAB_CALENDAR = "calendar"
    const val TAB_CHOGHADIYA = "choghadiya"

    private val KNOWN_CHANNEL_IDS = setOf(
        CHANNEL_ID,
        EVENT_CHANNEL_ID,
        DAILY_PANCHANG_CHANNEL_ID,
        AUSPICIOUS_MUHURAT_CHANNEL_ID,
        TIMED_AUSPICIOUS_PUSH_CHANNEL_ID,
        SUNRISE_SUNSET_VRAT_CHANNEL_ID
    )

    fun localizedChannelLabels(languageCode: String): LocalizedFcmChannelLabels {
        val code = languageCode.trim().lowercase().substringBefore('-').substringBefore('_')
        return when (code) {
            "hi" -> LocalizedFcmChannelLabels(
                groupName = "त्योहार और दैनिक पंचांग अलर्ट (FCM)",
                festivalChannelName = "त्योहार अनुस्मारक (Festival Reminders)",
                festivalChannelDescription = "आपके राज्य और भाषा के अनुसार आगामी भारतीय त्योहारों और क्षेत्रीय अवकाशों की FCM और स्थानीय सूचनाएं।",
                dailyPanchangChannelName = "दैनिक पंचांग अपडेट (Daily Panchang)",
                dailyPanchangChannelDescription = "प्रतिदिन की तिथि, नक्षत्र, योग, करण, अभिजित मुहूर्त और राहुकाल के दैनिक पंचांग अपडेट।",
                muhuratChannelName = "शुभ मुहूर्त अनुस्मारक",
                timedPushChannelName = "अभिजित मुहूर्त और शुभ समय पुश अलर्ट",
                personalEventChannelName = "व्यक्तिगत कार्यक्रम अनुस्मारक"
            )
            "bn" -> LocalizedFcmChannelLabels(
                groupName = "উৎসব ও দৈনিক পঞ্জিকা সতর্কতা (FCM)",
                festivalChannelName = "উৎসব অনুস্মারক (Festival Reminders)",
                festivalChannelDescription = "আপনার রাজ্য ও ভাষা অনুযায়ী আসন্ন উৎসব ও আঞ্চলিক ছুটির FCM ও স্থানীয় বিজ্ঞপ্তি।",
                dailyPanchangChannelName = "দৈনিক পঞ্জিকা আপডেট (Daily Panchang)",
                dailyPanchangChannelDescription = "তিথি, নক্ষত্র, যোগ, করণ, অভিজিৎ মুহূর্ত ও রাহুকালের দৈনিক পঞ্জিকা আপডেট।",
                muhuratChannelName = "শুভ মুহূর্ত অনুস্মারক",
                timedPushChannelName = "অভিজিৎ মুহূর্ত ও শুভ সময়ের পুশ অ্যালার্ট",
                personalEventChannelName = "ব্যক্তিগত ইভেন্ট অনুস্মারক"
            )
            "te" -> LocalizedFcmChannelLabels(
                groupName = "పండుగలు & దైనిక పంచాంగం అలర్ట్‌లు (FCM)",
                festivalChannelName = "పండుగ రిమైండర్‌లు (Festival Reminders)",
                festivalChannelDescription = "మీ రాష్ట్రం మరియు భాష ఆధారంగా రాబోయే పండుగలు మరియు ప్రాంతీయ సెలవుల FCM నోటిఫికేషన్‌లు.",
                dailyPanchangChannelName = "దైనిక పంచాంగం అప్‌డేట్‌లు (Daily Panchang)",
                dailyPanchangChannelDescription = "రోజువారీ తిథి, నక్షత్రం, యోగం, కరణం, అభిజిత్ ముహూర్తం మరియు రాహుకాలం వివరాలు.",
                muhuratChannelName = "శుభ ముహూర్త రిమైండర్‌లు",
                timedPushChannelName = "అభిజిత్ ముహూర్తం & శుభ సమయ పుష్ అలర్ట్‌లు",
                personalEventChannelName = "వ్యక్తిగత ఈవెంట్ రిమైండర్‌లు"
            )
            "mr" -> LocalizedFcmChannelLabels(
                groupName = "सण आणि दैनिक पंचांग अलर्ट (FCM)",
                festivalChannelName = "सण स्मरणपत्रे (Festival Reminders)",
                festivalChannelDescription = "तुमच्या राज्य आणि भाषेनुसार आगामी सण आणि प्रादेशिक सुट्ट्यांच्या FCM सूचना.",
                dailyPanchangChannelName = "दैनिक पंचांग अपडेट्स (Daily Panchang)",
                dailyPanchangChannelDescription = "रोजची तिथी, नक्षत्र, योग, करण, अभिजित मुहूर्त आणि राहुकाळ यांचे दैनिक पंचांग अपडेट्स.",
                muhuratChannelName = "शुभ मुहूर्त स्मरणपत्रे",
                timedPushChannelName = "अभिजित मुहूर्त व शुभ वेळ पुश अलर्ट",
                personalEventChannelName = "वैयक्तिक कार्यक्रम स्मरणपत्रे"
            )
            "ta" -> LocalizedFcmChannelLabels(
                groupName = "பண்டிகை & தினசரி பஞ்சாங்கம் அறிவிப்புகள் (FCM)",
                festivalChannelName = "பண்டிகை நினைவூட்டல்கள் (Festival Reminders)",
                festivalChannelDescription = "உங்கள் மாநிலம் மற்றும் மொழிக்கு ஏற்ப வரவிருக்கும் பண்டிகைகள் மற்றும் விடுமுறைகளின் FCM அறிவிப்புகள்.",
                dailyPanchangChannelName = "தினசரி பஞ்சாங்கம் புதுப்பிப்புகள் (Daily Panchang)",
                dailyPanchangChannelDescription = "தினசரி திதி, நட்சத்திரம், யோகம், கரணம், அபிஜித் முகூர்த்தம் மற்றும் ராகு காலம் தகவல்கள்.",
                muhuratChannelName = "சுப முகூர்த்த நினைவூட்டல்கள்",
                timedPushChannelName = "அபிஜித் முகூர்த்தம் & சுப நேர புஷ் அறிவிப்புகள்",
                personalEventChannelName = "தனிப்பட்ட நிகழ்வு நினைவூட்டல்கள்"
            )
            "gu" -> LocalizedFcmChannelLabels(
                groupName = "તહેવાર અને દૈનિક પંચાંગ એલર્ટ (FCM)",
                festivalChannelName = "તહેવાર રિમાઇન્ડર્સ (Festival Reminders)",
                festivalChannelDescription = "તમારા રાજ્ય અને ભાષા મુજબ આગામી તહેવારો અને પ્રાદેશિક રજાઓની FCM સૂચનાઓ.",
                dailyPanchangChannelName = "દૈનિક પંચાંગ અપડેટ્સ (Daily Panchang)",
                dailyPanchangChannelDescription = "દૈનિક તિથિ, નક્ષત્ર, યોગ, કરણ, અભિજિત મુહૂર્ત અને રાહુકાળના પંચાંગ અપડેટ્સ.",
                muhuratChannelName = "શુભ મુહૂર્ત રિમાઇન્ડર્સ",
                timedPushChannelName = "અભિજિત મુહૂર્ત અને શુભ સમય પુશ એલર્ટ",
                personalEventChannelName = "વ્યક્તિગત ઇવેન્ટ રિમાઇન્ડર્સ"
            )
            "kn" -> LocalizedFcmChannelLabels(
                groupName = "ಹಬ್ಬ ಮತ್ತು ದೈನಂದಿನ ಪಂಚಾಂಗ ಎಚ್ಚರಿಕೆಗಳು (FCM)",
                festivalChannelName = "ಹಬ್ಬದ ಜ್ಞಾಪನೆಗಳು (Festival Reminders)",
                festivalChannelDescription = "ನಿಮ್ಮ ರಾಜ್ಯ ಮತ್ತು ಭಾಷೆಗೆ ಅನುಗುಣವಾಗಿ ಮುಂಬರುವ ಹಬ್ಬಗಳು ಮತ್ತು ಪ್ರಾದೇಶಿಕ ರಜೆಗಳ FCM ಸೂಚನೆಗಳು.",
                dailyPanchangChannelName = "ದೈನಂದಿನ ಪಂಚಾಂಗ ನವೀಕರಣಗಳು (Daily Panchang)",
                dailyPanchangChannelDescription = "ದೈನಂದಿನ ತಿಥಿ, ನಕ್ಷತ್ರ, ಯೋಗ, ಕರಣ, ಅಭಿಜಿತ್ ಮುಹೂರ್ತ ಮತ್ತು ರಾಹುಕಾಲದ ವಿವರಗಳು.",
                muhuratChannelName = "ಶುಭ ಮುಹೂರ್ತ ಜ್ಞಾಪನೆಗಳು",
                timedPushChannelName = "ಅಭಿಜಿತ್ ಮುಹೂರ್ತ ಮತ್ತು ಶುಭ ಸಮಯದ ಪುಶ್ ಎಚ್ಚರಿಕೆಗಳು",
                personalEventChannelName = "ವೈಯಕ್ತಿಕ ಕಾರ್ಯಕ್ರಮ ಜ್ಞಾಪನೆಗಳು"
            )
            "or" -> LocalizedFcmChannelLabels(
                groupName = "ପର୍ବପର୍ବାଣି ଓ ଦୈନିକ ପାଞ୍ଜି ସୂଚନା (FCM)",
                festivalChannelName = "ପର୍ବପର୍ବାଣି ସ୍ମାରକୀ (Festival Reminders)",
                festivalChannelDescription = "ଆପଣଙ୍କ ରାଜ୍ୟ ଓ ଭାଷା ଅନୁଯାୟୀ ଆଗାମୀ ପର୍ବ ଓ ଆଞ୍ଚଳିକ ଛୁଟିର FCM ଓ ସ୍ଥାନୀୟ ସୂଚନା।",
                dailyPanchangChannelName = "ଦୈନିକ ପାଞ୍ଜି ଅପଡେଟ୍ (Daily Panchang)",
                dailyPanchangChannelDescription = "ଦୈନିକ ତିଥି, ନକ୍ଷତ୍ର, ଯୋଗ, କରଣ, ଅଭିଜିତ ମୁହୂର୍ତ୍ତ ଓ ରାହୁକାଳ ସୂଚନା।",
                muhuratChannelName = "ଶୁଭ ମୁହୂର୍ତ୍ତ ସ୍ମାରକୀ",
                timedPushChannelName = "ଅଭିଜିତ ମୁହୂର୍ତ୍ତ ଓ ଶୁଭ ସମୟ ପୁଶ୍ ଆଲର୍ଟ",
                personalEventChannelName = "ବ୍ୟକ୍ତିଗତ କାର୍ଯ୍ୟକ୍ରମ ସ୍ମାରକୀ"
            )
            else -> LocalizedFcmChannelLabels(
                groupName = "Festivals & Daily Panchang (FCM)",
                festivalChannelName = "Festival Reminders (FCM & Regional)",
                festivalChannelDescription = "FCM push and scheduled reminders for upcoming Indian festivals and regional state holidays in your chosen language.",
                dailyPanchangChannelName = "Daily Panchang Updates (Tithi & Nakshatra)",
                dailyPanchangChannelDescription = "Daily Panchang updates via FCM and local schedule featuring Tithi, Nakshatra, Yoga, Karana, Abhijit Muhurat, and Rahu Kaal.",
                muhuratChannelName = "Auspicious Muhurat Reminders",
                timedPushChannelName = "Abhijit Muhurat & Auspicious Timing Push Alerts",
                personalEventChannelName = "Personal Event Reminders"
            )
        }
    }

    /**
     * Pure-Kotlin FCM payload router mapping incoming remote message types and optional explicit
     * channel IDs onto the dedicated Android NotificationChannel and deep-link destination tab.
     */
    fun resolveFcmChannelAndRoute(
        alertType: String,
        explicitChannelId: String? = null,
        explicitOpenTab: String? = null
    ): FcmRouteResolution {
        val normalizedType = alertType.trim().lowercase()
        val normalizedExplicitChannel = explicitChannelId?.trim()?.takeIf { it in KNOWN_CHANNEL_IDS }

        val defaultResolution = when (normalizedType) {
            "festival", "festival_reminder", "regional_festival", "holiday", "festivals" ->
                FcmRouteResolution(
                    channelId = CHANNEL_ID,
                    openTab = TAB_FESTIVALS,
                    notificationPriority = NotificationCompat.PRIORITY_HIGH
                )
            "daily_panchang", "panchang", "panchang_update", "tithi_update", "daily_panchang_update" ->
                FcmRouteResolution(
                    channelId = DAILY_PANCHANG_CHANNEL_ID,
                    openTab = TAB_PANJIKA,
                    notificationPriority = NotificationCompat.PRIORITY_DEFAULT
                )
            "abhijit_muhurat", "auspicious_timing", "muhurat", "muhurat_alert" ->
                FcmRouteResolution(
                    channelId = TIMED_AUSPICIOUS_PUSH_CHANNEL_ID,
                    openTab = TAB_PANJIKA,
                    notificationPriority = NotificationCompat.PRIORITY_HIGH
                )
            "personal_event", "event_reminder" ->
                FcmRouteResolution(
                    channelId = EVENT_CHANNEL_ID,
                    openTab = TAB_CALENDAR,
                    notificationPriority = NotificationCompat.PRIORITY_HIGH
                )
            else ->
                FcmRouteResolution(
                    channelId = TIMED_AUSPICIOUS_PUSH_CHANNEL_ID,
                    openTab = TAB_PANJIKA,
                    notificationPriority = NotificationCompat.PRIORITY_HIGH
                )
        }

        val finalChannel = normalizedExplicitChannel ?: defaultResolution.channelId
        val finalTab = explicitOpenTab?.trim()?.takeIf { it.isNotBlank() } ?: when (finalChannel) {
            CHANNEL_ID -> TAB_FESTIVALS
            DAILY_PANCHANG_CHANNEL_ID, TIMED_AUSPICIOUS_PUSH_CHANNEL_ID, AUSPICIOUS_MUHURAT_CHANNEL_ID -> TAB_PANJIKA
            EVENT_CHANNEL_ID -> TAB_CALENDAR
            else -> defaultResolution.openTab
        }
        val finalPriority = when (finalChannel) {
            DAILY_PANCHANG_CHANNEL_ID, AUSPICIOUS_MUHURAT_CHANNEL_ID -> NotificationCompat.PRIORITY_DEFAULT
            else -> NotificationCompat.PRIORITY_HIGH
        }
        return FcmRouteResolution(
            channelId = finalChannel,
            openTab = finalTab,
            notificationPriority = finalPriority
        )
    }

    fun createNotificationChannel(context: Context, languageCodeOverride: String? = null) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val languageCode = languageCodeOverride
                ?: runCatching { GuestCalendarStore(context.applicationContext).getLanguageCode() }
                    .getOrDefault("en")
            val labels = localizedChannelLabels(languageCode)

            manager.createNotificationChannelGroup(
                NotificationChannelGroup(FCM_CHANNEL_GROUP_ID, labels.groupName)
            )

            val festivalChannel = NotificationChannel(
                CHANNEL_ID,
                labels.festivalChannelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = labels.festivalChannelDescription
                group = FCM_CHANNEL_GROUP_ID
                enableVibration(true)
            }
            val eventChannel = NotificationChannel(
                EVENT_CHANNEL_ID,
                labels.personalEventChannelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Cross-device personal calendar event and puja reminders synced via Firestore."
            }
            val dailyPanchangChannel = NotificationChannel(
                DAILY_PANCHANG_CHANNEL_ID,
                labels.dailyPanchangChannelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = labels.dailyPanchangChannelDescription
                group = FCM_CHANNEL_GROUP_ID
                enableVibration(true)
            }
            val muhuratChannel = NotificationChannel(
                AUSPICIOUS_MUHURAT_CHANNEL_ID,
                labels.muhuratChannelName,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Local reminders for upcoming auspicious Muhurats, Ekadashi, Purnima, Siddha Yogas, and ceremony timings."
                group = FCM_CHANNEL_GROUP_ID
            }
            val timedPushChannel = NotificationChannel(
                TIMED_AUSPICIOUS_PUSH_CHANNEL_ID,
                labels.timedPushChannelName,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Timely heads-up push alerts right before Abhijit Muhurat, Brahma Muhurta, Amrit Kaal, Vijaya Muhurat, and major festivals."
                group = FCM_CHANNEL_GROUP_ID
                enableVibration(true)
            }
            val alarmChannel = NotificationChannel(
                SUNRISE_SUNSET_VRAT_CHANNEL_ID,
                "Sunrise, Sunset & Vrat Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Exact local alarms for daily Vedic Panchang, Sunrise (Suryodaya), Sunset (Sandhya), and Festival Fasts (Ekadashi, Pradosh, Purnima, Amavasya)."
                group = FCM_CHANNEL_GROUP_ID
                enableVibration(true)
            }
            manager.createNotificationChannel(festivalChannel)
            manager.createNotificationChannel(eventChannel)
            manager.createNotificationChannel(dailyPanchangChannel)
            manager.createNotificationChannel(muhuratChannel)
            manager.createNotificationChannel(timedPushChannel)
            manager.createNotificationChannel(alarmChannel)
        }
    }

    fun openNotificationChannelSettings(context: Context, channelId: String) {
        createNotificationChannel(context)
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        } else {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra("app_package", context.packageName)
                putExtra("app_uid", context.applicationInfo.uid)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun formatDailyPanchangNotificationContent(
        year: Int,
        monthOneBased: Int,
        day: Int,
        panchang: PanchangInfo,
        languageCode: String,
        useNativeNumerals: Boolean,
        almanacName: String,
        todayFestivals: List<HolidayRecord> = emptyList()
    ): DailyPanchangNotificationContent {
        val language = IndianLanguageRegistry.byCode(languageCode)
        val strings = LocalizationFramework.stringsFor(language.code)
        val dayStr = language.formatNumber(day, useNativeNumerals)
        val monthStr = language.months.getOrElse(monthOneBased - 1) { "" }
        val yearStr = language.formatNumber(year, useNativeNumerals)

        val tithiDisplay = "${panchang.tithiName} (${panchang.pakshaName})"
        val nakshatraDisplay = panchang.nakshatraName

        val title = "☀️ ${strings.panchangTitle} · $dayStr $monthStr $yearStr (${panchang.hinduMasaName})"
        val summaryLine =
            "${strings.tithiLabel}: $tithiDisplay · ${strings.nakshatraLabel}: $nakshatraDisplay · ${strings.muhuratLabel}: ${panchang.abhijitMuhurat}"

        val bigTextBody = buildString {
            appendLine("✨ ${strings.tithiLabel}: $tithiDisplay")
            appendLine("🌟 ${strings.nakshatraLabel}: $nakshatraDisplay")
            appendLine("🪐 ${strings.yogaLabel}: ${panchang.yogaName} · ${strings.karanaLabel}: ${panchang.karanaName}")
            appendLine("🕰️ ${strings.muhuratLabel}: ${panchang.abhijitMuhurat} · ${strings.rahuKaalLabel}: ${panchang.rahuKaal}")
            appendLine("🌅 ${strings.sunriseLabel}: ${panchang.sunriseTime} · ${strings.sunsetLabel}: ${panchang.sunsetTime}")
            if (todayFestivals.isNotEmpty()) {
                val festTitles = todayFestivals.take(2).joinToString(", ") { it.localizedTitle(language.code) }
                appendLine("🪔 Today: $festTitles")
            }
            append("📖 $almanacName · ${panchang.locationLabel}")
        }.trim()

        return DailyPanchangNotificationContent(
            title = title,
            summaryLine = summaryLine,
            bigTextBody = bigTextBody,
            dateIso = panchang.dateIso,
            tithiHighlight = tithiDisplay,
            nakshatraHighlight = nakshatraDisplay
        )
    }

    fun postDailyPanchangNotification(
        context: Context,
        content: DailyPanchangNotificationContent
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_FESTIVAL_DATE_ISO, content.dateIso)
        }
        val notificationId = 900_000 + (abs(content.dateIso.hashCode()) % 90_000)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val brandLargeIcon = decodeBrandLargeIcon(context)
        val notification = NotificationCompat.Builder(context, DAILY_PANCHANG_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bharat)
            .apply { if (brandLargeIcon != null) setLargeIcon(brandLargeIcon) }
            .setContentTitle(content.title)
            .setContentText(content.summaryLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content.bigTextBody))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun formatFestivalNotificationContent(
        holiday: HolidayRecord,
        languageCode: String,
        useNativeNumerals: Boolean,
        state: IndianState,
        daysUntil: Int
    ): FestivalNotificationContent {
        val language = IndianLanguageRegistry.byCode(languageCode)
        val strings = LocalizationFramework.stringsFor(language.code)
        val localizedTitle = holiday.localizedTitle(language.code)
        val countdownPrefix = I18nFormatter.formatRelativeDays(daysUntil, language, useNativeNumerals)
        val religionLabel = holiday.religion.localizedLabel(language.code)
        val regionLabel = if (holiday.isPanIndia()) {
            strings.allStates
        } else if (state != IndianState.ALL_INDIA && holiday.states.contains(state)) {
            state.displayName
        } else {
            holiday.states.joinToString(", ") { it.displayName }
        }
        val title = "$countdownPrefix: $localizedTitle"
        val body = "$religionLabel · $regionLabel — ${holiday.description}"
        val bigTextBody = "$religionLabel · $regionLabel (${holiday.tradition})\n${holiday.description}"
        return FestivalNotificationContent(
            title = title,
            body = body,
            bigTextBody = bigTextBody,
            religionLabel = religionLabel,
            regionLabel = regionLabel
        )
    }

    fun postFestivalNotification(
        context: Context,
        holiday: HolidayRecord,
        languageCode: String,
        useNativeNumerals: Boolean,
        state: IndianState,
        daysUntil: Int
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val content = formatFestivalNotificationContent(
            holiday = holiday,
            languageCode = languageCode,
            useNativeNumerals = useNativeNumerals,
            state = state,
            daysUntil = daysUntil
        )

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_FESTIVAL_DATE_ISO, holiday.dateIso())
        }
        val notificationId = abs(holiday.id.hashCode()).coerceAtLeast(1001)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val brandLargeIcon = decodeBrandLargeIcon(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bharat)
            .apply { if (brandLargeIcon != null) setLargeIcon(brandLargeIcon) }
            .setContentTitle(content.title)
            .setContentText(content.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content.bigTextBody))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun postPersonalEventReminder(
        context: Context,
        event: com.example.data.firebase.CalendarEvent,
        languageCode: String,
        useNativeNumerals: Boolean,
        daysUntil: Int
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val language = IndianLanguageRegistry.byCode(languageCode)
        val countdownPrefix = I18nFormatter.formatRelativeDays(daysUntil, language, useNativeNumerals)
        val timeSegment = event.timeLabel?.takeIf { it.isNotBlank() }?.let { " at $it" } ?: ""
        val categoryLabel = event.parsedCategory().label
        val noteLine = event.notes?.takeIf { it.isNotBlank() }?.let { " — $it" } ?: ""

        val title = "Reminder ($countdownPrefix): ${event.title}"
        val body = "$categoryLabel · ${event.dateIso}$timeSegment$noteLine"

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_FESTIVAL_DATE_ISO, event.dateIso)
        }
        val notificationId = 500_000 + (abs(event.id.hashCode()) % 400_000)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val brandLargeIcon = decodeBrandLargeIcon(context)
        val notification = NotificationCompat.Builder(context, EVENT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bharat)
            .apply { if (brandLargeIcon != null) setLargeIcon(brandLargeIcon) }
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun formatAuspiciousMuhuratNotificationContent(
        reminder: UpcomingMuhuratReminder,
        languageCode: String,
        useNativeNumerals: Boolean
    ): AuspiciousMuhuratNotificationContent {
        val language = IndianLanguageRegistry.byCode(languageCode)
        val strings = LocalizationFramework.stringsFor(language.code)
        val countdown = I18nFormatter.formatRelativeDays(
            daysUntil = reminder.daysUntil,
            language = language,
            useNativeNumerals = useNativeNumerals
        )
        val title = "✨ $countdown · ${reminder.title}"
        val summaryLine = buildString {
            append(strings.muhuratLabel)
            append(": ")
            append(reminder.timeWindow)
            if (reminder.tithiAndNakshatra.isNotBlank()) {
                append(" · ")
                append(reminder.tithiAndNakshatra)
            }
        }
        val bigTextBody = buildString {
            appendLine("🕰️ ${strings.muhuratLabel}: ${reminder.timeWindow}")
            if (reminder.tithiAndNakshatra.isNotBlank()) {
                appendLine("🌙 ${reminder.tithiAndNakshatra}")
            }
            if (reminder.subtitle.isNotBlank()) {
                appendLine("📍 ${reminder.subtitle} (${reminder.dateIso})")
            }
            append("🪔 ${reminder.guidance}")
        }.trim()

        return AuspiciousMuhuratNotificationContent(
            title = title,
            summaryLine = summaryLine,
            bigTextBody = bigTextBody,
            dateIso = reminder.dateIso,
            reminderId = reminder.id,
            timeWindow = reminder.timeWindow
        )
    }

    fun postAuspiciousMuhuratNotification(
        context: Context,
        content: AuspiciousMuhuratNotificationContent
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_FESTIVAL_DATE_ISO, content.dateIso)
            putExtra(EXTRA_OPEN_TAB, TAB_PANJIKA)
        }
        val notificationId = 700_000 + (abs(content.reminderId.hashCode()) % 180_000)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val brandLargeIcon = decodeBrandLargeIcon(context)
        val notification = NotificationCompat.Builder(context, AUSPICIOUS_MUHURAT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bharat)
            .apply { if (brandLargeIcon != null) setLargeIcon(brandLargeIcon) }
            .setContentTitle(content.title)
            .setContentText(content.summaryLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(content.bigTextBody))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun postTimedAuspiciousPushNotification(
        context: Context,
        title: String,
        summaryLine: String,
        bigTextBody: String,
        dateIso: String,
        uniqueKey: String,
        openTab: String = TAB_PANJIKA
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_FESTIVAL_DATE_ISO, dateIso)
            putExtra(EXTRA_OPEN_TAB, openTab)
        }
        val notificationId = 810_000 + (abs(uniqueKey.hashCode()) % 80_000)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val brandLargeIcon = decodeBrandLargeIcon(context)
        val notification = NotificationCompat.Builder(context, TIMED_AUSPICIOUS_PUSH_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_bharat)
            .apply { if (brandLargeIcon != null) setLargeIcon(brandLargeIcon) }
            .setContentTitle(title)
            .setContentText(summaryLine)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigTextBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun postRemotePushNotification(
        context: Context,
        title: String,
        body: String,
        channelId: String = TIMED_AUSPICIOUS_PUSH_CHANNEL_ID,
        dateIso: String? = null,
        openTab: String? = null
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (!dateIso.isNullOrBlank()) putExtra(EXTRA_FESTIVAL_DATE_ISO, dateIso)
            if (!openTab.isNullOrBlank()) putExtra(EXTRA_OPEN_TAB, openTab)
        }
        val notificationId = 950_000 + (abs("$title|$body|${dateIso.orEmpty()}".hashCode()) % 40_000)
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val resolvedChannel = when (channelId) {
            CHANNEL_ID, EVENT_CHANNEL_ID, DAILY_PANCHANG_CHANNEL_ID,
            AUSPICIOUS_MUHURAT_CHANNEL_ID, TIMED_AUSPICIOUS_PUSH_CHANNEL_ID -> channelId
            else -> TIMED_AUSPICIOUS_PUSH_CHANNEL_ID
        }
        val resolvedPriority = when (resolvedChannel) {
            DAILY_PANCHANG_CHANNEL_ID, AUSPICIOUS_MUHURAT_CHANNEL_ID -> NotificationCompat.PRIORITY_DEFAULT
            else -> NotificationCompat.PRIORITY_HIGH
        }
        val brandLargeIcon = decodeBrandLargeIcon(context)
        val notification = NotificationCompat.Builder(context, resolvedChannel)
            .setSmallIcon(R.drawable.ic_notification_bharat)
            .apply { if (brandLargeIcon != null) setLargeIcon(brandLargeIcon) }
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(resolvedPriority)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    fun postPanchangAlarmNotification(
        context: Context,
        alarmType: PanchangAlarmType,
        title: String,
        body: String,
        bigTextBody: String,
        dateIso: String? = null,
        openTab: String = TAB_PANJIKA
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val channelId = when (alarmType) {
            PanchangAlarmType.DAILY_PANCHANG -> DAILY_PANCHANG_CHANNEL_ID
            PanchangAlarmType.SUNRISE,
            PanchangAlarmType.SUNSET,
            PanchangAlarmType.FESTIVAL_FAST,
            PanchangAlarmType.FESTIVAL_FAST_EVE,
            PanchangAlarmType.PRATAH_SANDHYA,
            PanchangAlarmType.MADHYAHNA_SANDHYA,
            PanchangAlarmType.SAYAM_SANDHYA,
            PanchangAlarmType.EKADASHI_VRAT,
            PanchangAlarmType.PRADOSHAM_VRAT -> SUNRISE_SUNSET_VRAT_CHANNEL_ID
        }
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (!dateIso.isNullOrBlank()) putExtra(EXTRA_FESTIVAL_DATE_ISO, dateIso)
            putExtra(EXTRA_OPEN_TAB, openTab)
        }
        val notificationId = 910_000 + alarmType.requestCodeBase
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val brandLargeIcon = decodeBrandLargeIcon(context)
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_bharat)
            .apply { if (brandLargeIcon != null) setLargeIcon(brandLargeIcon) }
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bigTextBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun decodeBrandLargeIcon(context: Context): Bitmap? {
        return runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.bharat_calendar_emblem_round)
        }.getOrNull()
    }
}
