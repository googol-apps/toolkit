@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.zs.toolkit

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.pressed
import androidx.compose.foundation.style.rememberStyleResolver
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.zs.compose.foundation.style.PropertyReader
import com.zs.compose.foundation.style.Style
import com.zs.compose.foundation.style.properties.background
import com.zs.compose.foundation.style.properties.border
import com.zs.compose.foundation.style.properties.contentColor
import com.zs.compose.foundation.style.properties.maxSize
import com.zs.compose.foundation.style.properties.padding
import com.zs.compose.foundation.style.properties.shape
import com.zs.compose.foundation.style.properties.size
import com.zs.compose.foundation.style.properties.textStyle
import com.zs.compose.foundation.style.reader
import com.zs.compose.foundation.style.styleable
import com.zs.compose.theme.AppTheme
import com.zs.compose.theme.colors
import com.zs.compose.theme.shapes
import com.zs.compose.theme.typography
import com.zs.datastore.preferences.Preferences
import com.zs.datastore.preferences.prefMapper
import com.zs.datastore.preferences.stringPreferencesKey


val USER_NAME = stringPreferencesKey("user_name")

val NUMBER_STRING = stringPreferencesKey("number") by prefMapper(
    encode = { "$it" },
    decode = String::toInt
)

@JvmInline
public value class StringKey<T>(internal val key: Preferences.Key<T>)

private const val TAG = "MainActivity"

class MainActivity : ComponentActivity() {

    lateinit var pref: Preferences



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        pref = Preferences(this, "prefs", lifecycleScope)

        setContent {
            AppTheme {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AppTheme.colors.background(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column() {
                        val src = remember { MutableInteractionSource() }
                        val style = Style {
                            textStyle(typography.body1)
                            contentColor(colors.onError)
                            background(colors.error)
                            shape(shapes.small)
                            padding(horizontal = 10.dp, vertical = 20.dp)
                            //border(10.dp, Color.Green)
                            pressed {
                                padding(horizontal = 5.dp)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .styleable(src, style)
                                .clickable(interactionSource = src, onClick = {

                                })
                        ) {
                            val reader = remember { PropertyReader() }
                            BasicText(
                                "cotetsdsdsdsdfsdfsd skdfksfd nhfksdk nkskfs",
                                modifier = Modifier.reader(reader),
                                style = reader.textStyle ?: TextStyle.Default,
                                color = { /*reader.contentColor*/ Color.Green }
                            )
                        }
                    }
                }
            }
        }
    }
}
