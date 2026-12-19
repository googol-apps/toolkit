@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.zs.compose.theme.components


import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.AnnotatedString.Range
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import com.zs.compose.foundation.style.LocalStyleResolver
import com.zs.compose.foundation.style.contentColor
import com.zs.compose.foundation.style.textStyle
import com.zs.compose.theme.AppTheme

// Only fills in link styles when missing so caller-defined styles are preserved.
// The unchecked casts are safe because each `when` branch checks the matching LinkAnnotation subtype.
@Suppress("UNCHECKED_CAST")
private fun createTextWithLinkStyles(
    text: AnnotatedString,
    linkStyles: TextLinkStyles,
): AnnotatedString = text.mapAnnotations { range ->
    val link = range.item
    when {
        link is LinkAnnotation.Url && link.styles == null ->
            (range as Range<LinkAnnotation.Url>).copy(link.copy(styles = linkStyles))

        link is LinkAnnotation.Clickable && link.styles == null ->
            (range as Range<LinkAnnotation.Clickable>).copy(link.copy(styles = linkStyles))

        else -> range
    }
}

@Composable
private fun rememberTextLinkStyles(): TextLinkStyles {
    val primaryColor = AppTheme.colors.accent
    return remember(primaryColor) {
        TextLinkStyles(
            style = SpanStyle(color = primaryColor, textDecoration = TextDecoration.Underline)
        )
    }
}

/**
 * Displays [text] using the current [LocalStyleResolver] and [AppTheme] defaults.
 *
 * Reads [LocalStyleResolver], and reads [com.zs.compose.theme.LocalColors] and
 * [com.zs.compose.theme.LocalTypography] via [AppTheme.colors] and [AppTheme.typography].
 *
 * Resolution order:
 * - **Style**: explicit [style], then [LocalStyleResolver.current]'s `textStyle`, then
 *   [AppTheme.typography]'s `body1`.
 * - **Color**: explicit [color], then the resolved `style.color`, then
 *   [LocalStyleResolver.current]'s `contentColor`, then [AppTheme.colors]'s `onBackground`.
 *
 * When [text] is an [AnnotatedString], any [LinkAnnotation.Url] or [LinkAnnotation.Clickable]
 * whose `styles` is `null` receives a default underline style using [AppTheme.colors]'s `accent`
 * color; annotations with explicit styles are left unchanged.
 *
 * The [modifier] is forwarded directly to the underlying [BasicText].
 *
 * Accessibility behavior is delegated to [BasicText], which exposes the text content and any
 * [LinkAnnotation] actions in the semantics tree.
 *
 * @param text The text to render. Only [String] and [AnnotatedString] are supported at runtime.
 * @param color Text color override. Leave as [Color.Unspecified] to inherit from [style],
 * [LocalStyleResolver], or [AppTheme.colors].
 * @param inlineContent Placeholders for inline composable content; applied only when [text] is an
 * [AnnotatedString] and ignored for [String].
 * @param style Base text style override. Pass `null` to inherit from [LocalStyleResolver] or
 * [AppTheme.typography].
 * @throws IllegalStateException if [text] is neither a [String] nor an [AnnotatedString].
 */
@Composable
public fun Text(
    text: CharSequence,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    autoSize: TextAutoSize? = null,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    inlineContent: Map<String, InlineTextContent> = mapOf(),
    onTextLayout: ((TextLayoutResult) -> Unit)? = null,
    style: TextStyle? = null,
) {
    // Resolve style and color with explicit values taking precedence over StyleResolver and theme defaults.
    // Shadows the `style` parameter so the merge below uses the resolved base style.
    val resolver = LocalStyleResolver.current
    val style = style ?: resolver?.textStyle ?: AppTheme.typography.body1
    val textColor = color.takeOrElse {
        style.color.takeOrElse {
            resolver?.contentColor ?: AppTheme.colors.onBackground
        }
    }

    // Merge only caller-supplied overrides; null textAlign maps to Unspecified to preserve base alignment.
    val finalStyle = style.merge(
        color = textColor,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textAlign = textAlign ?: TextAlign.Unspecified,
        lineHeight = lineHeight,
        fontFamily = fontFamily,
        textDecoration = textDecoration,
        fontStyle = fontStyle,
        letterSpacing = letterSpacing,
    )

    when (text) {
        is String -> BasicText(
            text = text,
            modifier = modifier,
            style = finalStyle,
            onTextLayout = onTextLayout,
            overflow = overflow,
            softWrap = softWrap,
            maxLines = maxLines,
            minLines = minLines,
            autoSize = autoSize,
        )

        is AnnotatedString -> {
            // Remembered on text and linkStyles so annotations aren't remapped on every recomposition.
            val linkStyles = rememberTextLinkStyles()
            val textWithMaterialLinkStyles =
                remember(text, linkStyles) { createTextWithLinkStyles(text, linkStyles) }

            BasicText(
                text = textWithMaterialLinkStyles,
                modifier = modifier,
                style = finalStyle,
                onTextLayout = onTextLayout,
                overflow = overflow,
                softWrap = softWrap,
                maxLines = maxLines,
                minLines = minLines,
                inlineContent = inlineContent,
                autoSize = autoSize,
            )
        }

        else -> error(
            "Text only supports String and AnnotatedString, but got ${text::class.qualifiedName}. " +
                    "Convert it with toString() or build an AnnotatedString."
        )
    }
}