package com.zs.compose.theme.common

import androidx.compose.foundation.Indication
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zs.compose.theme.Colors
import kotlin.math.ln


/**
 * Returns this surface color with a tonal [tint] overlay for the given [elevation].
 *
 * Higher elevations get a more opaque tint, so surfaces look raised without shadows.
 * Follows the Material 3 tonal elevation curve.
 */
fun Color.atTonalElevation(tint: Color, elevation: Dp): Color {
    if (elevation == 0.dp) return this
    val alpha = ((4.5f * ln(elevation.value + 1)) + 2f) / 100f
    return tint.copy(alpha = alpha).compositeOver(this)
}

/** An indication that produces no visual feedback. */
companion val Indication.NoIndication = object : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        object : Modifier.Node() {}

    override fun equals(other: Any?) = other === this
    override fun hashCode() = -1
}