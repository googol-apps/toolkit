package com.zs.compose.theme

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.style.CommonStyleScope
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp


/**
 * Defines the corner shapes used by [AppTheme].
 *
 * Shapes can be customised globally through the theme or overridden per component.
 *
 * @param xSmall Extra-small shape (4.dp).
 * @param small Small shape (8.dp).
 * @param medium Medium shape (12.dp).
 * @param large Large shape (16.dp).
 * @param xLarge Extra-large shape (28.dp).
 */
@Immutable
class Shapes(
    // Shapes None and Full are omitted as None is a RectangleShape and Full is a CircleShape.
    val xSmall: CornerBasedShape = RoundedCornerShape(4.0.dp),
    val small: CornerBasedShape = RoundedCornerShape(8.0.dp),
    val medium: CornerBasedShape = RoundedCornerShape(12.0.dp),
    val large: CornerBasedShape = RoundedCornerShape(16.0.dp),
    val xLarge: CornerBasedShape = RoundedCornerShape(28.0.dp),
) {
    /** Returns a copy of this Shapes, optionally overriding some of the values. */
    fun copy(
        xSmall: CornerBasedShape = this.xSmall,
        small: CornerBasedShape = this.small,
        medium: CornerBasedShape = this.medium,
        large: CornerBasedShape = this.large,
        xLarge: CornerBasedShape = this.xLarge,
    ): Shapes = Shapes(
        xSmall = xSmall,
        small = small,
        medium = medium,
        large = large,
        xLarge = xLarge,
    )

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Shapes) return false
        if (xSmall != other.xSmall) return false
        if (small != other.small) return false
        if (medium != other.medium) return false
        if (large != other.large) return false
        if (xLarge != other.xLarge) return false
        return true
    }

    override fun hashCode(): Int {
        var result = xSmall.hashCode()
        result = 31 * result + small.hashCode()
        result = 31 * result + medium.hashCode()
        result = 31 * result + large.hashCode()
        result = 31 * result + xLarge.hashCode()
        return result
    }

    override fun toString(): String {
        return "Shapes(extraSmall=$xSmall, small=$small, medium=$medium, large=$large, extraLarge=$xLarge)"
    }
}

/** CompositionLocal used to specify the default shapes for the surfaces. */
internal val LocalShapes = staticCompositionLocalOf { Shapes() }

@OptIn(ExperimentalFoundationStyleApi::class)
val CommonStyleScope.shapes get() = LocalShapes.currentValue