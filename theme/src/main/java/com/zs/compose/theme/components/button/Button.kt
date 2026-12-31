@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.zs.compose.theme.components.button

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.animate
import androidx.compose.foundation.style.disabled
import androidx.compose.foundation.style.focused
import androidx.compose.foundation.style.hovered
import androidx.compose.foundation.style.pressed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zs.compose.foundation.style.Style
import com.zs.compose.foundation.style.properties.background
import com.zs.compose.foundation.style.properties.border
import com.zs.compose.foundation.style.properties.contentColor
import com.zs.compose.foundation.style.properties.elevation
import com.zs.compose.foundation.style.properties.foreground
import com.zs.compose.foundation.style.properties.minSize
import com.zs.compose.foundation.style.properties.padding
import com.zs.compose.foundation.style.properties.shape
import com.zs.compose.foundation.style.properties.textStyle
import com.zs.compose.foundation.style.styleable
import com.zs.compose.theme.colors
import com.zs.compose.theme.common.IconLabelMeasurePolicy
import com.zs.compose.theme.motion
import com.zs.compose.theme.shapes
import com.zs.compose.theme.typography


@OptIn(ExperimentalFoundationStyleApi::class)
@Composable
@PublishedApi
internal fun BasicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: Style = {},
    enabled: Boolean = true,
    orientation: Orientation = Orientation.Horizontal,
    spacing: Dp = 0.dp,
    interactions: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    // Measure policy: arranges the content items along the orientation with the given gap.
    // Recreated only when either input changes.
    val policy = remember(orientation, spacing) { IconLabelMeasurePolicy(orientation, spacing) }

    // Interaction and style state: use the caller's source if given, otherwise own one.
    // The style state listens to the source and mirrors `enabled`, so the style can react to both.
    val finalInteractions = interactions ?: remember(::MutableInteractionSource)
    val state = remember(finalInteractions) { MutableStyleState(finalInteractions) }.also {
        it.isEnabled = enabled
    }
    Layout(
        content = content,
        measurePolicy = policy,
        modifier = modifier
            // Visuals: the style reads `state` for pressed/hovered/enabled changes.
            .styleable(state, style)
            // Behavior: click handling with button semantics. `indication = null` because the
            // style draws the state feedback itself; the same source keeps both in sync.
            .clickable(
                enabled = enabled,
                onClick = onClick,
                role = Role.Button,
                interactionSource = finalInteractions,
                indication = null,
            ),
    )
}

object Button {

    // ── Disabled ────────────────────────────────────────────────────────────
    private const val DisabledContainerAlpha = 0.12f
    private const val DisabledContentAlpha = 0.38f

    // Gap between icon and label. Stacked layouts usually want a tighter gap.
    val HorizontalIconSpacing = 8.dp
    val VerticalIconSpacing = 4.dp

    val filledButtonStyle: Style = {
        minSize(40.dp, 40.dp)
        padding(horizontal = 8.dp, vertical = 4.dp)
        textStyle(typography.label2)
        shape(shapes.xSmall)
        background(colors.accent)
        contentColor(colors.onAccent)
        elevation(0.dp)

        disabled {
            animate() {
                foreground(Color.Black.copy(0.2f))
            }
        }

        pressed {
            animate() {
                shape(CircleShape)
                elevation(6.dp)
                background(colors.accent)
                border(1.dp, colors.onAccent)
            }
        }

        hovered {
            animate(){
                shape(shapes.large)
                elevation(12.dp)
                border(1.dp, colors.onAccent)
            }
        }

        focused {
            animate(){
                shape(shapes.large)
                elevation(12.dp)
                border(1.dp, colors.onAccent)
            }
        }
    }

    @Composable
    inline operator fun invoke(
        noinline onClick: () -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        crossinline icon: (@Composable () -> Unit) = {},
        crossinline label: @Composable () -> Unit = {},
        style: Style = filledButtonStyle,
        orientation: Orientation = Orientation.Horizontal,
        spacing: Dp = 8.dp,
        interactions: MutableInteractionSource? = null,
    ) {
        BasicButton(
            onClick = onClick,
            modifier = modifier,
            enabled = enabled,
            orientation = orientation,
            spacing = if (orientation == Orientation.Horizontal) HorizontalIconSpacing else VerticalIconSpacing,
            style = style,
            interactions = interactions,
            // Content contract expected by IconLabelMeasurePolicy: icon first, then label.
            content = {
                icon()
                label()
            },
        )
    }
}