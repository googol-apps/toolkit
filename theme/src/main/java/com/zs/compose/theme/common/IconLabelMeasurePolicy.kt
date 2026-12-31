package com.zs.compose.theme.common

import android.util.Log
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth

/**
 * Measures button content: 0, 1 or 2 children, by convention `[icon, label]`.
 *
 * ```
 * 0 -> empty, sized to min constraints
 * 1 -> [ x ] centred
 * 2 -> Horizontal: [icon] <sp> [label]    (mirrored in RTL)
 *      Vertical:   [icon] / <sp> / [label] (RTL-agnostic)
 * ```
 *
 * @param orientation Main axis, used only when there are two children.
 * @param spacing Gap between icon and label, used only when there are two children.
 */
internal class IconLabelMeasurePolicy(
    private val orientation: Orientation,
    private val spacing: Dp,
) : MeasurePolicy {

    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints,
    ): MeasureResult {
        require(measurables.size <= 2) { "Button supports at most 2 children (icon, label)." }

        if (measurables.isEmpty()) {
            return layout(constraints.minWidth, constraints.minHeight) {}
        }

        // Leaves Constraints.Infinity untouched.
        fun Int.minusBounded(used: Int): Int =
            if (this == Constraints.Infinity) this else (this - used).coerceAtLeast(0)

        // The container handles min constraints by centring the content.
        val loose = constraints.copy(minWidth = 0, minHeight = 0)

        if (measurables.size == 1) {
            val p = measurables[0].measure(loose)
            val width = constraints.constrainWidth(p.width)
            val height = constraints.constrainHeight(p.height)
            return layout(width, height) {
                p.placeRelative((width - p.width) / 2, (height - p.height) / 2)
            }
        }

        val horizontal = orientation == Orientation.Horizontal
        val gap = spacing.roundToPx()

        // Icon takes its natural size first; the label gets the leftover main-axis space.
        val icon = measurables[0].measure(loose)
        val label = measurables[1].measure(
            if (horizontal) loose.copy(maxWidth = loose.maxWidth.minusBounded(icon.width + gap))
            else loose.copy(maxHeight = loose.maxHeight.minusBounded(icon.height + gap))
        )

        val contentWidth =
            if (horizontal) icon.width + gap + label.width else maxOf(icon.width, label.width)
        val contentHeight =
            if (horizontal) maxOf(icon.height, label.height) else icon.height + gap + label.height

        val width = constraints.constrainWidth(contentWidth)
        val height = constraints.constrainHeight(contentHeight)

        Log.d("ButtonMeasure", "constraints=$constraints icon=${icon.width}x${icon.height} label=${label.width}x${label.height}")

        return layout(width, height) {
            val startX = (width - contentWidth) / 2
            val startY = (height - contentHeight) / 2

            if (horizontal) {
                icon.placeRelative(startX, startY + (contentHeight - icon.height) / 2)
                label.placeRelative(
                    startX + icon.width + gap,
                    startY + (contentHeight - label.height) / 2,
                )
            } else {
                icon.placeRelative(startX + (contentWidth - icon.width) / 2, startY)
                label.placeRelative(
                    startX + (contentWidth - label.width) / 2,
                    startY + icon.height + gap,
                )
            }
        }
    }

    // ── Intrinsics ──

    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int,
    ): Int = intrinsicWidth(measurables, height, spacing.roundToPx()) { minIntrinsicWidth(it) }

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int,
    ): Int = intrinsicWidth(measurables, height, spacing.roundToPx()) { maxIntrinsicWidth(it) }

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int,
    ): Int = intrinsicHeight(measurables, width, spacing.roundToPx()) { minIntrinsicHeight(it) }

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int,
    ): Int = intrinsicHeight(measurables, width, spacing.roundToPx()) { maxIntrinsicHeight(it) }

    private inline fun intrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int,
        gap: Int,
        widthOf: IntrinsicMeasurable.(height: Int) -> Int,
    ): Int {
        if (measurables.isEmpty()) return 0
        if (measurables.size == 1) return measurables[0].widthOf(height)
        val (icon, label) = measurables

        if (orientation == Orientation.Horizontal) {
            return icon.widthOf(height) + gap + label.widthOf(height)
        }

        // Vertical: the icon takes its height first, the label gets the rest.
        val iconHeight = icon.maxIntrinsicHeight(Constraints.Infinity).coerceAtMost(height)
        val labelHeight =
            if (height == Constraints.Infinity) height
            else (height - iconHeight - gap).coerceAtLeast(0)
        return maxOf(icon.widthOf(iconHeight), label.widthOf(labelHeight))
    }

    private inline fun intrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int,
        gap: Int,
        heightOf: IntrinsicMeasurable.(width: Int) -> Int,
    ): Int {
        if (measurables.isEmpty()) return 0
        if (measurables.size == 1) return measurables[0].heightOf(width)
        val (icon, label) = measurables

        if (orientation == Orientation.Vertical) {
            return icon.heightOf(width) + gap + label.heightOf(width)
        }

        // Horizontal: the icon takes its width first, the label gets the rest.
        val iconWidth = icon.maxIntrinsicWidth(Constraints.Infinity).coerceAtMost(width)
        val labelWidth =
            if (width == Constraints.Infinity) width
            else (width - iconWidth - gap).coerceAtLeast(0)
        return maxOf(icon.heightOf(iconWidth), label.heightOf(labelWidth))
    }
}