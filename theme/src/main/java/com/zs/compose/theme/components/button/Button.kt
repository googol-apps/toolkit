package com.zs.compose.theme.components.button

import android.util.Log
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.StyleState
import androidx.compose.foundation.style.animate
import androidx.compose.foundation.style.disabled
import androidx.compose.foundation.style.focused
import androidx.compose.foundation.style.hovered
import androidx.compose.foundation.style.pressed
import androidx.compose.foundation.style.rememberStyleResolver
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.zs.compose.foundation.SignalWhite
import com.zs.compose.foundation.Slot
import com.zs.compose.foundation.style.LocalStyleResolver
import com.zs.compose.foundation.style.Style
import com.zs.compose.foundation.style.properties.background
import com.zs.compose.foundation.style.properties.border
import com.zs.compose.foundation.style.properties.contentColor
import com.zs.compose.foundation.style.properties.elevation
import com.zs.compose.foundation.style.properties.minSize
import com.zs.compose.foundation.style.properties.padding
import com.zs.compose.foundation.style.properties.scale
import com.zs.compose.foundation.style.properties.shape
import com.zs.compose.foundation.style.properties.textStyle
import com.zs.compose.theme.Shapes
import com.zs.compose.theme.button.BasicButton
import com.zs.compose.theme.colors
import com.zs.compose.theme.shapes
import com.zs.compose.theme.typography
import com.zs.compose.foundation.style.none

@OptIn(ExperimentalFoundationStyleApi::class)
object Button {

    // ── Size & spacing (flip with orientation) ──────────────────────────────
    val MinSize = DpSize(40.dp, 40.dp)

    val ContentPadding = PaddingValues(6.dp)

    // Gap between icon and label. Stacked layouts usually want a tighter gap.
    val HorizontalIconSpacing = 8.dp
    val VerticalIconSpacing = 4.dp

    // ── Elevation per state ─────────────────────────────────────────────────
    val DefaultElevation = 0.dp
    val HoveredElevation = 3.dp
    val FocusedElevation = 4.dp
    val PressedElevation = 6.dp
    val DisabledElevation = 0.dp

    // ── Disabled ────────────────────────────────────────────────────────────
    private const val DisabledContainerAlpha = 0.12f
    private const val DisabledContentAlpha = 0.38f

    private const val PressedScale = 1.1f         // optional press feedback
    private const val FocussedScale = 1.05f
    private const val HoveredScale = 1.05f

    val filledButtonStyle: Style = {
        minSize(MinSize)
        padding(ContentPadding)
        elevation(DefaultElevation)
        background(colors.accent)
        shape(shapes.xSmall)
        Log.d("Button", "color: ${colors.onAccent} {${colors.onAccent == Color.SignalWhite}}")
        contentColor(colors.onAccent)
        textStyle(typography.body1)

        disabled {
            animate {
                background(colors.accent.copy(DisabledContainerAlpha).compositeOver(colors.background))
                contentColor(colors.onAccent.copy(0.7f).compositeOver(colors.background))
            }
        }


        pressed {
            animate(){
                background(colors.accent)
                scale(PressedScale)
                shape(shapes.medium)
                elevation(PressedElevation)
                border(2.dp, colors.onAccent)
            }
        }

        hovered {
            animate(){
                scale(HoveredScale)
                shape(shapes.small)
                elevation(HoveredElevation)
                border(1.dp, colors.onAccent)
            }
        }

        focused {
            animate(){
                scale(FocussedScale)
                shape(shapes.small)
                elevation(FocusedElevation)
                border(1.dp, colors.onAccent)
            }
        }
    }

    @Composable
    inline operator fun invoke(
        noinline onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        orientation: Orientation = Orientation.Horizontal,
        spacing: Dp = 0.dp,
        style: Style = filledButtonStyle,
        interactions: MutableInteractionSource? = null,
        crossinline icon: @Composable () -> Unit = {},
        crossinline label: @Composable () -> Unit,
    ) {
        val resolver = rememberStyleResolver(style, MutableStyleState.none)
        BasicButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            orientation = orientation,
            spacing = if (orientation == Orientation.Horizontal) HorizontalIconSpacing else VerticalIconSpacing,
            resolver = resolver,
            interactions = interactions,
            // Content contract expected by IconLabelMeasurePolicy: icon first, then label.
            content = {
                CompositionLocalProvider(LocalStyleResolver provides resolver){
                    icon()
                    label()
                }
            },
        )
    }
}