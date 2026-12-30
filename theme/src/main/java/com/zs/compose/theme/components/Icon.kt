package com.zs.compose.theme.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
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
import com.zs.compose.foundation.style.PropertyReader
import com.zs.compose.foundation.style.reader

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
private val DefaultIconSizeModifier = Modifier.size(20.dp)

/**
 * Displays an icon using the given [painter].
 *
 * Reads no `CompositionLocal`s; when [tint] is [Color.Unspecified], it falls back to
 * [PropertyReader.contentColor] via [Modifier.reader], leaving the painter's original colors
 * unchanged if that is also unspecified.
 *
 * Applies [modifier] to the root [Box] before style resolution, default sizing (`20.dp` when
 * the painter's intrinsic size is unspecified or infinite), [ContentScale.Fit] painting, and
 * semantics. When [contentDescription] is non-null, exposes [Role.Image] semantics with that
 * description; otherwise leaves the icon unannotated for decorative use.
 *
 * @param contentDescription Accessibility label for meaningful icons, or `null` for decorative icons.
 * @param modifier Modifier applied to the root [Box] around the painted icon.
 * @param tint Tint applied via [ColorFilter.tint]; use [Color.Unspecified] to inherit or leave untinted.
 */
@Composable
private inline fun BasicIcon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    val reader = remember { PropertyReader() }

    // Shadow `tint` so the colorFilter cache keys on the resolved color rather than the raw argument.
    // Falls back to inherited content color, or null to preserve the painter's original colors.
    val tint = tint.takeOrElse { reader.contentColor }
    val colorFilter =
        remember(tint) { if (tint == Color.Unspecified) null else ColorFilter.tint(tint) }

    // Expose meaningful icons to accessibility services; decorative icons
    // have no additional semantics.
    val semantics =
        if (contentDescription != null) {
            Modifier.semantics {
                this.contentDescription = contentDescription
                this.role = Role.Image
            }
        } else {
            Modifier
        }

    // Append reader(reader) after the caller's modifier so providers inside modifier stay visible to it.
    // Default size applies only when intrinsic bounds are unspecified or infinite; Fit preserves aspect ratio.
    Box(
        modifier
            .reader(reader)
            .toolingGraphicsLayer()
            .defaultSizeFor(painter)
            .paint(painter, colorFilter = colorFilter, contentScale = ContentScale.Fit)
            .then(semantics)
    )
}

@Composable
private fun Icon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) = BasicIcon(
    painter, contentDescription, modifier, tint
)

/**
 * Displays a raster icon from the given [bitmap].
 *
 * Wraps [bitmap] in a remembered [BitmapPainter] and delegates to [BasicIcon]. Reads no
 * `CompositionLocal`s; an unspecified [tint] falls back to [PropertyReader.contentColor] via
 * [Modifier.reader].
 *
 * Applies [modifier] to the root [Box] before style resolution, default sizing, painting, and
 * semantics. Exposes [Role.Image] semantics when [contentDescription] is non-null; omits
 * semantics when `null` (decorative).
 *
 * @param contentDescription Accessibility label for meaningful icons, or `null` for decorative icons.
 * @param modifier Modifier applied to the root [Box] around the icon.
 * @param tint Tint applied to the icon; use [Color.Unspecified] to inherit or leave untinted.
 */
@Composable
public fun Icon(
    bitmap: ImageBitmap,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    // Key on bitmap so unrelated recompositions (e.g. tint changes) reuse the same painter.
    val painter = remember(bitmap) { BitmapPainter(bitmap) }
    BasicIcon(
        painter = painter,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

/**
 * Displays a vector icon from the given [imageVector].
 *
 * Converts [imageVector] with [rememberVectorPainter] and delegates to [BasicIcon]. Reads no
 * `CompositionLocal`s; an unspecified [tint] falls back to [PropertyReader.contentColor] via
 * [Modifier.reader].
 *
 * Applies [modifier] to the root [Box] before style resolution, default sizing, painting, and
 * semantics. Exposes [Role.Image] semantics when [contentDescription] is non-null; omits
 * semantics when `null` (decorative).
 *
 * @param contentDescription Accessibility label for meaningful icons, or `null` for decorative icons.
 * @param modifier Modifier applied to the root [Box] around the icon.
 * @param tint Tint applied to the icon; use [Color.Unspecified] to inherit or leave untinted.
 */
@Composable
public fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
) {
    BasicIcon(
        painter = rememberVectorPainter(imageVector),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

