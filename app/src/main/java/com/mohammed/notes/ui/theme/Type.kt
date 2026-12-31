package com.mohammed.notes.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.mohammed.notes.R

/**
 * IBM Plex Sans Arabic (SIL Open Font License 1.1). One family draws both scripts, so
 * Arabic, English and mixed lines share the same weight and rhythm on every device.
 */
private val Plex = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

private fun style(
    weight: FontWeight,
    size: TextUnit,
    line: TextUnit,
    spacing: TextUnit = 0.sp
) = TextStyle(
    fontFamily = Plex,
    fontWeight = weight,
    fontSize = size,
    lineHeight = line,
    letterSpacing = spacing
)

/** Every size is sp so the system font scale is respected; layout adapts around the text. */
val Typography = Typography(
    displayLarge = style(FontWeight.Bold, 52.sp, 58.sp, (-1.2).sp),
    displayMedium = style(FontWeight.Bold, 40.sp, 46.sp, (-0.9).sp),
    displaySmall = style(FontWeight.Bold, 28.sp, 35.sp, (-0.5).sp),
    headlineLarge = style(FontWeight.Medium, 30.sp, 36.sp),
    headlineMedium = style(FontWeight.Bold, 26.sp, 32.sp, (-0.3).sp),
    headlineSmall = style(FontWeight.Bold, 23.sp, 29.sp, (-0.3).sp),
    titleLarge = style(FontWeight.SemiBold, 18.sp, 24.sp, (-0.1).sp),
    titleMedium = style(FontWeight.SemiBold, 16.sp, 22.sp),
    titleSmall = style(FontWeight.SemiBold, 13.sp, 18.sp),
    bodyLarge = style(FontWeight.Normal, 17.sp, 27.sp),
    bodyMedium = style(FontWeight.Normal, 14.5.sp, 21.sp),
    bodySmall = style(FontWeight.Normal, 13.sp, 18.sp),
    labelLarge = style(FontWeight.SemiBold, 14.5.sp, 20.sp),
    labelMedium = style(FontWeight.Medium, 12.5.sp, 16.sp),
    labelSmall = style(FontWeight.Medium, 11.5.sp, 16.sp)
)

/**
 * The same ladder with metrics that suit Arabic: letter-spacing is zeroed so joined
 * letterforms are never pulled apart, and line boxes grow so ascenders, descenders and
 * diacritics keep their air. [NotesTheme] applies this when the app locale is Arabic.
 */
val Typography.forArabic: Typography
    get() = copy(
        displayLarge = displayLarge.withArabicMetrics(),
        displayMedium = displayMedium.withArabicMetrics(),
        displaySmall = displaySmall.withArabicMetrics(),
        headlineLarge = headlineLarge.withArabicMetrics(),
        headlineMedium = headlineMedium.withArabicMetrics(),
        headlineSmall = headlineSmall.withArabicMetrics(),
        titleLarge = titleLarge.withArabicMetrics(),
        titleMedium = titleMedium.withArabicMetrics(),
        titleSmall = titleSmall.withArabicMetrics(),
        bodyLarge = bodyLarge.withArabicMetrics(),
        bodyMedium = bodyMedium.withArabicMetrics(),
        bodySmall = bodySmall.withArabicMetrics(),
        labelLarge = labelLarge.withArabicMetrics(),
        labelMedium = labelMedium.withArabicMetrics(),
        labelSmall = labelSmall.withArabicMetrics(),
    )

private const val ArabicLineHeightFactor = 1.12f

private fun TextStyle.withArabicMetrics() = copy(
    letterSpacing = 0.sp,
    lineHeight = lineHeight * ArabicLineHeightFactor
)
