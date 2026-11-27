package com.example.domain.shia

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class CityLocation(
    val name: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

data class PrayerTimeEntry(
    val name: String,
    val arabicName: String,
    val timeMinutes: Int,
    val formattedTime: String,
    val isNext: Boolean = false
)

data class DailyPrayerSchedule(
    val city: CityLocation,
    val hijriDateLabel: String,
    val shiaEventBanner: String?,
    val prayers: List<PrayerTimeEntry>,
    val nextPrayerName: String,
    val countdownText: String
)

/**
 * Pure Kotlin astronomical Shia Ithna-Ashari (Leva Institute, Qum) prayer time engine:
 * - Fajr: 16 degrees below horizon
 * - Sunrise: 0.833 degrees below horizon
 * - Dhuhr: Solar transit + 1 min safety
 * - Asr: Shadow factor 1 (Shafi'i/Ja'fari standard)
 * - Sunset: 0.833 degrees below horizon
 * - Maghrib: 4 degrees below horizon (authentic Fiqh Ja'fari eastern redness disappearance)
 * - Isha: 14 degrees below horizon
 * - Midnight (Nim-e-Shab): Midpoint from Sunset to Fajr (Ja'fari Fiqh)
 */
object ShiaPrayerCalculator {

    val internationalCities: List<CityLocation> = listOf(
        CityLocation("Najaf", "Iraq", 32.0000, 44.3360, "Asia/Baghdad"),
        CityLocation("Karbala", "Iraq", 32.6160, 44.0249, "Asia/Baghdad"),
        CityLocation("Qom", "Iran", 34.6416, 50.8746, "Asia/Tehran"),
        CityLocation("Mashhad", "Iran", 36.2605, 59.6168, "Asia/Tehran"),
        CityLocation("Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        CityLocation("Lahore", "Pakistan", 31.5204, 74.3587, "Asia/Karachi"),
        CityLocation("Islamabad", "Pakistan", 33.6844, 73.0479, "Asia/Karachi"),
        CityLocation("London", "United Kingdom", 51.5072, -0.1276, "Europe/London"),
        CityLocation("Birmingham", "United Kingdom", 52.4862, -1.8904, "Europe/London"),
        CityLocation("Toronto", "Canada", 43.6532, -79.3832, "America/Toronto"),
        CityLocation("New York", "United States", 40.7128, -74.0060, "America/New_York"),
        CityLocation("Dearborn", "United States", 42.3223, -83.1763, "America/Detroit"),
        CityLocation("Houston", "United States", 29.7604, -95.3698, "America/Chicago"),
        CityLocation("Dubai", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        CityLocation("Sydney", "Australia", -33.8688, 151.2093, "Australia/Sydney"),
        CityLocation("Melbourne", "Australia", -37.8136, 144.9631, "Australia/Melbourne"),
        CityLocation("Berlin", "Germany", 52.5200, 13.4050, "Europe/Berlin"),
        CityLocation("Lucknow", "India", 26.8467, 80.9462, "Asia/Kolkata")
    )

    fun calculateSchedule(
        city: CityLocation,
        nowMillis: Long = System.currentTimeMillis()
    ): DailyPrayerSchedule {
        val tz = TimeZone.getTimeZone(city.timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = tz.getOffset(nowMillis) / 3600000.0

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val (declination, eqTime) = sunPosition(jd + 0.5)

        val dhuhrHours = fixHour(12.0 + tzOffsetHours - city.longitude / 15.0 - eqTime)
        val fajrHours = dhuhrHours - sunAngleTime(16.0, city.latitude, declination)
        val sunriseHours = dhuhrHours - sunAngleTime(0.833, city.latitude, declination)
        val asrHours = dhuhrHours + asrTime(1.0, city.latitude, declination)
        val sunsetHours = dhuhrHours + sunAngleTime(0.833, city.latitude, declination)
        val maghribHours = dhuhrHours + sunAngleTime(4.0, city.latitude, declination)
        val ishaHours = dhuhrHours + sunAngleTime(14.0, city.latitude, declination)

        val fajrMin = toMinutes(fajrHours)
        val sunriseMin = toMinutes(sunriseHours)
        val dhuhrMin = toMinutes(dhuhrHours + 1.0 / 60.0)
        val asrMin = toMinutes(asrHours)
        val sunsetMin = toMinutes(sunsetHours)
        val maghribMin = toMinutes(maghribHours)
        val ishaMin = toMinutes(ishaHours)

        val nightDuration = ((fajrMin + 24 * 60) - sunsetMin) % (24 * 60)
        val midnightMin = (sunsetMin + nightDuration / 2) % (24 * 60)

        val nowMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val coreEntries = listOf(
            PrayerTimeEntry("Fajr", "الفجر", fajrMin, formatMinutes(fajrMin)),
            PrayerTimeEntry("Sunrise", "الشروق", sunriseMin, formatMinutes(sunriseMin)),
            PrayerTimeEntry("Dhuhr", "الظهر", dhuhrMin, formatMinutes(dhuhrMin)),
            PrayerTimeEntry("Asr", "العصر", asrMin, formatMinutes(asrMin)),
            PrayerTimeEntry("Maghrib", "المغرب", maghribMin, formatMinutes(maghribMin)),
            PrayerTimeEntry("Isha", "العشاء", ishaMin, formatMinutes(ishaMin)),
            PrayerTimeEntry("Midnight", "منتصف الليل", midnightMin, formatMinutes(midnightMin))
        )

        val prayerSlots = coreEntries.filter { it.name != "Sunrise" && it.name != "Midnight" }
        val nextPrayer = prayerSlots.firstOrNull { it.timeMinutes > nowMinutes } ?: prayerSlots.first()
        val diffMinutes = if (nextPrayer.timeMinutes > nowMinutes) {
            nextPrayer.timeMinutes - nowMinutes
        } else {
            (24 * 60 - nowMinutes) + nextPrayer.timeMinutes
        }
        val hrs = diffMinutes / 60
        val mins = diffMinutes % 60
        val countdown = if (hrs > 0) "in ${hrs}h ${mins}m" else "in ${mins}m"

        val markedEntries = coreEntries.map {
            it.copy(isNext = it.name == nextPrayer.name)
        }

        val hijri = gregorianToHijri(year, month, day)
        return DailyPrayerSchedule(
            city = city,
            hijriDateLabel = "${hijri.day} ${hijri.monthName} ${hijri.year} AH",
            shiaEventBanner = shiaEventFor(hijri.month, hijri.day),
            prayers = markedEntries,
            nextPrayerName = nextPrayer.name,
            countdownText = countdown
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqTime = q / 15.0 - fixHour(ra)
        return decl to eqTime
    }

    private fun sunAngleTime(angle: Double, lat: Double, decl: Double): Double {
        val num = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val den = cosDeg(lat) * cosDeg(decl)
        val cosVal = (num / den).coerceIn(-1.0, 1.0)
        return acosDeg(cosVal) / 15.0
    }

    private fun asrTime(factor: Double, lat: Double, decl: Double): Double {
        val angle = -atanDeg(1.0 / (factor + tanDeg(kotlin.math.abs(lat - decl))))
        return sunAngleTime(angle, lat, decl)
    }

    private fun toMinutes(hours: Double): Int {
        val normalized = fixHour(hours)
        return ((normalized * 60.0).toInt()).coerceIn(0, 24 * 60 - 1)
    }

    private fun formatMinutes(totalMin: Int): String {
        val h24 = (totalMin / 60) % 24
        val m = totalMin % 60
        val period = if (h24 >= 12) "PM" else "AM"
        val h12 = when {
            h24 == 0 -> 12
            h24 > 12 -> h24 - 12
            else -> h24
        }
        return String.format("%d:%02d %s", h12, m, period)
    }

    private fun fixAngle(a: Double): Double = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(a: Double): Double = (a % 24.0 + 24.0) % 24.0
    private fun sinDeg(d: Double) = sin(d * PI / 180.0)
    private fun cosDeg(d: Double) = cos(d * PI / 180.0)
    private fun tanDeg(d: Double) = tan(d * PI / 180.0)
    private fun asinDeg(x: Double) = asin(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun acosDeg(x: Double) = acos(x.coerceIn(-1.0, 1.0)) * 180.0 / PI
    private fun atanDeg(x: Double) = kotlin.math.atan(x) * 180.0 / PI
    private fun atan2Deg(y: Double, x: Double) = atan2(y, x) * 180.0 / PI

    private data class HijriDate(val year: Int, val month: Int, val day: Int, val monthName: String)

    private fun gregorianToHijri(year: Int, month: Int, day: Int): HijriDate {
        val jd = floor(julianDate(year, month, day) + 0.5).toInt()
        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0).toInt()
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0).toInt() * floor((50 * l2) / 17719.0).toInt()) +
            (floor(l2 / 5670.0).toInt() * floor((43 * l2) / 15238.0).toInt())
        val l3 = l2 - (floor((30 - j) / 15.0).toInt() * floor((17719 * j) / 50.0).toInt()) -
            (floor(j / 16.0).toInt() * floor((15238 * j) / 43.0).toInt()) + 29
        val hMonth = floor((24 * l3) / 709.0).toInt()
        val hDay = l3 - floor((709 * hMonth) / 24.0).toInt()
        val hYear = 30 * n + j - 30

        val months = listOf(
            "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani",
            "Jumada al-Awwal", "Jumada al-Thani", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhul Qa'dah", "Dhul Hijjah"
        )
        val monthName = months.getOrElse((hMonth - 1).coerceIn(0, 11)) { "Muharram" }
        return HijriDate(hYear, hMonth, hDay, monthName)
    }

    private fun shiaEventFor(month: Int, day: Int): String? {
        return when (month to day) {
            1 to 10 -> "Ashura — Martyrdom of Imam Hussain (AS)"
            2 to 20 -> "Arbaeen of Imam Hussain (AS)"
            3 to 17 -> "Wiladat of Prophet Muhammad (SAWW) & Imam Ja'far al-Sadiq (AS)"
            6 to 20 -> "Wiladat of Sayyida Fatima al-Zahra (SA)"
            7 to 13 -> "Wiladat of Imam Ali ibn Abi Talib (AS)"
            8 to 15 -> "Wiladat of Imam Al-Mahdi (AJ)"
            9 to 19 -> "Laylatul Qadr & Zarbat of Imam Ali (AS)"
            9 to 21 -> "Shahadat of Imam Ali (AS)"
            9 to 23 -> "Laylatul Qadr — Night of Power"
            10 to 25 -> "Shahadat of Imam Ja'far al-Sadiq (AS)"
            12 to 18 -> "Eid al-Ghadeer al-Khumm"
            else -> when {
                month == 7 -> "Blessed Month of Rajab — Duas & Istighfar"
                month == 8 -> "Blessed Month of Sha'ban — Munajat Sha'baniyah"
                month == 9 -> "Holy Month of Ramadan — Quran Tilawat & Duas"
                else -> "Ja'fari Daily Prayer Times • Al-Sadiq Academy"
            }
        }
    }
}
