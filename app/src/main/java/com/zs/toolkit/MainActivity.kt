@file:OptIn(ExperimentalFoundationStyleApi::class)

package com.zs.toolkit

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.style.ExperimentalFoundationStyleApi
import androidx.compose.foundation.style.pressed
import androidx.compose.foundation.style.then
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.zs.compose.foundation.style.PropertyReader
import com.zs.compose.foundation.style.Style
import com.zs.compose.foundation.style.properties.background
import com.zs.compose.foundation.style.properties.contentColor
import com.zs.compose.foundation.style.properties.padding
import com.zs.compose.foundation.style.properties.shape
import com.zs.compose.foundation.style.properties.textStyle
import com.zs.compose.foundation.style.reader
import com.zs.compose.foundation.style.styleable
import com.zs.compose.foundation.vectorResource
import com.zs.compose.theme.Gaash
import com.zs.compose.theme.colors
import com.zs.compose.theme.components.Icon
import com.zs.compose.theme.components.Text
import com.zs.compose.theme.components.button.Button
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
            Gaash {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Gaash.colors.background(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column() {
                        Button(
                            onClick = { Log.d(TAG, "onCreate: ") },
                            orientation = Orientation.Horizontal,
                            icon = {
                                Icon(
                                    vectorResource(R.drawable.ic_android_black_24dp),
                                    contentDescription = null
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}
