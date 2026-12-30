@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.zs.compose.theme

import androidx.compose.foundation.style.CommonStyleScope
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp

private val DefaultLineHeightStyle =
    LineHeightStyle(alignment = LineHeightStyle.Alignment.Center, trim = LineHeightStyle.Trim.None)

internal val DefaultTextStyle = TextStyle.Default.copy(
    platformStyle = PlatformTextStyle(includeFontPadding = false),
    lineHeightStyle = DefaultLineHeightStyle
)

/**
 * Defines the typography styles used by [AppTheme].
 *
 * Provides 15 text styles across five roles: display, headline, title, body,
 * and label. Each role has three sizes, from largest (1) to smallest (3).
 *
 * Use [copy] to create a modified typography configuration.
 */
@Immutable
class Typography internal constructor(
    val display1: TextStyle,
    val display2: TextStyle,
    val display3: TextStyle,
    val headline1: TextStyle,
    val headline2: TextStyle,
    val headline3: TextStyle,
    val title1: TextStyle,
    val title2: TextStyle,
    val title3: TextStyle,
    val body1: TextStyle,
    val body2: TextStyle,
    val body3: TextStyle,
    val label1: TextStyle,
    val label2: TextStyle,
    val label3: TextStyle,
) {

    constructor(
        defaultFontFamily: FontFamily = FontFamily.Default,
        display1: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 57.sp,
            lineHeight = 64.0.sp,
            letterSpacing = -0.2.sp
        ),
        display2: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 45.sp,
            lineHeight = 52.0.sp,
            letterSpacing = 0.0.sp
        ),
        display3: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 36.sp,
            lineHeight = 44.0.sp,
            letterSpacing = 0.0.sp
        ),
        headline1: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 32.sp,
            lineHeight = 40.0.sp,
            letterSpacing = 0.0.sp
        ),
        headline2: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 28.sp,
            lineHeight = 36.0.sp,
            letterSpacing = 0.0.sp
        ),
        headline3: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 24.sp,
            lineHeight = 32.0.sp,
            letterSpacing = 0.0.sp
        ),
        title1: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 22.sp,
            lineHeight = 28.0.sp,
            letterSpacing = 0.0.sp
        ),
        title2: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.0.sp,
            letterSpacing = 0.2.sp
        ),
        title3: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.0.sp,
            letterSpacing = 0.1.sp
        ),
        body1: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.0.sp,
            letterSpacing = 0.5.sp
        ),
        body2: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.0.sp,
            letterSpacing = 0.2.sp
        ),
        body3: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.0.sp,
            letterSpacing = 0.4.sp
        ),
        label1: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.0.sp,
            letterSpacing = 0.1.sp
        ),
        label2: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.0.sp,
            letterSpacing = 0.5.sp
        ),
        label3: TextStyle = DefaultTextStyle.copy(
            fontFamily = defaultFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.0.sp,
            letterSpacing = 0.5.sp
        )
    ) : this(
        display1 = display1,
        display2 = display2,
        display3 = display3,
        headline1 = headline1,
        headline2 = headline2,
        headline3 = headline3,
        title1 = title1,
        title2 = title2,
        title3 = title3,
        body1 = body1,
        body2 = body2,
        body3 = body3,
        label1 = label1,
        label2 = label2,
        label3 = label3
    )

    /** Returns a copy of this Typography, optionally overriding some of the values. */
    fun copy(
        display1: TextStyle = this.display1,
        display2: TextStyle = this.display2,
        display3: TextStyle = this.display3,
        headline1: TextStyle = this.headline1,
        headline2: TextStyle = this.headline2,
        headline3: TextStyle = this.headline3,
        title1: TextStyle = this.title1,
        title2: TextStyle = this.title2,
        title3: TextStyle = this.title3,
        body1: TextStyle = this.body1,
        body2: TextStyle = this.body2,
        body3: TextStyle = this.body3,
        label1: TextStyle = this.label1,
        label2: TextStyle = this.label2,
        label3: TextStyle = this.label3,
    ) = Typography(
        display1 = display1,
        display2 = display2,
        display3 = display3,
        headline1 = headline1,
        headline2 = headline2,
        headline3 = headline3,
        title1 = title1,
        title2 = title2,
        title3 = title3,
        body1 = body1,
        body2 = body2,
        body3 = body3,
        label1 = label1,
        label2 = label2,
        label3 = label3
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Typography) return false

        if (display1 != other.display1) return false
        if (display2 != other.display2) return false
        if (display3 != other.display3) return false
        if (headline1 != other.headline1) return false
        if (headline2 != other.headline2) return false
        if (headline3 != other.headline3) return false
        if (title1 != other.title1) return false
        if (title2 != other.title2) return false
        if (title3 != other.title3) return false
        if (body1 != other.body1) return false
        if (body2 != other.body2) return false
        if (body3 != other.body3) return false
        if (label1 != other.label1) return false
        if (label2 != other.label2) return false
        if (label3 != other.label3) return false
        return true
    }

    override fun hashCode(): Int {
        var result = display1.hashCode()
        result = 31 * result + display2.hashCode()
        result = 31 * result + display3.hashCode()
        result = 31 * result + headline1.hashCode()
        result = 31 * result + headline2.hashCode()
        result = 31 * result + headline3.hashCode()
        result = 31 * result + title1.hashCode()
        result = 31 * result + title2.hashCode()
        result = 31 * result + title3.hashCode()
        result = 31 * result + body1.hashCode()
        result = 31 * result + body2.hashCode()
        result = 31 * result + body3.hashCode()
        result = 31 * result + label1.hashCode()
        result = 31 * result + label2.hashCode()
        result = 31 * result + label3.hashCode()
        return result
    }

    override fun toString(): String {
        return "Typography(display1=$display1, display2=$display2, display3=$display3, headline1=$headline1, headline2=$headline2, headline3=$headline3, title1=$title1, title2=$title2, title3=$title3, body1=$body1, body2=$body2, body3=$body3, label1=$label1, label2=$label2, label3=$label3)"
    }
}

/** Provides the current typography configuration to the composition. */
internal val LocalTypography = staticCompositionLocalOf { Typography() }

/** The current typography configuration provided by [AppTheme]. */
val CommonStyleScope.typography
    get() = LocalTypography.currentValue