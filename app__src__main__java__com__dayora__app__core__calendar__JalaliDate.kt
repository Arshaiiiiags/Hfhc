package com.dayora.app.core.calendar

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * Accurate Solar Hijri (Jalali / Persian) <-> Gregorian date converter.
 * Uses the standard JDN-based Kazimierz Borkowski / Birashk algorithm.
 */
data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<JalaliDate> {

    override fun compareTo(other: JalaliDate): Int =
        compareValuesBy(this, other, JalaliDate::year, JalaliDate::month, JalaliDate::day)

    fun toGregorian(): LocalDate {
        val gy: Int
        var jy = year - 979
        var jd = 365 * jy + (jy / 33) * 8 + ((jy % 33) + 3) / 4 + 78 + day +
            if (month < 7) (month - 1) * 31 else (month - 7) * 30 + 186

        gy = 1600 + 400 * (jd / 146097)
        jd %= 146097

        var leap = true
        var yearMod = gy
        if (jd >= 36525) {
            jd--
            yearMod += 100 * (jd / 36524)
            jd %= 36524
            if (jd >= 365) jd++ else leap = false
        }
        yearMod += 4 * (jd / 1461)
        jd %= 1461
        if (jd >= 366) {
            leap = false
            jd--
            yearMod += jd / 365
            jd %= 365
        }
        val monthDays = intArrayOf(31, if (leap) 29 else 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 0
        while (gm < 12 && jd >= monthDays[gm]) {
            jd -= monthDays[gm]
            gm++
        }
        return LocalDate.of(yearMod, gm + 1, jd + 1)
    }

    fun isLeapYear(): Boolean {
        val breaks = intArrayOf(
            -61, 9, 38, 199, 426, 686, 756, 818, 1111, 1181,
            1210, 1635, 2060, 2097, 2192, 2262, 2324, 2394, 2456, 3178
        )
        var jp = breaks[0]
        var jump: Int
        var leapJ = -14
        for (i in 1 until breaks.size) {
            val jm = breaks[i]
            jump = jm - jp
            if (year < jm) {
                var n = year - jp
                leapJ += (n / 33) * 8 + ((n % 33) + 3) / 4
                if (jump % 33 == 4 && jump - n == 4) leapJ++
                val leapG = ((year + 621) / 4) - (((year + 621) / 100) + 1) * 3 / 4 - 150
                val march = 20 + leapJ - leapG
                val mod = if (jump - n < 6) n - jump + ((jump + 4) / 33) * 33 else n
                var leap = ((((mod + 1) % 33) - 1) % 4)
                if (leap == -1) leap = 4
                return leap == 0
            }
            leapJ += (jump / 33) * 8 + (jump % 33) / 4
            jp = jm
        }
        return false
    }

    fun lengthOfMonth(): Int = when (month) {
        in 1..6 -> 31
        in 7..11 -> 30
        12 -> if (isLeapYear()) 30 else 29
        else -> 30
    }

    fun monthName(isPersian: Boolean): String = if (isPersian) {
        PERSIAN_MONTHS[month - 1]
    } else {
        ENGLISH_PERSIAN_MONTHS[month - 1]
    }

    fun format(isPersian: Boolean): String = if (isPersian) {
        "${toPersianDigits(day)} ${monthName(true)} ${toPersianDigits(year)}"
    } else {
        "$day ${monthName(false)} $year"
    }

    companion object {
        val PERSIAN_MONTHS = listOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )
        val ENGLISH_PERSIAN_MONTHS = listOf(
            "Farvardin", "Ordibehesht", "Khordad", "Tir", "Mordad", "Shahrivar",
            "Mehr", "Aban", "Azar", "Dey", "Bahman", "Esfand"
        )
        val PERSIAN_WEEKDAYS_SHORT = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
        val ENGLISH_WEEKDAYS_SHORT = listOf("Sat", "Sun", "Mon", "Tue", "Wed", "Thu", "Fri")

        fun fromGregorian(date: LocalDate): JalaliDate {
            val gy = date.year
            val gm = date.monthValue
            val gd = date.dayOfMonth
            val gDayMonth = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
            val gy2 = if (gm > 2) gy + 1 else gy
            var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
                ((gy2 + 399) / 400) + gd + gDayMonth[gm - 1]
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

        fun today(): JalaliDate = fromGregorian(LocalDate.now())

        fun dayOfWeekIndex(dayOfWeek: DayOfWeek, startOnSaturday: Boolean): Int {
            return if (startOnSaturday) {
                when (dayOfWeek) {
                    DayOfWeek.SATURDAY -> 0
                    DayOfWeek.SUNDAY -> 1
                    DayOfWeek.MONDAY -> 2
                    DayOfWeek.TUESDAY -> 3
                    DayOfWeek.WEDNESDAY -> 4
                    DayOfWeek.THURSDAY -> 5
                    DayOfWeek.FRIDAY -> 6
                }
            } else {
                when (dayOfWeek) {
                    DayOfWeek.MONDAY -> 0
                    DayOfWeek.TUESDAY -> 1
                    DayOfWeek.WEDNESDAY -> 2
                    DayOfWeek.THURSDAY -> 3
                    DayOfWeek.FRIDAY -> 4
                    DayOfWeek.SATURDAY -> 5
                    DayOfWeek.SUNDAY -> 6
                }
            }
        }

        fun toPersianDigits(number: Any): String {
            val map = mapOf(
                '0' to '۰', '1' to '۱', '2' to '۲', '3' to '۳', '4' to '۴',
                '5' to '۵', '6' to '۶', '7' to '۷', '8' to '۸', '9' to '۹'
            )
            return number.toString().map { map[it] ?: it }.joinToString("")
        }
    }
}
