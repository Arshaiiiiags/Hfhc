package com.dayora.app.ui.theme

import androidx.compose.ui.graphics.Color

data class DayoraColorPalette(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val isDark: Boolean,
    val background: Color,
    val backgroundGradientEnd: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val primary: Color,
    val secondary: Color,
    val accent: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val border: Color,
    val success: Color = Color(0xFF22C55E),
    val warning: Color = Color(0xFFF59E0B),
    val danger: Color = Color(0xFFEF4444)
)

data class VisualStylePreset(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val cornerRadiusDp: Int,
    val defaultThemeId: String,
    val descEn: String,
    val descFa: String
)

object DayoraThemes {
    val all: List<DayoraColorPalette> = listOf(
        DayoraColorPalette(
            id = "midnight_dark",
            nameEn = "Midnight Dark",
            nameFa = "تاریکی نیمه‌شب",
            isDark = true,
            background = Color(0xFF070711),
            backgroundGradientEnd = Color(0xFF150A28),
            surface = Color(0xCC141427),
            surfaceVariant = Color(0xFF1E1E38),
            primary = Color(0xFFA855F7),
            secondary = Color(0xFFC084FC),
            accent = Color(0xFF38BDF8),
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFF94A3B8),
            border = Color(0x33A855F7)
        ),
        DayoraColorPalette(
            id = "ocean_blue",
            nameEn = "Ocean Blue",
            nameFa = "آبی اقیانوسی",
            isDark = true,
            background = Color(0xFF05131F),
            backgroundGradientEnd = Color(0xFF092A3D),
            surface = Color(0xCC0D2336),
            surfaceVariant = Color(0xFF12324B),
            primary = Color(0xFF0EA5E9),
            secondary = Color(0xFF2DD4BF),
            accent = Color(0xFF67E8F9),
            textPrimary = Color(0xFFF0F9FF),
            textSecondary = Color(0xFF94B8CE),
            border = Color(0x332DD4BF)
        ),
        DayoraColorPalette(
            id = "royal_purple",
            nameEn = "Royal Purple",
            nameFa = "بنفش سلطنتی",
            isDark = true,
            background = Color(0xFF120820),
            backgroundGradientEnd = Color(0xFF26103C),
            surface = Color(0xCC1F1133),
            surfaceVariant = Color(0xFF2E1A4A),
            primary = Color(0xFF9333EA),
            secondary = Color(0xFFEAB308),
            accent = Color(0xFFFDE047),
            textPrimary = Color(0xFFFAF5FF),
            textSecondary = Color(0xFFC4B5D4),
            border = Color(0x44EAB308)
        ),
        DayoraColorPalette(
            id = "emerald",
            nameEn = "Emerald",
            nameFa = "زمردی",
            isDark = true,
            background = Color(0xFF041712),
            backgroundGradientEnd = Color(0xFF082E24),
            surface = Color(0xCC0B261F),
            surfaceVariant = Color(0xFF11382D),
            primary = Color(0xFF10B981),
            secondary = Color(0xFF34D399),
            accent = Color(0xFFA7F3D0),
            textPrimary = Color(0xFFECFDF5),
            textSecondary = Color(0xFF8FB8AA),
            border = Color(0x3310B981)
        ),
        DayoraColorPalette(
            id = "rose_pink",
            nameEn = "Rose Pink",
            nameFa = "صورتی رز",
            isDark = false,
            background = Color(0xFFFFF1F5),
            backgroundGradientEnd = Color(0xFFF3E8FF),
            surface = Color(0xE6FFFFFF),
            surfaceVariant = Color(0xFFFCE7F3),
            primary = Color(0xFFEC4899),
            secondary = Color(0xFFA855F7),
            accent = Color(0xFFF472B6),
            textPrimary = Color(0xFF1F1024),
            textSecondary = Color(0xFF6B536D),
            border = Color(0x33EC4899)
        ),
        DayoraColorPalette(
            id = "minimal_white",
            nameEn = "Minimal White",
            nameFa = "سفید مینیمال",
            isDark = false,
            background = Color(0xFFF8FAFC),
            backgroundGradientEnd = Color(0xFFE2E8F0),
            surface = Color(0xF2FFFFFF),
            surfaceVariant = Color(0xFFF1F5F9),
            primary = Color(0xFF0F172A),
            secondary = Color(0xFF475569),
            accent = Color(0xFF2563EB),
            textPrimary = Color(0xFF0F172A),
            textSecondary = Color(0xFF64748B),
            border = Color(0x220F172A)
        ),
        DayoraColorPalette(
            id = "cyber_neon",
            nameEn = "Cyber Neon",
            nameFa = "سایبر نئون",
            isDark = true,
            background = Color(0xFF05060D),
            backgroundGradientEnd = Color(0xFF110722),
            surface = Color(0xCC0D1021),
            surfaceVariant = Color(0xFF171C36),
            primary = Color(0xFF00F5D4),
            secondary = Color(0xFFFF2E97),
            accent = Color(0xFFFEE440),
            textPrimary = Color(0xFFE2F9FF),
            textSecondary = Color(0xFF8BA3B8),
            border = Color(0x5500F5D4)
        ),
        DayoraColorPalette(
            id = "sunset",
            nameEn = "Sunset",
            nameFa = "غروب آفتاب",
            isDark = true,
            background = Color(0xFF180A19),
            backgroundGradientEnd = Color(0xFF331426),
            surface = Color(0xCC261322),
            surfaceVariant = Color(0xFF3A1D33),
            primary = Color(0xFFF97316),
            secondary = Color(0xFFA855F7),
            accent = Color(0xFFFB923C),
            textPrimary = Color(0xFFFFF7ED),
            textSecondary = Color(0xFFD6B4B8),
            border = Color(0x44F97316)
        ),
        DayoraColorPalette(
            id = "forest",
            nameEn = "Forest",
            nameFa = "جنگل",
            isDark = true,
            background = Color(0xFF0D1710),
            backgroundGradientEnd = Color(0xFF1A2B1D),
            surface = Color(0xCC162418),
            surfaceVariant = Color(0xFF213524),
            primary = Color(0xFF65A30D),
            secondary = Color(0xFF4ADE80),
            accent = Color(0xFFBEF264),
            textPrimary = Color(0xFFF7FEE7),
            textSecondary = Color(0xFF9EB39C),
            border = Color(0x3365A30D)
        ),
        DayoraColorPalette(
            id = "luxury_gold",
            nameEn = "Luxury Gold",
            nameFa = "طلایی لوکس",
            isDark = true,
            background = Color(0xFF090806),
            backgroundGradientEnd = Color(0xFF1B160D),
            surface = Color(0xCC16130D),
            surfaceVariant = Color(0xFF262015),
            primary = Color(0xFFD4AF37),
            secondary = Color(0xFFF5D77F),
            accent = Color(0xFFFFE699),
            textPrimary = Color(0xFFFFFBEB),
            textSecondary = Color(0xFFC2B59A),
            border = Color(0x55D4AF37)
        )
    )

    val styles: List<VisualStylePreset> = listOf(
        VisualStylePreset("bold", "Masculine / Bold", "جسور و قدرتمند", 14, "luxury_gold", "Sharp contrast & crisp geometry", "کنتراست بالا و خطوط دقیق"),
        VisualStylePreset("elegant", "Feminine / Elegant", "ظریف و شیک", 24, "rose_pink", "Soft curves & luminous warmth", "انحنای نرم و گرمای لطیف"),
        VisualStylePreset("minimal", "Minimal / Professional", "مینیمال و حرفه‌ای", 16, "minimal_white", "Clean balance & focus", "سادگی و تمرکز حرفه‌ای"),
        VisualStylePreset("playful", "Cute / Playful", "فانتزی و شاد", 28, "sunset", "Bouncy cards & bright accents", "کارت‌های شاد و رنگ‌های زنده"),
        VisualStylePreset("gaming", "Gaming / Neon", "گیمینگ و نئون", 12, "cyber_neon", "Electric glow & dark contrast", "درخشش نئون و کنتراست تاریک"),
        VisualStylePreset("nature", "Nature / Calm", "طبیعی و آرامش‌بخش", 20, "forest", "Organic tones & gentle rhythm", "رنگ‌های طبیعی و آرام")
    )

    fun byId(id: String): DayoraColorPalette = all.firstOrNull { it.id == id } ?: all.first()

    fun custom(primary: Long, secondary: Long, bg: Long, surface: Long): DayoraColorPalette {
        val bgColor = Color(bg)
        val isDark = (bgColor.red * 0.299f + bgColor.green * 0.587f + bgColor.blue * 0.114f) < 0.5f
        return DayoraColorPalette(
            id = "custom",
            nameEn = "Custom Theme",
            nameFa = "تم سفارشی",
            isDark = isDark,
            background = bgColor,
            backgroundGradientEnd = Color(surface),
            surface = Color(surface).copy(alpha = 0.88f),
            surfaceVariant = Color(surface),
            primary = Color(primary),
            secondary = Color(secondary),
            accent = Color(secondary),
            textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A),
            textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569),
            border = Color(primary).copy(alpha = 0.3f)
        )
    }
}
