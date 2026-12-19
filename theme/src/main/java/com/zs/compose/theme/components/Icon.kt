@file:OptIn(ExperimentalFoundationStyleApi::class)
@file:Suppress("NOTHING_TO_INLINE")

package com.zs.compose.theme.components

import androidx.compose.foundation.layout.size
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.paint
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.graphics.toolingGraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.zs.compose.foundation.Slot
import com.zs.compose.foundation.style.LocalStyleResolver
import com.zs.compose.foundation.style.contentColor
import com.zs.compose.theme.LocalColors

private fun Modifier.defaultSizeFor(painter: Painter) =
    this.then(
        if (painter.intrinsicSize == Size.Unspecified || painter.intrinsicSize.isInfinite()) {
            DefaultIconSizeModifier
        } else {
            Modifier
        }
    )

private fun Size.isInfinite() = width.isInfinite() && height.isInfinite()

// Default icon size, for icons with no intrinsic size information
private val DefaultIconSizeModifier = Modifier.size(22.dp)


// TODO: Replace the current implementation with raw drawing via a graphics layer and explore using a color producer.

/**
 * Displays a [Painter] as an icon, tinted with the current content color by default.
 *
 * Reads [LocalStyleResolver] and [LocalColors]. The tint resolves in this order: the explicit
 * [tint] argument, then [LocalStyleResolver.current]'s `contentColor`, then
 * [LocalColors.current]'s `onBackground`. Leave [tint] as [Color.Unspecified] to use the
 * inherited color; if the resolved color is still [Color.Unspecified], no [ColorFilter] is
 * applied and the painter keeps its original colors.
 *
 * The [modifier] is applied to the underlying [Slot] before default sizing, painting, and
 * semantics. When [painter]'s intrinsic size is [Size.Unspecified] or infinite on both axes, a
 * default size of `22.dp` is used unless overridden by [modifier].
 *
 * The tint resolves in this order: the explicit [tint] argument, then the content color of the
 * enclosing style (via `LocalStyleResolver`), then the theme's `onBackground` color.
 * Pass a specified color to override it, or leave [tint] as [Color.Unspecified] to use the
 * inherited color.
 *
 * @param contentDescription Text read aloud by screen readers to describe the icon. Pass `null`
 * for purely decorative icons, or when a parent already provides the description (for example a
 * button with its own label).
 * @param tint The color applied to the icon. [Color.Unspecified] means "use the inherited
 * content color".
 */
@Composable
public fun Icon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    // Resolve the effective tint: explicit value > style's content color > theme default.
    // Shadows the parameter on purpose so the rest of the function uses the resolved value.
    val tint = tint.takeOrElse { LocalStyleResolver.current?.contentColor ?: LocalColors.current.onBackground }

    // Skip creating a ColorFilter when no tint applies, so the painter keeps its original colors.
    // Remembered so the filter is only rebuilt when the tint changes.
    val colorFilter =
        remember(tint) { if (tint == Color.Unspecified) null else ColorFilter.tint(tint) }

    // Only expose the icon to accessibility services when a description is provided.
    // Decorative icons (null description) are left out of the semantics tree.
    val semantics =
        if (contentDescription != null) {
            Modifier.semantics {
                this.contentDescription = contentDescription
                this.role = Role.Image
            }
        } else {
            Modifier
        }

    // Slot is the underlying layout node. The modifier chain applies, in order:
    // - the caller's modifier,
    // - tooling support for graphics layers,
    // - a default size taken from the painter's intrinsic size (overridable by the caller),
    // - the painting itself, scaled to fit while preserving aspect ratio,
    // - the accessibility semantics.
    Slot(
        modifier
            .toolingGraphicsLayer()
            .defaultSizeFor(painter)
            .paint(painter, colorFilter = colorFilter, contentScale = ContentScale.Fit)
            .then(semantics)
    )
}

/**
 * Displays an [ImageBitmap] as an icon, tinted with the current content color by default.
 *
 * Wraps [bitmap] in a remembered [BitmapPainter] and delegates to the [Painter] overload of
 * [Icon]. Reads [LocalStyleResolver] and [LocalColors] for tint resolution, applies [modifier]
 * to the underlying [Slot] ahead of painting and semantics, and exposes [Role.Image] semantics
 * only when [contentDescription] is non-null.
 *
 * @param contentDescription Text read aloud by screen readers to describe the icon, or `null`
 * for purely decorative icons.
 * @param tint The color applied to the icon, defaulting to [Color.Unspecified] to use the
 * inherited content color.
 */
@Composable
public inline fun Icon(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val painter = remember (bitmap) { BitmapPainter(bitmap) }
    Icon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

/**
 * Displays an [ImageVector] as an icon, tinted with the current content color by default.
 *
 * Converts [imageVector] with [rememberVectorPainter] and delegates to the [Painter] overload of
 * [Icon]. Reads [LocalStyleResolver] and [LocalColors] for tint resolution, applies [modifier]
 * to the underlying [Slot] ahead of default sizing, painting, and semantics, and exposes
 * [Role.Image] semantics only when [contentDescription] is non-null.
 *
 * @param contentDescription Text read aloud by screen readers to describe the icon, or `null`
 * for purely decorative icons.
 * @param tint The color applied to the icon, defaulting to [Color.Unspecified] to use the
 * inherited content color.
 */
@Composable
public inline fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    Icon(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}






