package com.example

import androidx.compose.ui.graphics.FilterQuality
import com.example.data.ai.AiDailyPanchangDetails
import com.example.data.ai.BharatAiService
import com.example.data.ai.CardOverlayTheme
import com.example.data.ai.CulturalWisdomTopic
import com.example.data.ai.FestivalGreetingCatalog
import com.example.data.ai.GreetingCardFestival
import com.example.data.ai.ImageQualityTier
import com.example.data.ai.ImageResolutionOption
import com.example.data.firebase.CalendarEvent
import com.example.data.firebase.EventCategory
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.IndianState
import com.example.data.holidays.PanchangEngine
import com.example.data.odia.OdiaCalendarCatalog
import com.example.data.odia.OdiaPanjikaEdition
import com.example.data.panchang.MuhuratCeremony
import com.example.data.panchang.PanchangSuiteEngine
import com.example.data.panchang.RegionalPanjikaCatalog
import com.example.data.panchang.VedicRashi
import com.example.localization.IndianLanguageRegistry
import com.example.localization.LocalizationFramework
import com.example.ui.GreetingCardBitmapRenderer
import com.example.ui.WallCalendar4kExporter
import com.example.ui.WallCalendarExportFormat
import com.example.ui.theme.UltraHd4kConfig
import com.example.viewmodel.AiDailyPanchangUiState
import com.example.viewmodel.AiQueryMode
import com.example.viewmodel.AiStudioViewModel
import com.example.viewmodel.AiTextUiState
import com.example.widget.PanchangWidgetData
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun allLanguagesHaveLocalizedStringsAndLabels() {
    assertEquals(23, IndianLanguageRegistry.allLanguages.size)
    IndianLanguageRegistry.allLanguages.forEach { lang ->
      val strings = LocalizationFramework.stringsFor(lang.code)
      assertTrue(strings.appTitle.isNotBlank())
      assertTrue(strings.chooseLanguageTitle.isNotBlank())
      assertTrue(strings.otherLanguagesOption.isNotBlank())
      assertTrue(strings.continueInLanguage.isNotBlank())
      assertEquals(12, lang.months.size)
      assertEquals(7, lang.weekdaysShort.size)
    }
    assertTrue(IndianLanguageRegistry.byCode("ur").isRtl)
    assertTrue(IndianLanguageRegistry.byCode("ks").isRtl)
    assertEquals("୨୦୨୬", IndianLanguageRegistry.byCode("or").formatNumber(2026, true))
  }

  @Test
  fun odiaPanjikasAndCatalogAreComplete() {
    assertEquals(8, OdiaPanjikaEdition.entries.size)
    assertEquals(12, OdiaCalendarCatalog.twelveSankrantis.size)
    OdiaPanjikaEdition.entries.forEach { edition ->
      assertTrue(edition.publisherOrMatha.isNotBlank())
      assertTrue(edition.astronomicalSystem.isNotBlank())
      assertTrue(edition.primaryFocus.isNotEmpty())
      assertTrue(OdiaCalendarCatalog.filterFestivals(2026, edition, null, "").isNotEmpty())
    }
    val meta = OdiaCalendarCatalog.yearMetadataForDate(2026, 12, 6)
    assertTrue(meta.gajapatiAnka % 10 != 0 && meta.gajapatiAnka % 10 != 6)
    assertTrue(meta.odiaBara.isNotBlank())
    assertTrue(meta.ayana.isNotBlank())
  }

  @Test
  fun allLanguagesHaveRegionalPanjikaProfilesAndEras() {
    assertEquals(23, RegionalPanjikaCatalog.profilesByLanguage.size)
    IndianLanguageRegistry.allLanguages.forEach { lang ->
      val profile = RegionalPanjikaCatalog.forLanguage(lang.code)
      assertEquals(lang.code, profile.languageCode)
      assertTrue(profile.calendarTraditionTitle.isNotBlank())
      assertTrue(profile.almanacs.isNotEmpty())
      assertTrue(profile.signatureObservances.isNotEmpty())
      assertTrue(profile.newYearName.isNotBlank())
      assertTrue(profile.eraYearForDate(2026, 12, 6) > 0)
    }
  }

  @Test
  fun panchangEngineLocalizesAcrossScripts() {
    val scripts = listOf("hi", "bn", "te", "ta", "kn", "ml", "gu", "or", "pa")
    scripts.forEach { code ->
      val lang = IndianLanguageRegistry.byCode(code)
      val info = PanchangEngine.computeForDate(2026, 12, 6, lang, IndianState.ALL_INDIA)
      assertTrue(info.tithiName.isNotBlank())
      assertTrue(info.nakshatraName.isNotBlank())
      assertTrue(info.yogaName.isNotBlank())
      assertTrue(info.karanaName.isNotBlank())
      assertTrue(info.regionalEraYear > 0)
      assertTrue(info.tithiName.any { it.code > 127 })
      assertTrue(info.nakshatraName.any { it.code > 127 })
    }
  }

  @Test
  fun culturalWisdomTopicsAndViewModelDefaultsAreValid() {
    assertEquals(5, CulturalWisdomTopic.entries.size)
    CulturalWisdomTopic.entries.forEach { topic ->
      assertTrue(topic.label.isNotBlank())
      assertTrue(topic.focusPrompt.isNotBlank())
    }

    val viewModel = AiStudioViewModel()
    assertEquals(AiQueryMode.CULTURAL_WISDOM, viewModel.queryMode.value)
    assertEquals(CulturalWisdomTopic.ALL, viewModel.wisdomTopic.value)
    assertEquals(AiTextUiState.Idle, viewModel.aiTextState.value)
    assertTrue(viewModel.wisdomHistory.value.isEmpty())

    viewModel.setWisdomTopic(CulturalWisdomTopic.PANCHANG)
    assertEquals(CulturalWisdomTopic.PANCHANG, viewModel.wisdomTopic.value)

    viewModel.setQueryMode(AiQueryMode.DEEP_THINKING)
    assertEquals(AiQueryMode.DEEP_THINKING, viewModel.queryMode.value)

    viewModel.setQueryInput("Why is Ekadashi observed?")
    assertEquals("Why is Ekadashi observed?", viewModel.queryInput.value)

    viewModel.clearWisdomHistory()
    assertTrue(viewModel.wisdomHistory.value.isEmpty())
  }

  @Test
  fun festivalGreetingCatalogAndCardStudioStateWorkAcrossLanguages() {
    val sampleHoliday = HolidayDatabase.filterHolidays(2026, IndianState.ALL_INDIA, null, "", "en").first()
    val cardFestival = GreetingCardFestival.fromHoliday(sampleHoliday)
    IndianLanguageRegistry.allLanguages.forEach { lang ->
      val title = cardFestival.displayTitle(lang.code)
      val wish = FestivalGreetingCatalog.defaultWishFor(title, lang, "Aarav")
      assertTrue(title.isNotBlank())
      assertTrue(wish.isNotBlank())
      assertTrue(wish.contains("Aarav"))
    }

    val odiaFestival = GreetingCardFestival.fromOdiaFestival(
      OdiaCalendarCatalog.filterFestivals(2026, null, null, "").first()
    )
    assertTrue(odiaFestival.displayTitle("or").isNotBlank())

    val viewModel = AiStudioViewModel()
    assertEquals(ImageQualityTier.FAST_GENERAL, viewModel.qualityTier.value)

    val hindi = IndianLanguageRegistry.byCode("hi")
    val tamil = IndianLanguageRegistry.byCode("ta")
    viewModel.selectFestivalForCard(cardFestival, hindi)
    assertEquals(cardFestival.id, viewModel.selectedCardFestival.value?.id)
    assertEquals(cardFestival.displayTitle("hi"), viewModel.greetingTitleText.value)
    assertTrue(viewModel.artPrompt.value.contains(cardFestival.defaultName))

    viewModel.syncCardLanguage(tamil, cardFestival)
    assertEquals(cardFestival.displayTitle("ta"), viewModel.greetingTitleText.value)

    viewModel.setCardOverlayTheme(CardOverlayTheme.FROSTED_GLASS)
    assertEquals(CardOverlayTheme.FROSTED_GLASS, viewModel.cardOverlayTheme.value)
    viewModel.setGreetingMessageText("Custom Regional Wish")
    assertEquals("Custom Regional Wish", viewModel.greetingMessageText.value)
  }

  @Test
  fun panchangWidgetSnapshotFormatsTithiNakshatraAndFestivals() {
    val codes = listOf("en", "hi", "or", "ta", "bn", "ur")
    codes.forEach { code ->
      val snapshot = PanchangWidgetData.buildSnapshotFor(
        year = 2026,
        monthOneBased = 1,
        day = 14,
        dayOfWeekIndex = 3,
        languageCode = code,
        stateCode = IndianState.ODISHA.code,
        useNativeNumerals = true
      )
      assertEquals("2026-01-14", snapshot.dateIso)
      assertTrue(snapshot.title.isNotBlank())
      assertTrue(snapshot.masaLabel.isNotBlank())
      assertTrue(snapshot.tithiLabel.isNotBlank())
      assertTrue(snapshot.tithiValue.isNotBlank())
      assertTrue(snapshot.nakshatraLabel.isNotBlank())
      assertTrue(snapshot.nakshatraValue.isNotBlank())
      assertTrue(snapshot.sunTimesLine.isNotBlank())
      assertTrue(snapshot.yogaKaranaLine.isNotBlank())
      assertFalse(snapshot.todayFestivalLine.isNullOrBlank())
    }
  }

  @Test
  fun panjikaMenuCatalogCoversAllLanguagesSearchAndResolution() {
    val allLangs = IndianLanguageRegistry.allLanguages
    assertEquals(23, allLangs.size)

    val ordered = RegionalPanjikaCatalog.allProfilesOrdered(allLangs)
    assertEquals(23, ordered.size)

    ordered.forEach { (lang, profile) ->
      assertTrue("Missing Panjikas for ${lang.code}", profile.almanacs.isNotEmpty())
      val uniqueIds = profile.almanacs.map { it.id }.toSet()
      assertEquals("Duplicate Panjika IDs in ${lang.code}", profile.almanacs.size, uniqueIds.size)
      profile.almanacs.forEach { edition ->
        assertTrue(edition.id.isNotBlank())
        assertTrue(edition.name.isNotBlank())
        assertTrue(edition.nativeName.isNotBlank())
        assertTrue(edition.origin.isNotBlank())
        assertTrue(edition.calculationTradition.isNotBlank())
        assertEquals(edition.id, RegionalPanjikaCatalog.resolveAlmanac(lang.code, edition.id).id)
        assertEquals(edition.id, RegionalPanjikaCatalog.resolveAlmanac(lang.code, edition.name).id)
      }
    }

    val odiaProfile = RegionalPanjikaCatalog.forLanguage("or")
    assertEquals(8, odiaProfile.almanacs.size)
    assertEquals(
      OdiaPanjikaEdition.entries.map { it.id }.toSet(),
      odiaProfile.almanacs.map { it.id }.toSet()
    )

    assertEquals("bn", RegionalPanjikaCatalog.searchProfiles("Bishuddha", allLangs).single().first.code)
    val kalnirnayMatches = RegionalPanjikaCatalog.searchProfiles("Kalnirnay", allLangs).map { it.first.code }
    assertTrue("mr" in kalnirnayMatches && "kok" in kalnirnayMatches)
    assertEquals("mr", RegionalPanjikaCatalog.searchProfiles("Date Panchang", allLangs).single().first.code)
    assertEquals("pa", RegionalPanjikaCatalog.searchProfiles("Nanakshahi", allLangs).single().first.code)
    val ruetMatches = RegionalPanjikaCatalog.searchProfiles("Ruet-e-Hilal", allLangs).map { it.first.code }
    assertTrue("ur" in ruetMatches && "ks" in ruetMatches)
    assertEquals("ur", RegionalPanjikaCatalog.searchProfiles("Markazi Ruet-e-Hilal", allLangs).single().first.code)
    assertEquals(
      RegionalPanjikaCatalog.defaultAlmanacFor("hi").id,
      RegionalPanjikaCatalog.resolveAlmanac("hi", "nonexistent").id
    )
  }

  @Test
  fun calendarEventDefaultsAndRemindersWork() {
    val defaultEvt = CalendarEvent()
    assertFalse(defaultEvt.reminderEnabled)
    assertEquals(0, defaultEvt.reminderLeadDays)
    assertEquals(EventCategory.PERSONAL, defaultEvt.parsedCategory())

    val customEvt = CalendarEvent(
      id = "evt_1",
      userId = "user_1",
      title = "Diwali Puja",
      dateIso = "2026-11-08",
      category = EventCategory.VRAT.name,
      reminderEnabled = true,
      reminderLeadDays = 3
    )
    assertTrue(customEvt.reminderEnabled)
    assertEquals(3, customEvt.reminderLeadDays)
    assertEquals(EventCategory.VRAT, customEvt.parsedCategory())
  }

  @Test
  fun ultraHd4kDefaultsAndScalingWork() {
    val aiVm = AiStudioViewModel()
    assertEquals(ImageResolutionOption.SIZE_4K, aiVm.resolution.value)

    aiVm.syncUltraHd4kDefault(false)
    assertEquals(ImageResolutionOption.SIZE_1K, aiVm.resolution.value)

    aiVm.syncUltraHd4kDefault(true)
    assertEquals(ImageResolutionOption.SIZE_4K, aiVm.resolution.value)

    aiVm.setResolution(ImageResolutionOption.SIZE_2K)
    aiVm.syncUltraHd4kDefault(true)
    assertEquals(ImageResolutionOption.SIZE_2K, aiVm.resolution.value)

    val defaultCfg = UltraHd4kConfig()
    assertTrue(defaultCfg.enabled)
    assertEquals(FilterQuality.High, defaultCfg.filterQuality)
    assertEquals("4K UHD", defaultCfg.badgeLabel)

    val wideCfg = UltraHd4kConfig(enabled = true, is4kViewport = true, isExpandedScreen = true)
    assertEquals(1560, wideCfg.maxContentWidth.value.toInt())

    val (w16x9, h16x9) = GreetingCardBitmapRenderer.compute4kTargetDimensions(1024, 576)
    assertEquals(3840, w16x9)
    assertEquals(2160, h16x9)
    assertEquals("3840×2160 (4K UHD)", GreetingCardBitmapRenderer.resolutionBadgeForDimensions(w16x9, h16x9))

    val (wPortrait, hPortrait) = GreetingCardBitmapRenderer.compute4kTargetDimensions(768, 1024)
    assertEquals(2880, wPortrait)
    assertEquals(3840, hPortrait)
  }

  @Test
  fun aiDailyPanchangStatesAndDetailsWork() {
    val details = AiDailyPanchangDetails(
      dateIso = "2026-12-06",
      languageCode = "hi",
      stateName = "Uttar Pradesh",
      locationLabel = "Varanasi, Uttar Pradesh",
      almanacName = "Drik Siddhanta",
      tithi = "द्वादशी",
      paksha = "कृष्ण पक्ष",
      nakshatra = "स्वाती",
      yoga = "शोभन",
      karana = "कौलव",
      hinduMasa = "मार्गशीर्ष",
      sunriseTime = "06:34 AM",
      sunsetTime = "05:19 PM",
      abhijitMuhurat = "11:46 AM – 12:28 PM",
      rahuKaal = "04:01 PM – 05:19 PM",
      aiInsight = "शुभ कार्यों के लिए अभिजीत मुहूर्त उत्तम है।",
      fetchedEpochMs = 123456L
    )

    val idle: AiDailyPanchangUiState = AiDailyPanchangUiState.Idle
    val loading: AiDailyPanchangUiState = AiDailyPanchangUiState.Loading
    val success: AiDailyPanchangUiState = AiDailyPanchangUiState.Success(details)
    val error: AiDailyPanchangUiState = AiDailyPanchangUiState.Error("Network error")

    assertTrue(idle is AiDailyPanchangUiState.Idle)
    assertTrue(loading is AiDailyPanchangUiState.Loading)
    assertEquals("द्वादशी", (success as AiDailyPanchangUiState.Success).details.tithi)
    assertEquals("स्वाती", success.details.nakshatra)
    assertEquals("शोभन", success.details.yoga)
    assertEquals("कौलव", success.details.karana)
    assertEquals("Network error", (error as AiDailyPanchangUiState.Error).message)

    val sampleJson = """
      {
        "tithi": "Shukla Ekadashi till 08:42 PM",
        "paksha": "Shukla Paksha",
        "nakshatra": "Ashwini till 06:15 PM",
        "yoga": "Siddha Yoga",
        "karana": "Vanija Karana",
        "hinduMasa": "Margashirsha",
        "sunriseTime": "06:41 AM",
        "sunsetTime": "05:32 PM",
        "abhijitMuhurat": "11:45 AM - 12:29 PM",
        "rahuKaal": "04:10 PM - 05:32 PM",
        "aiInsight": "Favorable day for spiritual reflection and Ekadashi fasting."
      }
    """.trimIndent()

    val parsed = BharatAiService.parseDailyPanchangJson(
      jsonText = sampleJson,
      dateIso = "2026-12-06",
      languageCode = "en",
      stateName = "Odisha",
      locationLabel = "Puri, Odisha",
      almanacName = "Kohinoor Panjika",
      fetchedEpochMs = 999L
    )
    assertEquals("Shukla Ekadashi till 08:42 PM", parsed.tithi)
    assertEquals("Ashwini till 06:15 PM", parsed.nakshatra)
    assertEquals("Siddha Yoga", parsed.yoga)
    assertEquals("Vanija Karana", parsed.karana)
    assertEquals("Margashirsha", parsed.hinduMasa)

    assertThrows(IllegalStateException::class.java) {
      BharatAiService.parseDailyPanchangJson(
        jsonText = "   ",
        dateIso = "2026-12-06",
        languageCode = "en",
        stateName = "All India",
        locationLabel = "All India",
        almanacName = "Drik Panchang"
      )
    }
  }

  @Test
  fun panchangSuiteAllFeaturesAndAutoUpdatesWork() {
    val hindi = IndianLanguageRegistry.byCode("hi")
    val odia = IndianLanguageRegistry.byCode("or")

    // 1. Shubh Muhurat & Auspicious Date Finder
    MuhuratCeremony.entries.forEach { ceremony ->
      val windows = PanchangSuiteEngine.findUpcomingShubhMuhurats(
        startYear = 2026,
        startMonth = 12,
        startDay = 6,
        ceremony = ceremony,
        language = hindi,
        state = IndianState.UTTAR_PRADESH,
        almanacName = "काशी विश्वनाथ पंचांग"
      )
      assertTrue("Expected Shubh Muhurats for ${ceremony.id}", windows.isNotEmpty())
      assertTrue(windows.first().auspiciousWindowIst.isNotBlank())
      assertTrue(windows.first().regionalAlmanacNote.contains("काशी विश्वनाथ पंचांग"))
    }

    // 2. Choghadiya, Hora & Gowri Panchangam Timeline (8 day + 8 night = 16 slots)
    val slots = PanchangSuiteEngine.computeChoghadiyaTimeline(
      year = 2026,
      monthOneBased = 12,
      day = 6,
      currentMinutesOfDay = 10 * 60 + 30
    )
    assertEquals(16, slots.size)
    assertEquals(8, slots.count { it.isDaytime })
    assertEquals(8, slots.count { !it.isDaytime })
    assertEquals(1, slots.count { it.isCurrentActive })
    assertTrue(slots.first { it.isCurrentActive }.horaPlanet.isNotBlank())
    assertTrue(slots.first { it.isCurrentActive }.gowriName.isNotBlank())

    // 3. Ekadashi, Purnima, Amavasya & Sankranti Vrat Tracker
    val vrats = PanchangSuiteEngine.computeVratObservancesForMonth(
      year = 2026,
      monthOneBased = 12,
      language = odia,
      state = IndianState.ODISHA
    )
    assertTrue(vrats.isNotEmpty())
    assertTrue(vrats.all { it.paranaWindowIst.isNotBlank() && it.vratKathaSummary.isNotBlank() })

    // 4. Festival Rituals, Puja Vidhi & Samagri Checklist
    val guide = PanchangSuiteEngine.buildRitualGuideForFestival(
      festivalId = "diwali_2026",
      festivalTitle = "दीपावली",
      dateIso = "2026-11-08",
      language = hindi,
      state = IndianState.UTTAR_PRADESH,
      almanacName = "निर्णय सागर पंचांग"
    )
    assertEquals(7, guide.samagriList.size)
    assertEquals(5, guide.stepByStepVidhi.size)
    assertTrue(guide.sankalpMantra.contains("दीपावली"))

    // 5. Kundali Rashi & Janma Nakshatra Compatibility
    val compatibility = PanchangSuiteEngine.computeKundaliCompatibility(
      year = 2026,
      monthOneBased = 12,
      day = 6,
      userRashi = VedicRashi.SIMHA,
      userNakshatraIndex = 9,
      language = hindi,
      state = IndianState.ALL_INDIA
    )
    assertEquals(VedicRashi.SIMHA, compatibility.userRashi)
    assertTrue(compatibility.taraBalaNumber in 1..9)
    assertTrue(compatibility.chandraBalaHouse in 1..12)
    assertTrue(compatibility.overallCompatibilityScore in 50..100)
    assertTrue(compatibility.dailyGuidance.isNotBlank())

    // 6. Audio Panchang Briefing text builder
    val panchang = PanchangEngine.computeForDate(2026, 12, 6, hindi, IndianState.ALL_INDIA)
    val briefing = PanchangSuiteEngine.buildAudioPanchangBriefingText(
      panchang = panchang,
      language = hindi,
      almanacName = "द्रिक पंचांग",
      aiInsight = "शुभ दिन"
    )
    assertTrue(briefing.contains(panchang.tithiName))
    assertTrue(briefing.contains("शुभ दिन"))

    // 7. 4K Monthly Wall Calendar & Panjika Export constants
    assertEquals(3840, WallCalendar4kExporter.WALL_WIDTH_4K)
    assertEquals(2160, WallCalendar4kExporter.WALL_HEIGHT_4K)
    assertEquals("png", WallCalendarExportFormat.PNG_4K.extension)
    assertEquals("pdf", WallCalendarExportFormat.PDF_PRINT.extension)
  }

  @Test
  fun dynamicLanguageSwitchUpdatesAllUiStringsFor23Languages() {
    val expectedCodes = setOf(
      "en", "hi", "bn", "te", "mr", "ta", "ur", "gu", "kn", "ml", "or", "pa",
      "as", "mai", "sat", "ks", "ne", "sd", "kok", "doi", "mni", "brx", "sa"
    )
    val registeredCodes = IndianLanguageRegistry.allLanguages.map { it.code }.toSet()
    assertEquals(23, registeredCodes.size)
    assertEquals(expectedCodes, registeredCodes)

    val englishBundle = LocalizationFramework.stringsFor("en")
    expectedCodes.forEach { code ->
      val lang = IndianLanguageRegistry.byCode(code)
      val bundle = LocalizationFramework.stringsFor(code)
      assertEquals(code, lang.code)
      assertTrue("Missing appTitle for $code", bundle.appTitle.isNotBlank())
      assertTrue("Missing navCalendar for $code", bundle.navCalendar.isNotBlank())
      assertTrue("Missing panchangTitle for $code", bundle.panchangTitle.isNotBlank())
      assertTrue("Missing switchLanguageLabel for $code", bundle.switchLanguageLabel.isNotBlank())
      if (code != "en") {
        assertNotEquals("Expected localized bundle for $code", englishBundle, bundle)
      }
    }
  }

  @Test
  fun googleSearchGroundingExtractsReliableFestivalDatesAndSources() {
    val src1 = com.example.data.ai.GroundingSource(
      title = "Drik Panchang - Diwali 2026 Lakshmi Puja Muhurat",
      url = "https://www.drikpanchang.com/festivals/diwali/diwali-date-time.html?year=2026"
    )
    val src2Duplicate = com.example.data.ai.GroundingSource(
      title = "Duplicate Drik Panchang Link",
      url = "https://www.drikpanchang.com/festivals/diwali/diwali-date-time.html?year=2026"
    )
    val src3Gov = com.example.data.ai.GroundingSource(
      title = "",
      url = "https://india.gov.in/calendar/holidays-2026"
    )

    assertEquals("drikpanchang.com", src1.domain)
    assertEquals("india.gov.in", src3Gov.domain)

    val merged = BharatAiService.mergeGroundingSources(
      existing = listOf(src1),
      incoming = listOf(src2Duplicate, src3Gov)
    )
    assertEquals(2, merged.size)
    assertEquals("Drik Panchang - Diwali 2026 Lakshmi Puja Muhurat", merged[0].title)
    assertEquals("india.gov.in", merged[1].title)

    val rawGroundedText = """
      [VERIFIED_DATES_AND_TIMINGS]
      Diwali (Lakshmi Puja) in 2026 is observed on Sunday, November 8, 2026 (Kartik Amavasya).
      Pradosha Kaal Lakshmi Puja Muhurat: 05:32 PM to 08:11 PM IST.
      [CULTURAL_SIGNIFICANCE]
      Diwali celebrates the triumph of light over darkness, Lord Rama's return to Ayodhya, and the worship of Goddess Lakshmi for prosperity and wisdom.
    """.trimIndent()

    val verification = BharatAiService.buildGroundedFestivalVerification(
      festivalId = "diwali_2026",
      festivalTitle = "दीपावली (Diwali)",
      year = 2026,
      stateName = "Uttar Pradesh",
      languageCode = "hi",
      rawGroundedText = rawGroundedText,
      sources = listOf(src1, src2Duplicate, src3Gov),
      searchQueries = listOf("Diwali 2026 date IST Muhurat", "Diwali 2026 date IST Muhurat", "Uttar Pradesh gazetted holiday Diwali 2026")
    )

    assertEquals("diwali_2026", verification.festivalId)
    assertEquals(2026, verification.year)
    assertTrue(verification.verifiedDatesAndTimings.contains("November 8, 2026"))
    assertTrue(verification.verifiedDatesAndTimings.contains("05:32 PM"))
    assertTrue(verification.culturalSignificance.contains("Goddess Lakshmi"))
    assertEquals(2, verification.sources.size)
    assertEquals(2, verification.searchQueries.size)
  }

  @Test
  fun festivalShareExporterBuildsValidIcsInviteAndSocialCaption() {
    val hindi = IndianLanguageRegistry.byCode("hi")
    val holidays = HolidayDatabase.filterHolidays(2026, IndianState.UTTAR_PRADESH, null, "", "hi")
    val diwali = holidays.first { it.id.contains("diwali") }

    val payload = com.example.ui.FestivalSharePayload.fromHolidayRecord(
      holiday = diwali,
      language = hindi,
      useNativeNumerals = true,
      state = IndianState.UTTAR_PRADESH,
      almanacName = "काशी विश्वनाथ पंचांग"
    )

    assertEquals(diwali.id, payload.id)
    assertEquals("2026-11-08", payload.dateIso)
    assertTrue(payload.localizedTitle.isNotBlank())
    assertTrue(payload.tithiAndPaksha.isNotBlank())
    assertTrue(payload.nakshatraAndYoga.contains("Nakshatra:"))

    val customWish = "आपको और आपके परिवार को दीपावली की हार्दिक शुभकामनाएँ!"
    val icsContent = com.example.ui.FestivalShareExporter.buildIcsCalendarInvite(
      payload = payload,
      customGreetingWish = customWish,
      senderName = "Aarav Sharma",
      reminderHoursBefore = 24
    )

    assertTrue(icsContent.startsWith("BEGIN:VCALENDAR\r\n"))
    assertTrue(icsContent.contains("VERSION:2.0\r\n"))
    assertTrue(icsContent.contains("BEGIN:VEVENT\r\n"))
    assertTrue(icsContent.contains("DTSTART;VALUE=DATE:20261108\r\n"))
    assertTrue(icsContent.contains("DTEND;VALUE=DATE:20261109\r\n"))
    assertTrue(icsContent.contains("SUMMARY:${com.example.ui.FestivalShareExporter.escapeIcsText(payload.localizedTitle)}"))
    assertTrue(icsContent.contains("BEGIN:VALARM\r\n"))
    assertTrue(icsContent.contains("TRIGGER:-PT24H\r\n"))
    assertTrue(icsContent.trimEnd().endsWith("END:VCALENDAR"))

    val socialCaption = com.example.ui.FestivalShareExporter.buildSocialShareCaption(
      payload = payload,
      customGreetingWish = customWish,
      senderName = "Aarav Sharma",
      includePanchang = true
    )

    assertTrue(socialCaption.contains(payload.localizedTitle))
    assertTrue(socialCaption.contains(customWish))
    assertTrue(socialCaption.contains("Aarav Sharma"))
    assertTrue(socialCaption.contains(payload.tithiAndPaksha))
  }

  @Test
  fun dailyPanchangNotificationContentAndSchedulerDelayAreAccurate() {
    val hindi = IndianLanguageRegistry.byCode("hi")
    val panchang = PanchangEngine.computeForDate(
      year = 2026,
      monthOneBased = 11,
      day = 8,
      language = hindi,
      state = IndianState.UTTAR_PRADESH
    )
    val todayFestivals = HolidayDatabase.holidaysForDate(2026, 11, 8, IndianState.UTTAR_PRADESH)

    val content = com.example.notifications.FestivalNotificationHelper.formatDailyPanchangNotificationContent(
      year = 2026,
      monthOneBased = 11,
      day = 8,
      panchang = panchang,
      languageCode = "hi",
      useNativeNumerals = true,
      almanacName = "काशी विश्वनाथ पंचांग",
      todayFestivals = todayFestivals
    )

    assertEquals("2026-11-08", content.dateIso)
    assertTrue(content.title.contains(panchang.hinduMasaName))
    assertTrue(content.summaryLine.contains(panchang.tithiName))
    assertTrue(content.summaryLine.contains(panchang.nakshatraName))
    assertTrue(content.bigTextBody.contains(panchang.tithiName))
    assertTrue(content.bigTextBody.contains(panchang.nakshatraName))
    assertTrue(content.bigTextBody.contains(panchang.yogaName))
    assertTrue(content.bigTextBody.contains(panchang.karanaName))
    assertTrue(content.bigTextBody.contains(panchang.abhijitMuhurat))
    assertTrue(content.bigTextBody.contains("काशी विश्वनाथ पंचांग"))

    assertEquals(
      "6:00 AM",
      com.example.notifications.DailyPanchangNotificationScheduler.formatScheduleHourLabel(6)
    )
    assertEquals(
      "8:00 AM",
      com.example.notifications.DailyPanchangNotificationScheduler.formatScheduleHourLabel(8)
    )

    val morning5Am = java.util.Calendar.getInstance().apply {
      set(2026, java.util.Calendar.DECEMBER, 6, 5, 0, 0)
      set(java.util.Calendar.MILLISECOND, 0)
    }
    val delayTo6Am = com.example.notifications.DailyPanchangNotificationScheduler.computeInitialDelayMillis(
      now = morning5Am,
      targetHourOfDay = 6,
      targetMinute = 0
    )
    assertEquals(3_600_000L, delayTo6Am)

    val evening7Pm = java.util.Calendar.getInstance().apply {
      set(2026, java.util.Calendar.DECEMBER, 6, 19, 0, 0)
      set(java.util.Calendar.MILLISECOND, 0)
    }
    val delayToNextMorning6Am = com.example.notifications.DailyPanchangNotificationScheduler.computeInitialDelayMillis(
      now = evening7Pm,
      targetHourOfDay = 6,
      targetMinute = 0
    )
    assertEquals(11L * 3_600_000L, delayToNextMorning6Am)
  }

  @Test
  fun lunarD3ScaleEngineMapsMoonPhaseAcrossLunarMonthCalendarDates() {
    val scale = com.example.data.panchang.LunarD3ScaleEngine.D3LinearScale(
      domainMin = 1.0,
      domainMax = 31.0,
      rangeMin = 0f,
      rangeMax = 600f
    )
    assertEquals(0f, scale.scale(1.0), 0.01f)
    assertEquals(300f, scale.scale(16.0), 0.01f)
    assertEquals(600f, scale.scale(31.0), 0.01f)
    assertEquals(16.0, scale.invert(300f), 0.01)

    assertEquals(0.0, com.example.data.panchang.LunarD3ScaleEngine.illuminationFractionFromElongation(0.0), 0.001)
    assertEquals(0.5, com.example.data.panchang.LunarD3ScaleEngine.illuminationFractionFromElongation(90.0), 0.001)
    assertEquals(1.0, com.example.data.panchang.LunarD3ScaleEngine.illuminationFractionFromElongation(180.0), 0.001)
    assertEquals(0.5, com.example.data.panchang.LunarD3ScaleEngine.illuminationFractionFromElongation(270.0), 0.001)

    val hindi = IndianLanguageRegistry.byCode("hi")
    val series = com.example.data.panchang.LunarD3ScaleEngine.buildLunarMonthSeries(
      year = 2026,
      monthOneBased = 12,
      selectedDayOfMonth = 6,
      language = hindi,
      state = IndianState.ALL_INDIA
    )

    assertEquals(31, series.daysInMonth)
    assertEquals(31, series.nodes.size)
    assertEquals(6, series.selectedNode.dayOfMonth)
    assertEquals("2026-12-06", series.selectedNode.dateIso)
    assertTrue(series.selectedNode.illuminationPercent in 0..100)
    assertTrue(series.selectedNode.tithiName.isNotBlank())
    assertTrue(series.milestones.isNotEmpty())
    assertTrue(series.milestones.any { it.milestoneType == com.example.data.panchang.LunarMilestoneType.PURNIMA })
    assertTrue(series.milestones.any { it.milestoneType == com.example.data.panchang.LunarMilestoneType.AMAVASYA })
    assertTrue(series.svgCurvePathD.startsWith("M "))
    assertTrue(series.svgAreaPathD.endsWith(" Z"))
    assertTrue(series.svgMoonTerminatorPathD.startsWith("M "))

    val (daysToPurnima, daysToAmavasya) =
      com.example.data.panchang.LunarD3ScaleEngine.estimateDaysToNextPurnimaAndAmavasya(90.0)
    assertTrue(daysToPurnima in 7..8)
    assertTrue(daysToAmavasya in 22..23)
  }

  @Test
  fun odiaWallSheetEngineBuildsTraditionalSevenRowMatrixForDecember2026() {
    val sheet = com.example.ui.OdiaWallSheetEngine.buildMonthlyWallSheet(
      year = 2026,
      monthOneBased = 12,
      edition = OdiaPanjikaEdition.RADHARAMAN
    )

    assertEquals(2026, sheet.year)
    assertEquals(12, sheet.monthOneBased)
    assertEquals("ରାଧାରମଣ ସଂକ୍ଷିପ୍ତ ବିରଜା ପଞ୍ଜିକା ଓ ରାଶିଫଳ", sheet.mastheadOdiaTitle)
    assertEquals("ଡିସେମ୍ବର", sheet.odiaMonthName)
    assertEquals("DECEMBER", sheet.englishMonthUpper)
    assertEquals("୨୦୨୬", sheet.odiaYearNumeral)
    assertEquals(7, sheet.weekdayRows.size)
    assertEquals(31, sheet.allCells.size)

    // Verify Sun..Sat horizontal row structure matching December 2026 sample:
    // Dec 1, 2026 is Tuesday (row index 2), Sundays are Dec 6, 13, 20, 27 (row index 0)
    val sundayRow = sheet.weekdayRows[0]
    assertTrue(sundayRow.isSunday)
    assertEquals("ରବି", sundayRow.odiaLabel)
    assertEquals(listOf(6, 13, 20, 27), sundayRow.weekCells.mapNotNull { it?.dayOfMonth })
    assertTrue(sundayRow.weekCells.filterNotNull().all { it.isHolidayHighlight })

    val tuesdayRow = sheet.weekdayRows[2]
    assertEquals("ମଙ୍ଗଳ", tuesdayRow.odiaLabel)
    assertEquals(1, tuesdayRow.weekCells.first()?.dayOfMonth)
    assertEquals("୧", tuesdayRow.weekCells.first()?.odiaDayNumeral)

    // Dec 25 (Christmas) highlighted as holiday
    assertTrue(sheet.allCells[24].isHolidayHighlight)
    assertTrue(sheet.parbaparbaniEntries.isNotEmpty())
  }

  @Test
  fun lunarAnniversaryAndVedicKundaliEnginesComputeAccurately() {
    val odia = IndianLanguageRegistry.byCode("or")

    // 1. Lunar Anniversary Resolver (Janma-Tithi / Shraddha)
    val record = com.example.data.panchang.LunarAnniversaryRecord(
      id = "test_1",
      title = "Baba Barshika Shraddha",
      personName = "Pitru",
      type = com.example.data.panchang.LunarAnniversaryType.SHRADDHA_BARSHIKA,
      masaIndex = 7, // Kartika
      isShukla = true,
      tithiNumber = 15 // Purnima
    )
    val resolved = com.example.data.panchang.LunarAnniversaryEngine.resolveUpcoming(
      record = record,
      fromYear = 2026,
      fromMonth = 12,
      fromDay = 7,
      language = odia,
      state = IndianState.ODISHA
    )
    assertTrue(resolved.nextDateIso.matches(Regex("^\\d{4}-\\d{2}-\\d{2}$")))
    assertTrue(resolved.daysUntil in 0..405)
    assertTrue(resolved.masaLabel.isNotBlank())
    assertTrue(resolved.tithiLabel.isNotBlank())

    // 2. Vedic Kundali Birth Chart & 36-Point Ashtakoota Match
    val chart = com.example.data.panchang.VedicKundaliEngine.computeBirthChart(
      personName = "Aarav",
      year = 1995,
      monthOneBased = 8,
      day = 15,
      hour24 = 9,
      minute = 30,
      city = com.example.data.panchang.VedicKundaliEngine.CITY_PRESETS.first(),
      language = odia
    )
    assertEquals(9, chart.planets.size)
    assertTrue(chart.lagnaRashiIndex in 0..11)
    assertTrue(chart.moonNakshatraIndex in 0..26)
    assertTrue(chart.moonPada in 1..4)
    assertTrue(chart.planets.all { it.houseFromLagna in 1..12 && it.siderealLongitude in 0.0..360.0 })

    val match = com.example.data.panchang.VedicKundaliEngine.computeAshtakootaMatch(
      brideRashiIndex = 3,
      brideNakshatraIndex = 7,
      groomRashiIndex = 0,
      groomNakshatraIndex = 0,
      language = odia
    )
    assertEquals(8, match.factors.size)
    assertEquals(36.0, match.maxScore, 0.001)
    assertTrue(match.totalScore in 0.0..36.0)
    assertTrue(match.verdict.isNotBlank())
  }

  @Test
  fun sankalpGrahanGocharAndPanjikaComparisonEnginesWork() {
    val hindi = IndianLanguageRegistry.byCode("hi")
    val panchang = PanchangEngine.computeForDate(2026, 12, 7, hindi, IndianState.ODISHA)

    // 3. Dynamic Daily Sankalp, Vrat Katha & Mantra Presets
    val sankalp = com.example.data.panchang.SankalpAndJapamalaEngine.buildDailySankalp(
      year = 2026,
      monthOneBased = 12,
      day = 7,
      panchang = panchang,
      profile = com.example.data.panchang.SankalpProfile(
        devoteeName = "Nihar",
        gotra = "Bharadwaja",
        ishtaDevata = "Shree Jagannath"
      ),
      language = hindi
    )
    assertTrue(sankalp.sanskritSankalp.contains("Bharadwaja"))
    assertTrue(sankalp.sanskritSankalp.contains("Nihar"))
    assertTrue(sankalp.sanskritSankalp.contains("Shree Jagannath"))
    assertTrue(com.example.data.panchang.SankalpAndJapamalaEngine.MANTRA_PRESETS.size >= 6)
    assertTrue(com.example.data.panchang.SankalpAndJapamalaEngine.VRAT_KATHAS.size >= 5)

    // 4. Grahan (Eclipse) & Gochar (Planetary Transit) Tracker
    val grahanList = com.example.data.panchang.GrahanGocharEngine.evaluateLiveGrahanStatuses()
    assertTrue(grahanList.size >= 6)
    assertTrue(grahanList.any { it.event.isVisibleInIndia })
    val transits = com.example.data.panchang.GrahanGocharEngine.evaluatePlanetaryTransits("2026-12-07")
    assertTrue(transits.size >= 5)
    assertTrue(transits.any { it.statusBadge.startsWith("Active Now") })

    // 5. Side-by-Side Panjika Comparison (8 Odia Editions & Regional Traditions)
    val odiaReport = com.example.data.panchang.PanjikaComparisonEngine.compareForDate(
      year = 2026,
      monthOneBased = 12,
      day = 7,
      mode = com.example.data.panchang.PanjikaComparisonMode.ODIA_EDITIONS,
      displayLanguage = hindi
    )
    assertEquals(8, odiaReport.rows.size)
    assertTrue(odiaReport.differenceSummary.isNotBlank())

    val regionalReport = com.example.data.panchang.PanjikaComparisonEngine.compareForDate(
      year = 2026,
      monthOneBased = 12,
      day = 7,
      mode = com.example.data.panchang.PanjikaComparisonMode.REGIONAL_TRADITIONS,
      displayLanguage = hindi
    )
    assertEquals(7, regionalReport.rows.size)
    assertTrue(regionalReport.explanationTip.isNotBlank())
  }

  @Test
  fun aiTransientErrorClassifierHandlesUnknownAndNonTransientProperly() {
    assertTrue(
      com.example.data.panchang.classifyTransientAiError(
        java.io.IOException("Unexpected end of stream")
      )
    )
    assertTrue(
      com.example.data.panchang.classifyTransientAiError(
        RuntimeException("503 Service Unavailable")
      )
    )
    assertTrue(
      com.example.data.panchang.classifyTransientAiError(
        RuntimeException("Something unexpected happened.")
      )
    )
    assertFalse(
      com.example.data.panchang.classifyTransientAiError(
        RuntimeException("HTTP 403 Forbidden: Firebase App Check token is invalid")
      )
    )
    assertFalse(
      com.example.data.panchang.classifyTransientAiError(
        RuntimeException("HTTP 400 Invalid argument: thinkingLevel MINIMAL unsupported")
      )
    )
  }

  @Test
  fun namakaranTempleNitiNumerologyVastuRecipesAndLongWeekendsWork() {
    val odia = IndianLanguageRegistry.byCode("or")

    // 1. Namakaran Baby Name Finder (27 x 4 = 108 syllables)
    assertEquals(27, com.example.data.panchang.NamakaranBabyNameEngine.NAKSHATRA_PADA_SYLLABLES.size)
    assertTrue(com.example.data.panchang.NamakaranBabyNameEngine.NAKSHATRA_PADA_SYLLABLES.all { it.size == 4 })
    val birthNames = com.example.data.panchang.NamakaranBabyNameEngine.computeFromBirthDetails(
      year = 2026,
      monthOneBased = 12,
      day = 7,
      hour24 = 9,
      minute = 15,
      city = com.example.data.panchang.VedicKundaliEngine.CITY_PRESETS.first(),
      language = odia
    )
    assertTrue(birthNames.recommendedSyllable.isNotBlank())
    assertEquals(4, birthNames.allNakshatraSyllables.size)
    assertTrue(birthNames.nakshatraNames.isNotEmpty())

    // 2. Live Temple Niti & Aarti Schedule Tracker (Puri Srimandira + 6 major Dhams)
    val templeStatuses = com.example.data.panchang.TempleNitiScheduleEngine.computeLiveStatuses(istMinuteOfDay = 11 * 60)
    assertEquals(7, templeStatuses.size)
    val puri = templeStatuses.first { it.temple.id == "puri_srimandira" }
    assertNotNull(puri.activeSlot)
    assertTrue(puri.activeProgressFraction in 0f..1f)
    assertTrue(puri.minutesUntilNext > 0)

    // 3. Vedic Numerology (Anka Jyotish)
    val numReport = com.example.data.panchang.VedicNumerologyEngine.computeReport(
      birthYear = 1996,
      birthMonth = 8,
      birthDay = 15,
      targetYear = 2026,
      targetMonth = 12,
      selectedDay = 7
    )
    assertEquals(6, numReport.mulank) // 1 + 5 = 6
    assertTrue(numReport.bhagyank in 1..9)
    assertEquals(31, numReport.monthLuckyDays.size)
    assertTrue(numReport.monthLuckyDays.any { it.isPowerDay })

    // 4. Vastu & Daily Disha Shool Engine
    assertEquals(com.example.data.panchang.VastuDirection.NORTH, com.example.data.panchang.VastuDishaShoolEngine.directionForAzimuth(0f))
    assertEquals(com.example.data.panchang.VastuDirection.NORTH_EAST, com.example.data.panchang.VastuDishaShoolEngine.directionForAzimuth(45f))
    assertEquals(com.example.data.panchang.VastuDirection.EAST, com.example.data.panchang.VastuDishaShoolEngine.directionForAzimuth(90f))
    assertEquals(com.example.data.panchang.VastuDirection.SOUTH_WEST, com.example.data.panchang.VastuDishaShoolEngine.directionForAzimuth(225f))
    // 2026-12-07 is Monday -> East Disha Shool
    val mondayShool = com.example.data.panchang.VastuDishaShoolEngine.computeDishaShoolForDate(2026, 12, 7)
    assertEquals(com.example.data.panchang.VastuDirection.EAST, mondayShool.shoolDirection)
    assertTrue(mondayShool.traditionalRemedy.isNotBlank())

    // 5. Festival Prasad, Odia Pitha & Ekadashi Recipes
    val odiaRecipes = com.example.data.panchang.FestivalPrasadRecipeEngine.filterRecipes(
      category = com.example.data.panchang.PrasadRecipeCategory.ODIA_PITHA_BHOGA
    )
    assertTrue(odiaRecipes.size >= 4)
    val fastingRecipes = com.example.data.panchang.FestivalPrasadRecipeEngine.filterRecipes(
      category = com.example.data.panchang.PrasadRecipeCategory.ALL,
      fastingOnly = true
    )
    assertTrue(fastingRecipes.isNotEmpty())
    assertTrue(fastingRecipes.all { it.isSatvikFastingFriendly && it.ingredients.isNotEmpty() && it.steps.isNotEmpty() })

    // 6. India Long-Weekend & Smart Leave Planner
    val longWeekends = com.example.data.panchang.LongWeekendPlannerEngine.findLongWeekends(
      year = 2026,
      state = IndianState.ODISHA,
      languageCode = "en"
    )
    assertTrue(longWeekends.isNotEmpty())
    assertTrue(longWeekends.all { it.totalDaysOff >= 3 && it.festivalsIncluded.isNotEmpty() })
  }

  @Test
  fun vedicHoroscopeAllRashisAndPeriodsWork() {
    val odia = IndianLanguageRegistry.byCode("or")
    val rashis = com.example.data.panchang.VedicRashi.entries
    assertEquals(12, rashis.size)

    for (rashi in rashis) {
      for (period in com.example.data.panchang.HoroscopePeriod.entries) {
        val report = com.example.data.panchang.VedicHoroscopeEngine.computeHoroscope(
          rashi = rashi,
          period = period,
          year = 2026,
          monthOneBased = 12,
          day = 7,
          language = odia,
          state = IndianState.ODISHA
        )
        assertEquals(rashi, report.rashi)
        assertEquals(period, report.period)
        assertEquals("2026-12-07", report.dateIso)
        assertTrue("Overall score out of bounds for ${rashi.name}/${period.name}", report.overallScore in 45..98)
        assertEquals(4, report.domains.size)
        assertTrue(report.domains.all { it.score in 40..98 && it.title.isNotBlank() && it.guidance.isNotBlank() })
        assertTrue(report.chandraBalaHouse in 1..12)
        assertTrue(report.headline.isNotBlank())
        assertTrue(report.overview.isNotBlank())
        assertTrue(report.odiaRashiName.isNotBlank())
        assertTrue(report.vedicRemedy.isNotBlank())
        assertTrue(report.dailyMantra.isNotBlank())
        assertTrue(report.luckyColor.isNotBlank())
        assertTrue(report.luckyDirection.isNotBlank())
        assertTrue(report.activeGocharNote.isNotBlank())
        assertTrue(report.periodRangeLabel.isNotBlank())
      }
    }

    // Verify automatic rollover when advancing across midnight to the next day
    val today = com.example.data.panchang.VedicHoroscopeEngine.computeHoroscope(
      rashi = com.example.data.panchang.VedicRashi.MESHA,
      period = com.example.data.panchang.HoroscopePeriod.DAILY,
      year = 2026,
      monthOneBased = 12,
      day = 7,
      language = odia,
      state = IndianState.ODISHA
    )
    val nextDay = com.example.data.panchang.VedicHoroscopeEngine.computeHoroscope(
      rashi = com.example.data.panchang.VedicRashi.MESHA,
      period = com.example.data.panchang.HoroscopePeriod.DAILY,
      year = 2026,
      monthOneBased = 12,
      day = 8,
      language = odia,
      state = IndianState.ODISHA
    )
    assertEquals("2026-12-07", today.dateIso)
    assertEquals("2026-12-08", nextDay.dateIso)
    assertNotEquals(today.periodRangeLabel, nextDay.periodRangeLabel)
  }

  @Test
  fun adMobConfigurationAndCooldownRulesAreValid() {
    assertEquals(
      "ca-app-pub-4880243637225183~3879669593",
      com.example.ads.AdMobConfig.APP_ID
    )
    assertEquals(
      "google.com, pub-4880243637225183, DIRECT, f08c47fec0942fa0",
      com.example.ads.AdMobConfig.APP_ADS_TXT_LINE
    )

    // Verify all 6 production Ad Unit IDs resolve in Release mode
    assertEquals(
      "ca-app-pub-4880243637225183/1404328300",
      com.example.ads.AdMobConfig.resolveUnitId(com.example.ads.AdMobFormat.BANNER, isDebugBuild = false)
    )
    assertEquals(
      "ca-app-pub-4880243637225183/6314261247",
      com.example.ads.AdMobConfig.resolveUnitId(com.example.ads.AdMobFormat.INTERSTITIAL, isDebugBuild = false)
    )
    assertEquals(
      "ca-app-pub-4880243637225183/5152001620",
      com.example.ads.AdMobConfig.resolveUnitId(com.example.ads.AdMobFormat.REWARDED, isDebugBuild = false)
    )
    assertEquals(
      "ca-app-pub-4880243637225183/8067481561",
      com.example.ads.AdMobConfig.resolveUnitId(com.example.ads.AdMobFormat.REWARDED_INTERSTITIAL, isDebugBuild = false)
    )
    assertEquals(
      "ca-app-pub-4880243637225183/2890021557",
      com.example.ads.AdMobConfig.resolveUnitId(com.example.ads.AdMobFormat.NATIVE, isDebugBuild = false)
    )
    assertEquals(
      "ca-app-pub-4880243637225183/2086854582",
      com.example.ads.AdMobConfig.resolveUnitId(com.example.ads.AdMobFormat.APP_OPEN, isDebugBuild = false)
    )

    // Verify all 6 formats safely resolve to Google sample test IDs in Debug builds
    com.example.ads.AdMobFormat.entries.forEach { format ->
      val debugId = com.example.ads.AdMobConfig.resolveUnitId(format, isDebugBuild = true)
      assertTrue(debugId.startsWith("ca-app-pub-3940256099942544/"))
    }

    // Verify Interstitial cooldown & minimum tab-switch pacing
    assertFalse(com.example.ads.AdMobConfig.canShowInterstitial(nowMs = 500_000L, lastShownMs = 0L, tabSwitchCount = 2))
    assertTrue(com.example.ads.AdMobConfig.canShowInterstitial(nowMs = 500_000L, lastShownMs = 0L, tabSwitchCount = 3))
    assertFalse(com.example.ads.AdMobConfig.canShowInterstitial(nowMs = 550_000L, lastShownMs = 500_000L, tabSwitchCount = 4))
    assertTrue(com.example.ads.AdMobConfig.canShowInterstitial(nowMs = 625_000L, lastShownMs = 500_000L, tabSwitchCount = 3))

    // Verify App Open 4-hour expiry and cooldown pacing
    val hourMs = 60L * 60L * 1000L
    assertTrue(com.example.ads.AdMobConfig.canShowAppOpen(nowMs = 10 * hourMs, lastShownMs = 0L, adLoadedAtMs = 9 * hourMs))
    assertFalse(com.example.ads.AdMobConfig.canShowAppOpen(nowMs = 10 * hourMs, lastShownMs = 0L, adLoadedAtMs = 5 * hourMs))
    assertFalse(com.example.ads.AdMobConfig.canShowAppOpen(nowMs = 10 * hourMs, lastShownMs = 8 * hourMs, adLoadedAtMs = 9 * hourMs))
  }

  @Test
  fun celestialAtmosphereEngineComputesLivePhasesAndCountdowns() {
    val eng = IndianLanguageRegistry.byCode("en")
    val panchang = PanchangEngine.computeForDate(2026, 12, 7, eng, IndianState.ODISHA)

    // Pre-dawn Brahma Muhurta
    val brahma = com.example.ui.theme.CelestialAtmosphereEngine.computeLiveSnapshot(panchang, istMinuteOfDay = 5 * 60 + 25)
    assertEquals(com.example.ui.theme.VedicDayPhase.BRAHMA_MUHURTA, brahma.phase)
    assertFalse(brahma.isDaylight)
    assertTrue(brahma.celestialArcProgress in 0f..1f)
    assertTrue(brahma.nextTransitionLabel.contains("Sunrise"))

    // Radiant Midday
    val midday = com.example.ui.theme.CelestialAtmosphereEngine.computeLiveSnapshot(panchang, istMinuteOfDay = 12 * 60 + 15)
    assertTrue(midday.isDaylight)
    assertTrue(midday.celestialArcProgress in 0.35f..0.75f)
    assertTrue(midday.formattedIstClock.contains("12:15 PM IST"))

    // Night Ratri phase
    val night = com.example.ui.theme.CelestialAtmosphereEngine.computeLiveSnapshot(panchang, istMinuteOfDay = 22 * 60 + 30)
    assertEquals(com.example.ui.theme.VedicDayPhase.RATRI_NIGHT, night.phase)
    assertFalse(night.isDaylight)
    assertTrue(night.nextTransitionLabel.contains("Next day rollover"))

    // Clock parser & duration formatter
    assertEquals(6 * 60 + 30, com.example.ui.theme.CelestialAtmosphereEngine.parseClockMinutes("06:30 AM", 0))
    assertEquals(18 * 60 + 15, com.example.ui.theme.CelestialAtmosphereEngine.parseClockMinutes("06:15 PM", 0))
    assertEquals("2h 15m", com.example.ui.theme.CelestialAtmosphereEngine.formatDuration(135))
  }
}
