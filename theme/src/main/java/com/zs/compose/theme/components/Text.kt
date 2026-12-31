package com.zs.compose.theme.components

import android.util.Log
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.selection.TextSelectionColors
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
import com.zs.compose.foundation.style.PropertyReader
import com.zs.compose.foundation.style.reader
import com.zs.compose.theme.Colors
import com.zs.compose.theme.Gaash


/** Opacity applied to the accent color for text selection highlight backgrounds. */
internal const val TextSelectionBackgroundOpacity = 0.4f

// Adapted from Material 3 (2024-09-26).
// Uses the accent color for selection handles and a translucent version for highlights.
@Composable
internal fun rememberTextSelectionColors(colors: Colors): TextSelectionColors {
    val primaryColor = colors.accent
    return remember(primaryColor) {
        TextSelectionColors(
            handleColor = primaryColor,
            backgroundColor = primaryColor.copy(alpha = TextSelectionBackgroundOpacity),
        )
    }
}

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
    val primaryColor = Gaash.colors.accent
    return remember(primaryColor) {
        TextLinkStyles(
            style = SpanStyle(color = primaryColor, textDecoration = TextDecoration.Underline)
        )
    }
}

/**
 * Displays [text] using the current theme and resolved text styles.
 *
 * Supports [String] and [AnnotatedString], including inline content and links.
 * Text styles and colors are inherited from the current style resolver and [Gaash]
 * unless explicitly overridden.
 *
 * Links without custom styles receive the theme's default link styling.
 *
 * @param text Text to display. Supports [String] and [AnnotatedString].
 * @param color Overrides the resolved text color when specified.
 * @param style Overrides the inherited text style when provided.
 * @param inlineContent Inline composables for [AnnotatedString] content.
 * @throws IllegalStateException if [text] is not a supported type.
 */
@Composable
fun Text(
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
    // Shadow `style` so the resolved base style feeds into both color fallback and merge below.
    // Resolution order: explicit argument, Modifier.reader value, then Gaash theme default.
    val reader = remember { PropertyReader() }
    val style = style ?: reader.textStyle ?: Gaash.typography.body1
    val textColor = color.takeOrElse {
        style.color.takeOrElse {
            reader.contentColor.takeOrElse { Gaash.colors.onBackground }
        }
    }

    Log.d("Text", "${reader.contentColor} ")

    // TextStyle.merge requires a non-null TextAlign; map null to Unspecified to keep the base alignment.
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

    // Append reader(reader) after caller's modifier so providers inside modifier stay visible to it.
    when (text) {
        is String -> BasicText(
            text = text,
            modifier = modifier.reader(reader),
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
                modifier = modifier.reader(reader),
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