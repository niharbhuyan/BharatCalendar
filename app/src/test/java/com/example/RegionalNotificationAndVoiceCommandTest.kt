package com.example

import com.example.data.firebase.EventCategory
import com.example.data.holidays.HolidayDatabase
import com.example.data.holidays.HolidayReligion
import com.example.data.holidays.IndianState
import com.example.notifications.FestivalNotificationHelper
import com.example.voice.VoiceEventCommandParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class RegionalNotificationAndVoiceCommandTest {

    @Test
    fun upcomingHolidaysFilterByHinduIslamicSikhChristianReligionsAndRegions() {
        val janStart2026 = Calendar.getInstance().apply {
            set(2026, Calendar.JANUARY, 1, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val punjabSikhOnly = HolidayDatabase.upcomingHolidaysWithinDays(
            fromCalendar = janStart2026,
            withinDays = 365,
            state = IndianState.PUNJAB,
            enabledReligions = setOf(HolidayReligion.SIKH)
        )
        assertTrue(punjabSikhOnly.isNotEmpty())
        assertTrue(punjabSikhOnly.all { it.holiday.religion == HolidayReligion.SIKH })
        assertTrue(punjabSikhOnly.any { it.holiday.defaultName.contains("Maghi", ignoreCase = true) })
        assertTrue(punjabSikhOnly.any { it.holiday.defaultName.contains("Bandi Chhor Divas", ignoreCase = true) })
        assertTrue(punjabSikhOnly.any { it.holiday.defaultName.contains("Guru Nanak", ignoreCase = true) })

        val goaChristianOnly = HolidayDatabase.upcomingHolidaysWithinDays(
            fromCalendar = janStart2026,
            withinDays = 365,
            state = IndianState.GOA,
            enabledReligions = setOf(HolidayReligion.CHRISTIAN)
        )
        assertTrue(goaChristianOnly.isNotEmpty())
        assertTrue(goaChristianOnly.all { it.holiday.religion == HolidayReligion.CHRISTIAN })
        assertTrue(goaChristianOnly.any { it.holiday.defaultName.contains("Christmas", ignoreCase = true) })
        assertTrue(goaChristianOnly.any { it.holiday.defaultName.contains("Palm Sunday", ignoreCase = true) })

        val islamicOnly = HolidayDatabase.upcomingHolidaysWithinDays(
            fromCalendar = janStart2026,
            withinDays = 365,
            state = IndianState.ALL_INDIA,
            enabledReligions = setOf(HolidayReligion.ISLAMIC)
        )
        assertTrue(islamicOnly.isNotEmpty())
        assertTrue(islamicOnly.all { it.holiday.religion == HolidayReligion.ISLAMIC })

        val fourFaiths = HolidayDatabase.upcomingHolidaysWithinDays(
            fromCalendar = janStart2026,
            withinDays = 365,
            state = IndianState.MAHARASHTRA,
            enabledReligions = setOf(
                HolidayReligion.HINDU,
                HolidayReligion.ISLAMIC,
                HolidayReligion.SIKH,
                HolidayReligion.CHRISTIAN
            )
        )
        val represented = fourFaiths.map { it.holiday.religion }.toSet()
        assertTrue(represented.contains(HolidayReligion.HINDU))
        assertTrue(represented.contains(HolidayReligion.ISLAMIC))
        assertTrue(represented.contains(HolidayReligion.SIKH))
        assertTrue(represented.contains(HolidayReligion.CHRISTIAN))
        assertFalse(represented.contains(HolidayReligion.CIVIC_CULTURAL))
    }

    @Test
    fun regionalOnlyAlertsExcludePanIndiaHolidaysWhenStateSelected() {
        val janStart2026 = Calendar.getInstance().apply {
            set(2026, Calendar.JANUARY, 1, 8, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tamilRegional = HolidayDatabase.upcomingHolidaysWithinDays(
            fromCalendar = janStart2026,
            withinDays = 365,
            state = IndianState.TAMIL_NADU,
            regionalOnly = true,
            enabledReligions = setOf(HolidayReligion.HINDU)
        )
        assertTrue(tamilRegional.isNotEmpty())
        assertTrue(tamilRegional.none { it.holiday.isPanIndia() })
        assertTrue(tamilRegional.any { it.holiday.defaultName.contains("Pongal", ignoreCase = true) })
    }

    @Test
    fun festivalNotificationContentLocalizesAcrossMajorIndianLanguages() {
        val sampleChristian = HolidayDatabase.allHolidays.first {
            it.year == 2026 && it.religion == HolidayReligion.CHRISTIAN
        }
        val sampleSikh = HolidayDatabase.allHolidays.first {
            it.year == 2026 && it.religion == HolidayReligion.SIKH
        }

        listOf("en", "hi", "ta", "te", "bn", "mr").forEach { langCode ->
            val content1 = FestivalNotificationHelper.formatFestivalNotificationContent(
                holiday = sampleChristian,
                languageCode = langCode,
                useNativeNumerals = false,
                state = IndianState.KERALA,
                daysUntil = 1
            )
            assertTrue(content1.title.isNotBlank())
            assertTrue(content1.religionLabel.isNotBlank())
            assertTrue(content1.body.contains(content1.religionLabel))

            val content2 = FestivalNotificationHelper.formatFestivalNotificationContent(
                holiday = sampleSikh,
                languageCode = langCode,
                useNativeNumerals = true,
                state = IndianState.PUNJAB,
                daysUntil = 3
            )
            assertTrue(content2.title.contains(sampleSikh.localizedTitle(langCode)))
            assertTrue(content2.bigTextBody.isNotBlank())
        }
    }

    @Test
    fun voiceEventCommandParserHandlesEnglishDatesTimesCategoriesAndReminders() {
        val ref = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 10, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val parsedMorning = VoiceEventCommandParser.parse(
            rawTranscript = "Tomorrow at 7:30 AM Morning Diwali Puja",
            defaultDateIso = "2026-03-10",
            languageCode = "en",
            referenceCalendar = ref
        )
        assertEquals("2026-03-11", parsedMorning.dateIso)
        assertEquals("07:30 AM", parsedMorning.timeLabel)
        assertEquals(EventCategory.VRAT, parsedMorning.category)
        assertTrue(parsedMorning.title.contains("Diwali", ignoreCase = true))
        assertTrue(parsedMorning.reminderEnabled)
        assertEquals(1, parsedMorning.reminderLeadDays)

        val parsedExplicitDate = VoiceEventCommandParser.parse(
            rawTranscript = "Add Eid Family Feast on March 20 at 12:30 PM",
            defaultDateIso = "2026-03-10",
            languageCode = "en",
            referenceCalendar = ref
        )
        assertEquals("2026-03-20", parsedExplicitDate.dateIso)
        assertEquals("12:30 PM", parsedExplicitDate.timeLabel)
        assertEquals(EventCategory.FESTIVAL, parsedExplicitDate.category)
        assertTrue(parsedExplicitDate.title.contains("Eid", ignoreCase = true))

        val parsedReminder = VoiceEventCommandParser.parse(
            rawTranscript = "Remind me 3 days before Gurpurab Kirtan at 6 AM",
            defaultDateIso = "2026-03-10",
            languageCode = "en",
            referenceCalendar = ref
        )
        assertEquals("2026-03-10", parsedReminder.dateIso)
        assertEquals("06:00 AM", parsedReminder.timeLabel)
        assertEquals(EventCategory.VRAT, parsedReminder.category)
        assertEquals(3, parsedReminder.reminderLeadDays)
    }

    @Test
    fun voiceEventCommandParserHandlesHindiTamilTeluguBengaliMarathiAndIndicDigits() {
        val ref = Calendar.getInstance().apply {
            set(2026, Calendar.MARCH, 10, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val hindi = VoiceEventCommandParser.parse(
            rawTranscript = "कल सुबह ७ बजे दिवाली लक्ष्मी पूजा जोड़ें",
            defaultDateIso = "2026-03-10",
            languageCode = "hi",
            referenceCalendar = ref
        )
        assertEquals("2026-03-11", hindi.dateIso)
        assertEquals("07:00 AM", hindi.timeLabel)
        assertEquals(EventCategory.VRAT, hindi.category)
        assertNotNull(hindi.title)
        assertTrue(hindi.title.contains("दिवाली"))

        val tamil = VoiceEventCommandParser.parse(
            rawTranscript = "நாளை காலை 7 மணிக்கு பொங்கல் பூஜை சேர்",
            defaultDateIso = "2026-03-10",
            languageCode = "ta",
            referenceCalendar = ref
        )
        assertEquals("2026-03-11", tamil.dateIso)
        assertEquals("07:00 AM", tamil.timeLabel)
        assertEquals(EventCategory.VRAT, tamil.category)

        val telugu = VoiceEventCommandParser.parse(
            rawTranscript = "రేపు ఉదయం 8 గంటలకు ఉగాది పూజ జతచేయి",
            defaultDateIso = "2026-03-10",
            languageCode = "te",
            referenceCalendar = ref
        )
        assertEquals("2026-03-11", telugu.dateIso)
        assertEquals("08:00 AM", telugu.timeLabel)

        val bengali = VoiceEventCommandParser.parse(
            rawTranscript = "আগামীকাল সকাল ৮টায় দুর্গাপূজা অঞ্জলি যোগ করুন",
            defaultDateIso = "2026-03-10",
            languageCode = "bn",
            referenceCalendar = ref
        )
        assertEquals("2026-03-11", bengali.dateIso)
        assertEquals("08:00 AM", bengali.timeLabel)
        assertEquals(EventCategory.FESTIVAL, bengali.category)

        val marathi = VoiceEventCommandParser.parse(
            rawTranscript = "उद्या सकाळी ७ वाजता गणेश पूजा जोडा",
            defaultDateIso = "2026-03-10",
            languageCode = "mr",
            referenceCalendar = ref
        )
        assertEquals("2026-03-11", marathi.dateIso)
        assertEquals("07:00 AM", marathi.timeLabel)
        assertEquals(EventCategory.VRAT, marathi.category)
    }
}
