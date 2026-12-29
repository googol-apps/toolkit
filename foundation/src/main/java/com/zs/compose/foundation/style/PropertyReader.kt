package com.zs.compose.foundation.style

import androidx.compose.runtime.annotation.RememberInComposition
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.fromColorLong
import androidx.compose.ui.graphics.toColorLong
import androidx.compose.ui.modifier.ModifierLocalConsumer
import androidx.compose.ui.modifier.ModifierLocalReadScope
import androidx.compose.ui.text.TextStyle

class PropertyReader @RememberInComposition constructor() {

    private var colorValue by mutableLongStateOf(Color.Unspecified.toColorLong())

    var textStyle: TextStyle? by mutableStateOf(null)
        private set

    val contentColor: Color
        get() = Color.fromColorLong(colorValue)

    internal fun set(color: Color, style: TextStyle?) {
        colorValue = color.toColorLong()
        textStyle = style
    }
}

private class ReaderConsumer(
    private val reader: PropertyReader
) : ModifierLocalConsumer {

    override fun onModifierLocalsUpdated(scope: ModifierLocalReadScope) {
        with(scope) {
           // reader.set(LocalContentColor.current, LocalTextStyle.current)
        }
    }

    override fun equals(other: Any?): Boolean =
        this === other || (other is ReaderConsumer && reader === other.reader)

    override fun hashCode(): Int = reader.hashCode()
}

fun Modifier.reader(value: PropertyReader): Modifier =
    this then ReaderConsumer(value)