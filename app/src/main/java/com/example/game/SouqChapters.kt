package com.example.game

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class Season(@StringRes val labelResId: Int) {
    SUMMER(R.string.season_summer),
    AUTUMN(R.string.season_autumn),
    SPRING(R.string.season_spring),
    WINTER(R.string.season_winter)
}

enum class TimeOfDay(@StringRes val labelResId: Int) {
    DAY(R.string.time_day),
    NIGHT(R.string.time_night)
}

enum class ChapterId(
    val order: Int,
    val startLevel: Int,
    val endLevel: Int,
    val season: Season,
    val defaultTime: TimeOfDay,
    @StringRes val cityNameResId: Int,
    @StringRes val countryNameResId: Int,
    @StringRes val stampTitleResId: Int
) {
    BAGHDAD(
        order = 1,
        startLevel = 1,
        endLevel = 5,
        season = Season.SUMMER,
        defaultTime = TimeOfDay.DAY,
        cityNameResId = R.string.city_baghdad,
        countryNameResId = R.string.country_iraq,
        stampTitleResId = R.string.stamp_baghdad
    ),
    MARRAKESH(
        order = 2,
        startLevel = 6,
        endLevel = 10,
        season = Season.AUTUMN,
        defaultTime = TimeOfDay.NIGHT,
        cityNameResId = R.string.city_marrakesh,
        countryNameResId = R.string.country_morocco,
        stampTitleResId = R.string.stamp_marrakesh
    ),
    CAIRO(
        order = 3,
        startLevel = 11,
        endLevel = 15,
        season = Season.SPRING,
        defaultTime = TimeOfDay.DAY,
        cityNameResId = R.string.city_cairo,
        countryNameResId = R.string.country_egypt,
        stampTitleResId = R.string.stamp_cairo
    ),
    DAMASCUS(
        order = 4,
        startLevel = 16,
        endLevel = 20,
        season = Season.WINTER,
        defaultTime = TimeOfDay.NIGHT,
        cityNameResId = R.string.city_damascus,
        countryNameResId = R.string.country_syria,
        stampTitleResId = R.string.stamp_damascus
    );

    fun itemNameRes(item: SouqItem): Int = when (this) {
        BAGHDAD -> when (item) {
            SouqItem.DATES -> R.string.item_baghdad_dates
            SouqItem.SPICES -> R.string.item_baghdad_spices
            SouqItem.TEA -> R.string.item_baghdad_tea
            SouqItem.POMEGRANATE -> R.string.item_baghdad_pomegranate
            SouqItem.LANTERN -> R.string.item_baghdad_lantern
        }
        MARRAKESH -> when (item) {
            SouqItem.DATES -> R.string.item_marrakesh_tagine
            SouqItem.SPICES -> R.string.item_marrakesh_argan
            SouqItem.TEA -> R.string.item_marrakesh_mint_tea
            SouqItem.POMEGRANATE -> R.string.item_marrakesh_orange
            SouqItem.LANTERN -> R.string.item_marrakesh_lantern
        }
        CAIRO -> when (item) {
            SouqItem.DATES -> R.string.item_cairo_mango
            SouqItem.SPICES -> R.string.item_cairo_kahk
            SouqItem.TEA -> R.string.item_cairo_hibiscus
            SouqItem.POMEGRANATE -> R.string.item_cairo_lotus
            SouqItem.LANTERN -> R.string.item_cairo_lantern
        }
        DAMASCUS -> when (item) {
            SouqItem.DATES -> R.string.item_damascus_jasmine
            SouqItem.SPICES -> R.string.item_damascus_baklava
            SouqItem.TEA -> R.string.item_damascus_salep
            SouqItem.POMEGRANATE -> R.string.item_damascus_soap
            SouqItem.LANTERN -> R.string.item_damascus_rosewater
        }
    }

    fun palette(timeOfDay: TimeOfDay): ChapterPalette {
        val isNight = timeOfDay == TimeOfDay.NIGHT
        return when (this) {
            BAGHDAD -> if (!isNight) {
                ChapterPalette(
                    skyTop = Color(0xFFFFF8E8),
                    skyMid = Color(0xFFFBF0D9),
                    skyBottom = Color(0xFFF3E2C4),
                    halo = Color(0xFFFDE6A8),
                    archFill = Color(0xFFF1E0C4),
                    awningA = Color(0xFFE6A58A),
                    awningB = Color(0xFFFFF4E2),
                    accent = Color(0xFFD98766),
                    badgeBg = Color(0xFFFCE9C5),
                    onBackdrop = Color(0xFF4A3830),
                    particle = Color(0xFFF5C96B),
                    isNight = false
                )
            } else {
                ChapterPalette(
                    skyTop = Color(0xFF2F3452),
                    skyMid = Color(0xFF424163),
                    skyBottom = Color(0xFF5C4B68),
                    halo = Color(0xFFEBC98A),
                    archFill = Color(0xFF393954),
                    awningA = Color(0xFFBA7968),
                    awningB = Color(0xFFE9D8C6),
                    accent = Color(0xFFE9B872),
                    badgeBg = Color(0xFFF8E6C4),
                    onBackdrop = Color(0xFFFFF6E8),
                    particle = Color(0xFFFFE7A3),
                    isNight = true
                )
            }
            MARRAKESH -> if (!isNight) {
                ChapterPalette(
                    skyTop = Color(0xFFFFF2EB),
                    skyMid = Color(0xFFFBE2D2),
                    skyBottom = Color(0xFFF2CCB7),
                    halo = Color(0xFFF8C6A8),
                    archFill = Color(0xFFEFC6B1),
                    awningA = Color(0xFFD97D6E),
                    awningB = Color(0xFFFFF0E6),
                    accent = Color(0xFFC96A5C),
                    badgeBg = Color(0xFFFAD8C8),
                    onBackdrop = Color(0xFF4A3830),
                    particle = Color(0xFFE4845C),
                    isNight = false
                )
            } else {
                ChapterPalette(
                    skyTop = Color(0xFF3A2D46),
                    skyMid = Color(0xFF52384F),
                    skyBottom = Color(0xFF734756),
                    halo = Color(0xFFF1B896),
                    archFill = Color(0xFF44314A),
                    awningA = Color(0xFFB56666),
                    awningB = Color(0xFFECD5C9),
                    accent = Color(0xFFE7A27A),
                    badgeBg = Color(0xFFF8DDD2),
                    onBackdrop = Color(0xFFFFF2EA),
                    particle = Color(0xFFF4A882),
                    isNight = true
                )
            }
            CAIRO -> if (!isNight) {
                ChapterPalette(
                    skyTop = Color(0xFFF3FBF8),
                    skyMid = Color(0xFFE7F5F0),
                    skyBottom = Color(0xFFD7EAE3),
                    halo = Color(0xFFFDE6EA),
                    archFill = Color(0xFFD2E5DC),
                    awningA = Color(0xFF8ABBA3),
                    awningB = Color(0xFFFFF8EE),
                    accent = Color(0xFF6FA38A),
                    badgeBg = Color(0xFFDDF0E5),
                    onBackdrop = Color(0xFF3E3A36),
                    particle = Color(0xFFF4A9B8),
                    isNight = false
                )
            } else {
                ChapterPalette(
                    skyTop = Color(0xFF283E4C),
                    skyMid = Color(0xFF35515E),
                    skyBottom = Color(0xFF48646C),
                    halo = Color(0xFFCAE9DD),
                    archFill = Color(0xFF304652),
                    awningA = Color(0xFF6C9A8E),
                    awningB = Color(0xFFE6EFEA),
                    accent = Color(0xFF9ACBB8),
                    badgeBg = Color(0xFFDCEEE6),
                    onBackdrop = Color(0xFFF3FBF8),
                    particle = Color(0xFFF7C3CF),
                    isNight = true
                )
            }
            DAMASCUS -> if (!isNight) {
                ChapterPalette(
                    skyTop = Color(0xFFF2F5FA),
                    skyMid = Color(0xFFE6ECF5),
                    skyBottom = Color(0xFFD7DFEE),
                    halo = Color(0xFFFFFFFF),
                    archFill = Color(0xFFD1DAE9),
                    awningA = Color(0xFF8FA2C2),
                    awningB = Color(0xFFFDFBFF),
                    accent = Color(0xFF748AB0),
                    badgeBg = Color(0xFFE1E8F5),
                    onBackdrop = Color(0xFF3E3D4B),
                    particle = Color(0xFFFFFFFF),
                    isNight = false
                )
            } else {
                ChapterPalette(
                    skyTop = Color(0xFF242D47),
                    skyMid = Color(0xFF313D5E),
                    skyBottom = Color(0xFF444F72),
                    halo = Color(0xFFDCE6FF),
                    archFill = Color(0xFF2B3552),
                    awningA = Color(0xFF6E7FA8),
                    awningB = Color(0xFFE5EAF5),
                    accent = Color(0xFFAABBE0),
                    badgeBg = Color(0xFFE1E8F7),
                    onBackdrop = Color(0xFFF5F8FF),
                    particle = Color(0xFFEAF2FF),
                    isNight = true
                )
            }
        }
    }

    companion object {
        fun forLevel(levelNumber: Int): ChapterId {
            return entries.firstOrNull { levelNumber in it.startLevel..it.endLevel } ?: BAGHDAD
        }

        fun byOrder(order: Int): ChapterId {
            return entries.firstOrNull { it.order == order } ?: BAGHDAD
        }
    }
}

data class ChapterPalette(
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val halo: Color,
    val archFill: Color,
    val awningA: Color,
    val awningB: Color,
    val accent: Color,
    val badgeBg: Color,
    val onBackdrop: Color,
    val particle: Color,
    val isNight: Boolean
)
