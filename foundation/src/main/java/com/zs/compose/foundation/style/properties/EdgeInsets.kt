package com.zs.compose.foundation.style.properties

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.takeOrElse

/**
 * Padding-like insets for the four edges of a layout, packed into one [ULong].
 *
 * ```
 * [63......48][47........32][31.......16][15.......0]
 *   start(16)      top(16)      end(16)     bottom(16)
 * ```
 *
 * Each edge is non-negative, quarter-dp fixed point (rounded to nearest).
 * 0xFFFF = [Dp.Unspecified], 0xFFFE = [Dp.Infinity].
 * Finite values above 16383.25.dp are clamped.
 */
@JvmInline
@Immutable
internal value class EdgeInsets(val packed: ULong) {

    @Stable val start: Dp get() = decode(48)
    @Stable val top: Dp get() = decode(32)
    @Stable val end: Dp get() = decode(16)
    @Stable val bottom: Dp get() = decode(0)

    /** True only if all four edges are specified. */
    val isFullySpecified: Boolean
        get() = start.isSpecified && top.isSpecified &&
                end.isSpecified && bottom.isSpecified

    fun copy(
        start: Dp = this.start,
        top: Dp = this.top,
        end: Dp = this.end,
        bottom: Dp = this.bottom,
    ) = EdgeInsets(start, top, end, bottom)

    /** Replaces each unspecified edge with the matching edge of [other]. */
    fun takeOrElse(other: EdgeInsets) = EdgeInsets(
        start.takeOrElse { other.start },
        top.takeOrElse { other.top },
        end.takeOrElse { other.end },
        bottom.takeOrElse { other.bottom },
    )

    override fun toString() =
        "EdgeInsets(start=$start, top=$top, end=$end, bottom=$bottom)"

    private fun decode(shift: Int): Dp =
        when (val bits = (packed shr shift).toInt() and 0xFFFF) {
            UNSPECIFIED_BITS -> Dp.Unspecified
            INFINITY_BITS -> Dp.Infinity
            else -> Dp(bits / SCALE)
        }

    companion {
        @Stable val Zero get() = EdgeInsets(0uL)
        @Stable val Unspecified get() = EdgeInsets(ULong.MAX_VALUE)
    }
}

private const val SCALE = 4f
private const val UNSPECIFIED_BITS = 0xFFFF
private const val INFINITY_BITS = 0xFFFE
private const val MAX_FINITE_BITS = 0xFFFD

private fun encode(value: Dp): ULong {
    val v = value.value
    val bits = when {
        v.isNaN() -> UNSPECIFIED_BITS
        else -> {
            require(v >= 0f) { "EdgeInsets must be non-negative, was $value" }
            if (v == Float.POSITIVE_INFINITY) INFINITY_BITS
            else (v * SCALE + 0.5f).toInt().coerceAtMost(MAX_FINITE_BITS)
        }
    }
    return bits.toULong()
}

@Stable
internal fun EdgeInsets(
    start: Dp = Dp.Unspecified,
    top: Dp = Dp.Unspecified,
    end: Dp = Dp.Unspecified,
    bottom: Dp = Dp.Unspecified,
) = EdgeInsets(
    (encode(start) shl 48) or
            (encode(top) shl 32) or
            (encode(end) shl 16) or
            encode(bottom)
)

@Stable
internal fun EdgeInsets(all: Dp) = EdgeInsets(all, all, all, all)

@Stable
internal fun EdgeInsets(horizontal: Dp, vertical: Dp) =
    EdgeInsets(horizontal, vertical, horizontal, vertical)

/** Left inset, resolving [start]/[end] against [layoutDirection]. */
@Stable
internal fun EdgeInsets.calculateLeftInset(layoutDirection: LayoutDirection) =
    if (layoutDirection == LayoutDirection.Ltr) start else end

/** Top inset (direction-independent). */
@Stable
internal fun EdgeInsets.calculateTopInset() = top

/** Right inset, resolving [start]/[end] against [layoutDirection]. */
@Stable
internal fun EdgeInsets.calculateRightInset(layoutDirection: LayoutDirection) =
    if (layoutDirection == LayoutDirection.Ltr) end else start

/** Bottom inset (direction-independent). */
@Stable
internal fun EdgeInsets.calculateBottomInset() = bottom
