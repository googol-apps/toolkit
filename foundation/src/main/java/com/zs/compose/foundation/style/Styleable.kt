package com.zs.compose.foundation.style

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.style.CommonStyle
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.StyleState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.modifier.modifierLocalOf
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.text.TextStyle

/**
 * Project-wide alias for the foundation style type, so call sites don't
 * depend on the experimental name and a rename or swap stays a one-line change.
 */
@OptIn(ExperimentalFoundationStyleApi::class)
typealias Style = CommonStyle

internal val LocalTextStyle = modifierLocalOf<TextStyle?> { null }
internal val LocalContentColor = modifierLocalOf { Color.Unspecified }

/** Element that creates and updates a [StyleableNode]. */
@OptIn(ExperimentalFoundationStyleApi::class)
private class StyleableElement(
    private val style: Style, private val source: InteractionSource?, private val state: StyleState?
) : ModifierNodeElement<StyleableNode>() {

    override fun create() = StyleableNode(style, source, state)

    override fun update(node: StyleableNode) = node.update(style, source, state)

    override fun InspectorInfo.inspectableProperties() {
        name = "customStyleable"
        properties["style"] = style
        properties["source"] = source
        properties["state"] = state
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is StyleableElement) return false
        // A different source instance means a different state, so compare by identity.
        return style == other.style && source === other.source && state == other.state
    }

    override fun hashCode(): Int {
        var result = style.hashCode()
        result = 31 * result + (source?.hashCode() ?: 0)
        result = 31 * result + (state?.hashCode() ?: 0)
        return result
    }
}

/**
 * Styles this element with [style].
 *
 * @param state Caller-owned style state.
 * @param style Style to apply.
 */
@ExperimentalFoundationStyleApi
fun Modifier.styleable(
    state: StyleState? = null, style: Style
): Modifier = this then StyleableElement(style, null, state)

/**
 * Styles this element with [style].
 *
 * @param source Interaction source to build a style state from.
 * @param style Style to apply.
 */
@ExperimentalFoundationStyleApi
fun Modifier.styleable(
    source: InteractionSource? = null, style: Style
): Modifier = this then StyleableElement(style, source, null)