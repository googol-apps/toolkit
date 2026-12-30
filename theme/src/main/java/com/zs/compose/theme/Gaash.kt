package com.zs.compose.theme

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import com.zs.compose.theme.common.NoIndication
import com.zs.compose.theme.components.rememberTextSelectionColors

/**
 * Provides theme values and styling for composable content.
 *
 * Access the current theme through [colors], [typography], [shapes], and [motion],
 * or use [invoke] to provide custom values to a composable hierarchy.
 */
object Gaash {

    /** The current [Colors] provided by the theme. */
    val colors: Colors
        @Composable @ReadOnlyComposable get() = LocalColors.current

    /** The current [Typography] provided by the theme. */
    val typography: Typography
        @Composable @ReadOnlyComposable get() = LocalTypography.current

    /** The current [Shapes] provided by the theme. */
    val shapes: Shapes
        @Composable @ReadOnlyComposable get() = LocalShapes.current

    /**
     * The current [Motion] configuration provided by the theme.
     *
     * See the [Material motion guidelines](https://m3.material.io/styles/motion/overview/how-it-works).
     */
    val motion: Motion
        @Composable @ReadOnlyComposable get() = LocalMotion.current

    /**
     * Applies the Gaash theme to [content].
     *
     * Theme values are inherited from the current hierarchy unless overridden.
     *
     * @param colors Color scheme used by the theme.
     * @param shapes Shapes used by components.
     * @param motionScheme Motion configuration for animations.
     * @param indication Visual feedback for interactions. Defaults to [NoIndication].
     * @param typography Text styles used by components.
     * @param content Composable content to which the theme is applied.
     */
    @OptIn(ExperimentalSharedTransitionApi::class)
    @Composable
    operator fun invoke(
        colors: Colors = Gaash.colors,
        shapes: Shapes = Gaash.shapes,
        motionScheme: Motion = Motion.expressive(),
        indication: Indication = Indication.NoIndication,
        typography: Typography = Gaash.typography,
        content: @Composable () -> Unit
    ) {
        CompositionLocalProvider(
            LocalColors provides colors,
            LocalIndication provides indication,
            LocalMotion provides motionScheme,
            LocalShapes provides shapes,
            LocalTextSelectionColors provides rememberTextSelectionColors(colors),
            LocalTypography provides typography,
            content = content
        )
    }
}