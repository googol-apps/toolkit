@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.zs.compose.foundation.style

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.style.Breadth
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.Fill
import androidx.compose.foundation.style.MutableStyleState
import androidx.compose.foundation.style.StyleResolver
import androidx.compose.foundation.style.StyleState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isUnspecified
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.setOutline
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.modifier.ModifierLocalMap
import androidx.compose.ui.modifier.modifierLocalMapOf
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.invalidateMeasurement
import androidx.compose.ui.node.invalidateSemantics
import androidx.compose.ui.node.observeReads
import androidx.compose.ui.node.requireDensity
import androidx.compose.ui.node.requireGraphicsContext
import androidx.compose.ui.node.requireLayoutDirection
import androidx.compose.ui.node.requireView
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.shape
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.constrainHeight
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.takeOrElse
import com.zs.compose.foundation.R
import com.zs.compose.foundation.style.properties.StyleBackgroundProperty
import com.zs.compose.foundation.style.properties.StyleBlurRadiusProperty
import com.zs.compose.foundation.style.properties.StyleBorderProperty
import com.zs.compose.foundation.style.properties.StyleContentColorProperty
import com.zs.compose.foundation.style.properties.StyleElevationProperty
import com.zs.compose.foundation.style.properties.StyleForegroundProperty
import com.zs.compose.foundation.style.properties.StyleHeightProperty
import com.zs.compose.foundation.style.properties.StyleMarginProperty
import com.zs.compose.foundation.style.properties.StyleMaxSizeProperty
import com.zs.compose.foundation.style.properties.StyleMinSizeProperty
import com.zs.compose.foundation.style.properties.StyleNoiseProperty
import com.zs.compose.foundation.style.properties.StylePaddingProperty
import com.zs.compose.foundation.style.properties.StyleScaleProperty
import com.zs.compose.foundation.style.properties.StyleShapeProperty
import com.zs.compose.foundation.style.properties.StyleTextStyleProperty
import com.zs.compose.foundation.style.properties.StyleTranslateProperty
import com.zs.compose.foundation.style.properties.StyleWidthProperty
import kotlinx.coroutines.CoroutineScope
import androidx.compose.foundation.interaction.InteractionSource as Interactions
import androidx.compose.ui.modifier.ModifierLocalModifierNode as Provider
import androidx.compose.ui.node.DelegatingNode as Node
import androidx.compose.ui.node.DrawModifierNode as Draw
import androidx.compose.ui.node.LayoutModifierNode as Layout
import androidx.compose.ui.node.ObserverModifierNode as Observer
import androidx.compose.ui.node.SemanticsModifierNode as Semantics

private const val TAG = "StyleableNode"
private val NoOpsStyleState = MutableStyleState(null)

/**
 * Reflective handle to Compose's internal StyleResolverNode constructor.
 *
 * WARNING: This relies on internal APIs and may break between Compose releases.
 * Release builds also need the R8 keep rule from the header of this file.
 * TODO - Replace with a public API if one becomes available.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
private val ResolverNode by lazy {
    // Resolve the internal constructor once and reuse it for all node instances.
    // Reflection is isolated here so any future Compose incompatibility fails
    // during initialization with a clear error message.
    // [CHANGED #6] runCatching + getOrElse keeps the original exception as the cause.
    // Before, `error(...)` threw a new exception and the real reason was lost.
    runCatching {
        val clazz = Class.forName(
            "androidx.compose.foundation.style.StyleResolverNode"
        )

        // Expected constructor:
        // StyleResolverNode(StyleResolver, CoroutineScope)
        val constructor = clazz.getDeclaredConstructor(
            StyleResolver::class.java, CoroutineScope::class.java
        )

        // Internal constructor is not publicly accessible.
        constructor.isAccessible = true

        constructor
    }.getOrElse { cause ->
        throw IllegalStateException(
            "Failed to resolve Compose internal StyleResolverNode constructor.", cause
        )
    }
}

//
private inline fun StyleResolver(
    style: Style,
    source: Interactions?,
    state: StyleState?
): StyleResolver {
    // At most one of the two may be supplied.
    require(source == null || state == null) {
        "Pass either src or state, not both."
    }
    return StyleResolver(
        style,
        state ?: if (source == null) NoOpsStyleState else MutableStyleState(source)
    )
}

// Each flag describes the work required when a property changes:
// - DIRTY_MEASURE: Padding or size changed, requiring re-measurement and placement.
// - DIRTY_DRAW: Fill, border, or shape changed, requiring a redraw.
// - DIRTY_SEMANTICS: Exposed semantics changed, requiring a rebuild.
// - DIRTY_LAYER: Layer properties (elevation, etc.) changed, requiring reapplication.
private const val DIRTY_MEASURE = 1 shl 0
private const val DIRTY_DRAW = 1 shl 1
private const val DIRTY_SEMANTICS = 1 shl 2
private const val DIRTY_LAYER = 1 shl 3

@OptIn(ExperimentalFoundationStyleApi::class)
internal class StyleableNode(
    style: Style,
    source: Interactions?,
    state: StyleState?
) : Node(), Draw, Observer, Provider, Semantics, Layout {

    override val shouldAutoInvalidate: Boolean = false
    override val providedValues: ModifierLocalMap = modifierLocalMapOf(LocalTextStyle, LocalContentColor)

    // attribs
    private lateinit var layer: GraphicsLayer
    private val resolver = StyleResolver(style, source, state)
    private var loader: DelegatableNode? = null
    private var dimensions = Size.Unspecified

    //
    private var source: Interactions? = null
    fun update(style: Style, src: Interactions?, state: StyleState?) {
        // At most one of the two may be supplied.
        require(src == null || state == null) {
            "Pass either src or state, not both."
        }

        // Picks the state to resolve against. Must run before `source` is reassigned.
        // Resolve first, then remember the source for the next comparison.
        val newState = when {
            state != null -> state
            src == null -> NoOpsStyleState
            // Same source: keep the existing state and its flags.
            src === source -> resolver.styleState
            // New source: it needs its own state.
            else -> MutableStyleState(src)
        }
        source = src

        // Hand the new inputs to the resolver.
        resolver.style = style
        resolver.styleState = newState

        // Re-read the properties. Before attach, onAttach() does this.
        if (isAttached) observeReads(observer)
    }

    //
    override fun onAttach() {
        resolver.onRemembered()
        loader = delegate(ResolverNode.newInstance(resolver, coroutineScope) as DelegatableNode)
        layer = requireGraphicsContext().createGraphicsLayer()
        observeReads(observer)
    }

    override fun onDetach() {
        loader?.let { undelegate(it) }
        loader = null
        resolver.onForgotten()
        dimensions = Size.Unspecified
        requireGraphicsContext().releaseGraphicsLayer(layer)
    }

    // properties
    private var margin = PaddingValues.Zero
    private var width = Breadth.None
    private var height = Breadth.None
    private var minSize = DpSize.Zero
    private var maxSize = DpSize.Unspecified
    private var padding = PaddingValues.Zero

    // draw
    private var shape = RectangleShape
    private var background: Fill = Fill.None
    private var foreground: Fill = Fill.None
    private var elevation: Dp = Dp.Unspecified
    private var border: BorderStroke? = null
    private var blur: Float = 0f
    private var scale: Offset = Offset(1f, 1f) // offset is the container for scale.
    private var translate = DpOffset.Zero // offset is the container for translate.
    private var noise = 0f // between 0 and 1, 0 off and 1 full intensity.

    /**
     * Read block for [observeReads]. Any state read inside it triggers
     * [onObservedReadsChanged].
     */
    private val observer: () -> Unit = reads@{
        Log.d(TAG, "observer: ")
        // Phase 1: read every property first, so a change to any of them re-runs this block.
        val newBackground = resolver[StyleBackgroundProperty]
        val newForeground = resolver[StyleForegroundProperty]
        val newShape = resolver[StyleShapeProperty]
        val newElevation = resolver[StyleElevationProperty]
        val newBorder = resolver[StyleBorderProperty]
        val newBlur = resolver[StyleBlurRadiusProperty]
        val newScale = resolver[StyleScaleProperty]
        val newTranslate = resolver[StyleTranslateProperty]
        val newNoise = resolver[StyleNoiseProperty]
        val newMargin = resolver[StyleMarginProperty]
        val newWidth = resolver[StyleWidthProperty]
        val newHeight = resolver[StyleHeightProperty]
        val newMinSize = resolver[StyleMinSizeProperty]
        val newMaxSize = resolver[StyleMaxSizeProperty]
        val newPadding = resolver[StylePaddingProperty]

        // Phase 2: compare against the stored values and collect the effects needed.
        var flags = 0
        if (shape != newShape) flags = flags or DIRTY_SEMANTICS // draw: the fills follow the shape
        if (margin != newMargin || padding != newPadding || width != newWidth || height != newHeight || minSize != newMinSize || maxSize != newMaxSize) flags =
            flags or DIRTY_MEASURE
        if (elevation != newElevation || newScale != scale || newTranslate != translate) flags =
            flags or DIRTY_LAYER
        if (background != newBackground || foreground != newForeground || border != newBorder || noise != newNoise) flags =
            flags or DIRTY_DRAW

        // clean resources
        if (newNoise == 0f) cachedNoiseEffectBrush = null

        // Commit the new values.
        background = newBackground
        foreground = newForeground
        elevation = newElevation
        border = newBorder
        scale = newScale
        translate = newTranslate
        noise = newNoise
        margin = newMargin
        height = newHeight
        width = newWidth
        minSize = newMinSize
        maxSize = newMaxSize
        padding = newPadding

        if (shape != newShape) {
            shape = newShape
            invalidateOutline()
        }

        if (flags == 0) return@reads
        Log.d(TAG, "observer: invalidating")

        // Phase 3: apply. Layer first, because the draw pass reads what it builds.
        if (flags and DIRTY_DRAW != 0) invalidateDraw()
        if (flags and DIRTY_LAYER != 0) invalidateLayer()
        if (flags and DIRTY_MEASURE != 0) invalidateMeasurement()
        if (flags and DIRTY_SEMANTICS != 0) invalidateSemantics()
        val newTextStyle = resolver[StyleTextStyleProperty]
        val newContentColor = resolver[StyleContentColorProperty]
        Snapshot.withoutReadObservation {
            provide(LocalTextStyle, newTextStyle)
            provide(LocalContentColor, newContentColor)
        }
    }

    // TODO: Remove this workaround once the draw invalidation bug is fixed.
    private var drawWorkaroundInvalidationTick by mutableIntStateOf(0)
    private fun invalidateDraw() {
        // Bump without read observation. `++` reads the value before writing it, and this is
        // called from inside `observeReads(observer)`. Tracking that read would make the observer
        // re-run on every bump with nothing changed. Int overflow wraps around on its own.
        Snapshot.withoutReadObservation { ++drawWorkaroundInvalidationTick }
    }

    /**
     * Pushes the cheap layer properties (shadow elevation) onto [layer].
     *
     * These are applied on the render side, so changing them re-renders the layer without
     * re-recording its content. Anything that changes *what* is drawn belongs in the draw path.
     *
     * NOTE: [layer] wraps only the placed child (see [measure]), so the shadow and the clip
     * follow the child's bounds, not the padded box that the fills and border cover. If the
     * shadow should surround the whole box, the layer would have to wrap it instead.
     */
    private fun invalidateLayer() {
        Log.d(TAG, "invalidateLayer: ")

        // Transform-related properties.
        layer.scaleX = scale.x
        layer.scaleY = scale.y

        // Non-rectangular shapes require layer clipping.
        layer.clip = shape != RectangleShape

        with(requireDensity()) {

            // Pixel-backed layer properties.
            layer.shadowElevation = elevation.takeOrElse { 0.dp }.toPx()

            layer.translationX = translate.x.toPx()
            layer.translationY = translate.y.toPx()
        }
    }

    private var outline: Outline? = null
    private fun invalidateOutline() {
        // Guard: nothing to build before the first measure, or after detach, when the layer
        // is already released.
        val size = dimensions
        if (!isAttached || size.isUnspecified) return

        // Build from the live values.
        val outline = shape.createOutline(size, requireLayoutDirection(), requireDensity())

        // Apply to the layer. This is the only place that writes the layer's outline.
        layer.setOutline(outline)
        // Clip only for non-rectangular shapes. A rectangular layer is already bounded by its size.
        layer.clip = shape != RectangleShape
        this.outline = outline
    }

    override fun onLayoutDirectionChange() = invalidateOutline()
    override fun onDensityChange() = invalidateOutline()
    override fun onObservedReadsChanged() = observeReads(observer)
    override fun SemanticsPropertyReceiver.applySemantics() { this.shape = this@StyleableNode.shape }

    // draw
    // TODO: Draw using `dimensions` (the measured box size) instead of the child's intrinsic size.
    //  The intrinsic size ignores padding and margin, so anything sized from it can spill into them.
    //  Example: when text is larger than the content area and is ellipsized, it should be cut off at
    //  the content edge (box minus padding). Today it is laid out against the unpadded size, so the
    //  ellipsis can land inside the padding area instead of before it.
    // cached properties
    private var cachedNoiseEffectBrush: ShaderBrush? = null
    private var cachedBorderStroke: Stroke? = null
    override fun ContentDrawScope.draw() {
        Log.d(TAG, "draw: $dimensions size: $size")
        // CHECK: confirm the color still animates in a minified release build. R8 shouldn't remove
        // a snapshot state getter, but I haven't verified that.
        @Suppress("UNUSED_VARIABLE") val tick = drawWorkaroundInvalidationTick
        // Background: behind the content. Nothing is drawn for Fill.None.
        // CHECK: `drawRect` ignores the shape. Use `drawOutline` with the cached outline if
        // the fills should follow it.
        when (val bg = background) {
            is Fill.Color -> drawRect(bg.color)
            is Fill.Brush -> drawRect(bg.brush)
            else -> {}
        }

        // Apply Texture Effects
        // If noise is enabled, we overlay the noise texture using the Overlay blend mode.
        // This adds fine-grained grain/texture to both the background and the content,
        // increasing visual depth without relying on high-resolution assets.
        if (noise != 0f) {
            val brush =
                cachedNoiseEffectBrush ?: ShaderBrush(requireView().resources, R.drawable.noise)
            cachedNoiseEffectBrush = brush // cache
            Log.d(TAG, "draw - noise: $noise")
            drawRect(brush, alpha = noise, blendMode = BlendMode.Hardlight)
        }

        // Content: the element's own drawing, in between the two fills.
        this@draw.drawContent()

        // Draw Border/Outline
        // We draw the border last. We use a Stroke style with double thickness (borderWidthPx * 2)
        // because drawOutline centered on the path clips half of the stroke width inside/outside.
        val border = border
        if (border != null) {
            val widthPx = border.width.toPx()
            val style = cachedBorderStroke ?: Stroke(widthPx * 2)
            val outline = outline
            if (outline != null) drawOutline(outline, style = style, brush = border.brush)
        }

        // Foreground: on top of the content. Same rules as the background.
        when (val bg = foreground) {
            is Fill.Color -> drawRect(bg.color)
            is Fill.Brush -> drawRect(bg.brush)
            else -> {}
        }
    }

    // here update margin, padding, size, default size. etc.
    // margin  -> space outside the box (only adds to the layout size)
    // padding -> increment to the size (grows the box and the child, layer and outline cover it)
    //
    // Boxes, outside -> inside:
    //
    //  ┌──────────────────────── layout: what the parent sees ────────────────────────┐
    //  │ margin                                                                        │
    //  │   ┌──────────────────── box: layer + outline cover this ───────────────────┐ │
    //  │   │ padding                                                                 │ │
    //  │   │   ┌───────────── content: size / minSize / maxSize apply here ───────┐ │ │
    //  │   │   │                                                                   │ │ │
    //  │   │   │                      contentWidth x contentHeight                 │ │ │
    //  │   │   │                                                                   │ │ │
    //  │   │   └───────────────────────────────────────────────────────────────────┘ │ │
    //  │   └─────────────────────────────────────────────────────────────────────────┘ │
    //  └───────────────────────────────────────────────────────────────────────────────┘
    //
    //  layout = margin + box        box = padding + content
    //
    // Measure flow (horizontal axis shown, vertical works the same):
    //
    //  parent constraints ........ |<-------------------- max -------------------->|
    //  1-2. minus margin ......... |  m |<--------------- inner ---------------->| m |
    //  3.   minus padding ........ |  m |  p |<--------- content -------->| p |  m |
    //  4.   resolve size ......... contentWidth   (fixed if min == max, else natural size
    //                                              clamped to [minSize, maxSize])
    //  5.   add padding .......... boxWidth    = contentWidth + pHorizontal
    //                                           (clamped to the inner constraints)
    //  5.   measure child ........ Constraints.fixed(boxWidth, boxHeight)
    //  6.   add margin ........... layoutWidth = boxWidth + horizontal
    //                                           (clamped to the parent constraints)
    //  7.   outline .............. boxWidth x boxHeight  (padding included)
    //  8.   place ................ at (margin.left, margin.top) with the layer
    //
    // Example: parent max = 400, margin = 8 per side, padding = 16 per side, width = 100
    //
    //    inner       = 400 - 16       = 384    (after margin)
    //    content max = 384 - 32       = 352    (after padding)
    //    contentWidth                 = 100    (from width)
    //    boxWidth    = 100 + 32       = 132    (layer and outline are this wide)
    //    layoutWidth = 132 + 16       = 148    (what the parent sees)
    //
    //    |8|        132 (box)        |8|
    //       |16|  100 (content) |16|
    override fun MeasureScope.measure(measurable: Measurable, constraints: Constraints): MeasureResult {
        // 1. Resolve and validate margin.
        val lMargin = margin.calculateLeftPadding(layoutDirection)
        val tMargin = margin.calculateTopPadding()
        val rMargin = margin.calculateRightPadding(layoutDirection)
        val bMargin = margin.calculateBottomPadding()

        require((lMargin >= 0.dp) and (tMargin >= 0.dp) and (rMargin >= 0.dp) and (bMargin >= 0.dp)) {
            "Margin must be non-negative"
        }

        // Resolve and validate padding.
        val lPadding = padding.calculateLeftPadding(layoutDirection)
        val tPadding = padding.calculateTopPadding()
        val rPadding = padding.calculateRightPadding(layoutDirection)
        val bPadding = padding.calculateBottomPadding()

        require((lPadding >= 0.dp) and (tPadding >= 0.dp) and (rPadding >= 0.dp) and (bPadding >= 0.dp)) {
            "Padding must be non-negative"
        }

        val left = lMargin.roundToPx()
        val top = tMargin.roundToPx()
        val horizontal = left + rMargin.roundToPx()
        val vertical = top + bMargin.roundToPx()

        // Padding is only a size increment, so only the totals are needed.
        val pHorizontal = lPadding.roundToPx() + rPadding.roundToPx()
        val pVertical = tPadding.roundToPx() + bPadding.roundToPx()

        // 2. Space left for the box after margin (offset also clamps at zero).
        val inner = constraints.offset(-horizontal, -vertical)

        // 3. Apply min/max/width/height to the space left after padding, one axis at a time.
        // The result's minWidth/maxWidth fields carry that axis's min/max.
        val content = inner.offset(-pHorizontal, -pVertical)
        val w = resolveAxis(content.minWidth, content.maxWidth, minSize.width, maxSize.width, width)
        val h = resolveAxis(
            content.minHeight, content.maxHeight, minSize.height, maxSize.height, height
        )

        // 4. Size before padding: the fixed size when min == max, otherwise the child's natural size.
        val contentWidth = if (w.minWidth == w.maxWidth) w.maxWidth
        else measurable.maxIntrinsicWidth(h.maxWidth).coerceIn(w.minWidth, w.maxWidth)
        val contentHeight =
            if (h.minWidth == h.maxWidth) h.maxWidth // height's min/max, carried in the width slots
            else measurable.maxIntrinsicHeight(contentWidth).coerceIn(h.minWidth, h.maxWidth)

        // 5. Measure the child at size + padding.
        val boxWidth = (contentWidth + pHorizontal).coerceIn(inner.minWidth, inner.maxWidth)
        val boxHeight = (contentHeight + pVertical).coerceIn(inner.minHeight, inner.maxHeight)
        val placeable = measurable.measure(Constraints.fixed(boxWidth, boxHeight))

        // 6. Final size = child (size + padding) + margin, limited by the parent.
        val layoutWidth = constraints.constrainWidth(placeable.width + horizontal)
        val layoutHeight = constraints.constrainHeight(placeable.height + vertical)

        // 7. Invalidate the cached outline only when the child's size changed.
        val size = Size(placeable.width.toFloat(), placeable.height.toFloat())
        if (size != dimensions) {
            dimensions = size
            invalidateOutline()
        }

        // 8. Place the child at the margin offset on the reusable layer.
        return layout(layoutWidth, layoutHeight) {
            placeable.placeWithLayer(left, top, layer = layer)
        }
    }
}