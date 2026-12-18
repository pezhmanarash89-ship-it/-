package com.example.domain.estimation

import java.util.Calendar
import java.util.TimeZone

/**
 * Pure offline Gregorian <-> Iranian Jalali (Shamsi) calendar converter.
 */
object PersianCalendarUtils {

    private val persianMonths = listOf(
        "فروردین", "اردیبهشت", "خرداد",
        "تیر", "مرداد", "شهریور",
        "مهر", "آبان", "آذر",
        "دی", "بهمن", "اسفند"
    )

    data class JalaliDate(val year: Int, val month: Int, val day: Int) {
        fun formatNumeric(usePersianDigits: Boolean = true): String {
            val raw = "%04d/%02d/%02d".format(year, month, day)
            return if (usePersianDigits) toPersianDigits(raw) else raw
        }

        fun formatText(usePersianDigits: Boolean = true): String {
            val monthName = persianMonths.getOrElse(month - 1) { "" }
            val raw = "$day $monthName $year"
            return if (usePersianDigits) toPersianDigits(raw) else raw
        }
    }

    fun fromMillis(millis: Long): JalaliDate {
        val cal = Calendar.getInstance(TimeZone.getDefault()).apply { timeInMillis = millis }
        return gregorianToJalali(
            gy = cal.get(Calendar.YEAR),
            gm = cal.get(Calendar.MONTH) + 1,
            gd = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return JalaliDate(jy, jm, jd)
    }

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(('۰'.code + (ch - '0')).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }
}
