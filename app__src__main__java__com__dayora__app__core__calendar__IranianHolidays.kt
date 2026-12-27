package com.dayora.app.core.calendar

data class HolidayInfo(
    val month: Int,
    val day: Int,
    val titleEn: String,
    val titleFa: String
)

object IranianHolidays {
    private val solarHolidays = listOf(
        HolidayInfo(1, 1, "Nowruz (New Year)", "جشن نوروز"),
        HolidayInfo(1, 2, "Nowruz Holiday", "عید نوروز"),
        HolidayInfo(1, 3, "Nowruz Holiday", "عید نوروز"),
        HolidayInfo(1, 4, "Nowruz Holiday", "عید نوروز"),
        HolidayInfo(1, 12, "Islamic Republic Day", "روز جمهوری اسلامی"),
        HolidayInfo(1, 13, "Nature Day (Sizdah Bedar)", "روز طبیعت (سیزده‌بدر)"),
        HolidayInfo(3, 14, "Demise of Imam Khomeini", "رحلت امام خمینی"),
        HolidayInfo(3, 15, "Khordad 15 Uprising", "قیام ۱۵ خرداد"),
        HolidayInfo(11, 22, "Victory of the Revolution", "پیروزی انقلاب اسلامی"),
        HolidayInfo(12, 29, "Oil Nationalization Day", "روز ملی شدن صنعت نفت")
    )

    fun getHoliday(jalaliDate: JalaliDate): HolidayInfo? =
        solarHolidays.firstOrNull { it.month == jalaliDate.month && it.day == jalaliDate.day }

    fun isFriday(jalaliDate: JalaliDate): Boolean =
        jalaliDate.toGregorian().dayOfWeek == java.time.DayOfWeek.FRIDAY
}
