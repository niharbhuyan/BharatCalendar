package com.example.data.panchang

import com.example.data.holidays.IndianState
import com.example.localization.IndianLanguage
import com.example.localization.IndianLanguageRegistry
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class BrahmaMuhurtaStatus {
    ACTIVE_NOW,
    UPCOMING_TODAY,
    UPCOMING_TOMORROW
}

data class ChoghadiyaCountdownState(
    val activeSlot: DetailedChoghadiyaSlot,
    val activeHora: PlanetaryHoraSlot,
    val isShubh: Boolean,
    val isDaytime: Boolean,
    val remainingSeconds: Int,
    val totalDurationSeconds: Int,
    val progressFraction: Float,
    val countdownLabel: String,
    val nextShubhSlot: DetailedChoghadiyaSlot?,
    val nextShubhStartsInSeconds: Int?,
    val nextShubhStartsInLabel: String?
)

data class BrahmaMuhurtaCountdownState(
    val status: BrahmaMuhurtaStatus,
    val isActiveNow: Boolean,
    val startMinutesFromMidnight: Int,
    val endMinutesFromMidnight: Int,
    val timeWindowLabel: String,
    val sunriseLabel: String,
    val remainingOrUntilSeconds: Int,
    val totalDurationSeconds: Int,
    val progressFraction: Float,
    val countdownLabel: String
)

data class LiveMuhuratCountdownSnapshot(
    val nowMillis: Long,
    val vedicDayReport: ChoghadiyaHoraDayReport,
    val todayCalendarReport: ChoghadiyaHoraDayReport,
    val choghadiya: ChoghadiyaCountdownState,
    val brahmaMuhurta: BrahmaMuhurtaCountdownState,
    val locationLabel: String,
    val currentClockTimeLabel: String,
    val rahuKaalLabel: String,
    val abhijitLabel: String
)

/**
 * Pure second-level live calculation engine for the Home Dashboard's real-time
 * Choghadiya & Brahma Muhurta countdown widget.
 *
 * Properly handles:
 * - Post-midnight pre-sunrise hours (00:00..sunrise) mapped to the previous Vedic day's Night Choghadiyas.
 * - Classical Brahma Muhurta (96 min to 48 min before local sunrise) with automatic rollover
 *   to tomorrow's sunrise once today's window has ended.
 */
object LiveMuhuratCountdownEngine {

    fun computeLiveSnapshot(
        nowMillis: Long = System.currentTimeMillis(),
        state: IndianState = IndianState.DELHI,
        latitude: Double? = null,
        longitude: Double? = null,
        locationLabel: String? = null,
        language: IndianLanguage = IndianLanguageRegistry.byCode("en"),
        timeZone: TimeZone = TimeZone.getDefault()
    ): LiveMuhuratCountdownSnapshot {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
        }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val clockSecOfDay =
            cal.get(Calendar.HOUR_OF_DAY) * 3600 +
                cal.get(Calendar.MINUTE) * 60 +
                cal.get(Calendar.SECOND)
        val clockMinOfDay = clockSecOfDay / 60

        val todayReport = ChoghadiyaHoraEngine.computeDayReport(
            year = year,
            monthOneBased = month,
            day = day,
            state = state,
            latitude = latitude,
            longitude = longitude,
            locationLabel = locationLabel,
            language = language,
            nowMinutesFromMidnight = clockMinOfDay,
            isTodayDate = true
        )

        val isPreSunrise = clockSecOfDay < todayReport.sunriseMinutes * 60
        val vedicDayReport = if (isPreSunrise) {
            val prevCal = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, -1)
            }
            ChoghadiyaHoraEngine.computeDayReport(
                year = prevCal.get(Calendar.YEAR),
                monthOneBased = prevCal.get(Calendar.MONTH) + 1,
                day = prevCal.get(Calendar.DAY_OF_MONTH),
                state = state,
                latitude = latitude,
                longitude = longitude,
                locationLabel = locationLabel,
                language = language,
                nowMinutesFromMidnight = clockMinOfDay,
                isTodayDate = true
            )
        } else {
            todayReport
        }

        val nextCycleReport = if (isPreSunrise) {
            todayReport
        } else {
            val nextCal = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_MONTH, 1)
            }
            ChoghadiyaHoraEngine.computeDayReport(
                year = nextCal.get(Calendar.YEAR),
                monthOneBased = nextCal.get(Calendar.MONTH) + 1,
                day = nextCal.get(Calendar.DAY_OF_MONTH),
                state = state,
                latitude = latitude,
                longitude = longitude,
                locationLabel = locationLabel,
                language = language,
                nowMinutesFromMidnight = null,
                isTodayDate = false
            )
        }

        // Convert clockSecOfDay into Vedic seconds anchored to vedicDayReport's sunrise
        val vedicSecOfDay = if (clockSecOfDay < vedicDayReport.sunriseMinutes * 60) {
            clockSecOfDay + 86_400
        } else {
            clockSecOfDay
        }

        val allChogs = vedicDayReport.allChoghadiyas
        val activeChog = allChogs.firstOrNull { slot ->
            vedicSecOfDay in (slot.startMinutesFromMidnight * 60) until (slot.endMinutesFromMidnight * 60)
        } ?: if (vedicSecOfDay >= allChogs.last().endMinutesFromMidnight * 60) {
            allChogs.last()
        } else {
            allChogs.first()
        }

        val allHoras = vedicDayReport.dayHoras + vedicDayReport.nightHoras
        val activeHora = allHoras.firstOrNull { slot ->
            vedicSecOfDay in (slot.startMinutesFromMidnight * 60) until (slot.endMinutesFromMidnight * 60)
        } ?: allHoras.last()

        val chogStartSec = activeChog.startMinutesFromMidnight * 60
        val chogEndSec = activeChog.endMinutesFromMidnight * 60
        val chogTotalSec = (chogEndSec - chogStartSec).coerceAtLeast(1)
        val chogRemainingSec = (chogEndSec - vedicSecOfDay).coerceIn(0, chogTotalSec)
        val chogProgress = ((vedicSecOfDay - chogStartSec).toFloat() / chogTotalSec.toFloat())
            .coerceIn(0f, 1f)

        val isShubh = activeChog.nature.isAuspicious && !activeChog.overlapsRahuKaal

        val sameCycleNextShubh = allChogs.firstOrNull { slot ->
            slot.startMinutesFromMidnight * 60 > vedicSecOfDay &&
                slot.nature.isAuspicious &&
                !slot.overlapsRahuKaal
        }
        val (nextShubhSlot, nextShubhStartsInSec) = if (sameCycleNextShubh != null) {
            sameCycleNextShubh to (sameCycleNextShubh.startMinutesFromMidnight * 60 - vedicSecOfDay).coerceAtLeast(0)
        } else {
            val upcomingCycleShubh = nextCycleReport.allChoghadiyas.firstOrNull { slot ->
                slot.nature.isAuspicious && !slot.overlapsRahuKaal
            }
            val startsIn = upcomingCycleShubh?.let { slot ->
                ((slot.startMinutesFromMidnight + 24 * 60) * 60 - vedicSecOfDay).coerceAtLeast(0)
            }
            upcomingCycleShubh to startsIn
        }

        val choghadiyaState = ChoghadiyaCountdownState(
            activeSlot = activeChog,
            activeHora = activeHora,
            isShubh = isShubh,
            isDaytime = activeChog.isDaytime,
            remainingSeconds = chogRemainingSec,
            totalDurationSeconds = chogTotalSec,
            progressFraction = chogProgress,
            countdownLabel = formatDurationHms(chogRemainingSec),
            nextShubhSlot = nextShubhSlot,
            nextShubhStartsInSeconds = nextShubhStartsInSec,
            nextShubhStartsInLabel = nextShubhStartsInSec?.let(::formatDurationHms)
        )

        // Brahma Muhurta is strictly anchored to local sunrise (96m to 48m before sunrise)
        val todayBrahmaStartMin = (todayReport.sunriseMinutes - 96).coerceAtLeast(0)
        val todayBrahmaEndMin = (todayReport.sunriseMinutes - 48).coerceAtLeast(todayBrahmaStartMin + 30)
        val todayBrahmaStartSec = todayBrahmaStartMin * 60
        val todayBrahmaEndSec = todayBrahmaEndMin * 60

        val brahmaState = when {
            clockSecOfDay < todayBrahmaStartSec -> {
                val untilSec = (todayBrahmaStartSec - clockSecOfDay).coerceAtLeast(0)
                val totalSec = (todayBrahmaEndSec - todayBrahmaStartSec).coerceAtLeast(1)
                BrahmaMuhurtaCountdownState(
                    status = BrahmaMuhurtaStatus.UPCOMING_TODAY,
                    isActiveNow = false,
                    startMinutesFromMidnight = todayBrahmaStartMin,
                    endMinutesFromMidnight = todayBrahmaEndMin,
                    timeWindowLabel = "${ChoghadiyaHoraEngine.formatClockMinutes(todayBrahmaStartMin)} – ${ChoghadiyaHoraEngine.formatClockMinutes(todayBrahmaEndMin)}",
                    sunriseLabel = todayReport.sunriseLabel,
                    remainingOrUntilSeconds = untilSec,
                    totalDurationSeconds = totalSec,
                    progressFraction = 0f,
                    countdownLabel = formatDurationHms(untilSec)
                )
            }
            clockSecOfDay < todayBrahmaEndSec -> {
                val totalSec = (todayBrahmaEndSec - todayBrahmaStartSec).coerceAtLeast(1)
                val remSec = (todayBrahmaEndSec - clockSecOfDay).coerceIn(0, totalSec)
                val progress = ((clockSecOfDay - todayBrahmaStartSec).toFloat() / totalSec.toFloat())
                    .coerceIn(0f, 1f)
                BrahmaMuhurtaCountdownState(
                    status = BrahmaMuhurtaStatus.ACTIVE_NOW,
                    isActiveNow = true,
                    startMinutesFromMidnight = todayBrahmaStartMin,
                    endMinutesFromMidnight = todayBrahmaEndMin,
                    timeWindowLabel = "${ChoghadiyaHoraEngine.formatClockMinutes(todayBrahmaStartMin)} – ${ChoghadiyaHoraEngine.formatClockMinutes(todayBrahmaEndMin)}",
                    sunriseLabel = todayReport.sunriseLabel,
                    remainingOrUntilSeconds = remSec,
                    totalDurationSeconds = totalSec,
                    progressFraction = progress,
                    countdownLabel = formatDurationHms(remSec)
                )
            }
            else -> {
                val tomorrowReport = if (isPreSunrise) {
                    // Already after today's Brahma Muhurta shouldn't happen when isPreSunrise unless sunrise<48m,
                    // but handle safely using tomorrow's report.
                    val tCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
                    ChoghadiyaHoraEngine.computeDayReport(
                        year = tCal.get(Calendar.YEAR),
                        monthOneBased = tCal.get(Calendar.MONTH) + 1,
                        day = tCal.get(Calendar.DAY_OF_MONTH),
                        state = state,
                        latitude = latitude,
                        longitude = longitude,
                        locationLabel = locationLabel,
                        language = language,
                        nowMinutesFromMidnight = null,
                        isTodayDate = false
                    )
                } else {
                    nextCycleReport
                }
                val nextBrahmaStartMin = (tomorrowReport.sunriseMinutes - 96).coerceAtLeast(0)
                val nextBrahmaEndMin = (tomorrowReport.sunriseMinutes - 48).coerceAtLeast(nextBrahmaStartMin + 30)
                val totalSec = ((nextBrahmaEndMin - nextBrahmaStartMin) * 60).coerceAtLeast(1)
                val untilSec = ((86_400 - clockSecOfDay) + nextBrahmaStartMin * 60).coerceAtLeast(0)
                BrahmaMuhurtaCountdownState(
                    status = BrahmaMuhurtaStatus.UPCOMING_TOMORROW,
                    isActiveNow = false,
                    startMinutesFromMidnight = nextBrahmaStartMin,
                    endMinutesFromMidnight = nextBrahmaEndMin,
                    timeWindowLabel = "${ChoghadiyaHoraEngine.formatClockMinutes(nextBrahmaStartMin)} – ${ChoghadiyaHoraEngine.formatClockMinutes(nextBrahmaEndMin)}",
                    sunriseLabel = tomorrowReport.sunriseLabel,
                    remainingOrUntilSeconds = untilSec,
                    totalDurationSeconds = totalSec,
                    progressFraction = 0f,
                    countdownLabel = formatDurationHms(untilSec)
                )
            }
        }

        val clockTimeLabel = formatClockWithSeconds(cal)
        val resolvedLocation = locationLabel?.takeIf { it.isNotBlank() } ?: todayReport.locationLabel

        return LiveMuhuratCountdownSnapshot(
            nowMillis = nowMillis,
            vedicDayReport = vedicDayReport,
            todayCalendarReport = todayReport,
            choghadiya = choghadiyaState,
            brahmaMuhurta = brahmaState,
            locationLabel = resolvedLocation,
            currentClockTimeLabel = clockTimeLabel,
            rahuKaalLabel = todayReport.rahuKaalLabel,
            abhijitLabel = todayReport.abhijitLabel
        )
    }

    fun formatDurationHms(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val minutes = (safe % 3600) / 60
        val seconds = safe % 60
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun formatClockWithSeconds(cal: Calendar): String {
        val hour24 = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val second = cal.get(Calendar.SECOND)
        val amPm = if (hour24 < 12) "AM" else "PM"
        val hour12 = when (val h = hour24 % 12) {
            0 -> 12
            else -> h
        }
        return String.format(Locale.US, "%02d:%02d:%02d %s", hour12, minute, second, amPm)
    }
}
