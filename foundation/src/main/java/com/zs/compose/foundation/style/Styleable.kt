package com.zs.compose.foundation.style

import androidx.compose.foundation.style.CommonStyle
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi // adjust to your actual package
import androidx.compose.foundation.style.StyleResolver
import androidx.compose.ui.Modifier
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo

/**
 * Project-wide alias for the foundation style type, so call sites don't
 * depend on the experimental name and a rename or swap stays a one-line change.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
typealias Style = CommonStyle

/**
 * Applies styling resolved by [resolver] to this element.
 *
 * The resolver is re-read whenever it changes (by `equals`), so pass a stable
 * or `remember`ed instance to avoid needless node updates.
 */
@ExperimentalFoundationStyleApi
fun Modifier.styleable(resolver: StyleResolver): Modifier = this then StyleableElement(resolver)

/**
 * Stateless, immutable description of the modifier. Compose diffs elements
 * on each recomposition and only touches the node when [equals] says the
 * element changed.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
private class StyleableElement(
    val resolver: StyleResolver,
) : ModifierNodeElement<StyleableNode>() {

    /** Called once, when the modifier first enters the composition. */
    override fun create(): StyleableNode = StyleableNode(resolver)

    /** Called when the element changed but the node can be reused. */
    override fun update(node: StyleableNode) {
        node.invalidate(resolver)
    }

    /** Identity of the element: only [resolver] affects the output. */
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is StyleableElement) return false
        return resolver == other.resolver
    }

    override fun hashCode(): Int = resolver.hashCode()

    /** Shows up in Layout Inspector and tooling. */
    override fun InspectorInfo.inspectableProperties() {
        name = "styleable"
        properties["resolver"] = resolver
    }
}