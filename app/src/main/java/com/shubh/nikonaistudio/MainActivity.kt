package com.shubh.nikonaistudio

import android.content.pm.ActivityInfo
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.shubh.nikonaistudio.ui.StudioApp
import com.shubh.nikonaistudio.ui.theme.NikonAIStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Keep the destination colour space in default (sRGB) mode so the AGSL
        // preview's working colour space is sRGB on Android 14-16 as well.
        window.colorMode = ActivityInfo.COLOR_MODE_DEFAULT

        // Draw behind the system bars with light icons on our dark charcoal UI.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )

        val container = (application as NikonAIStudioApp).container

        setContent {
            NikonAIStudioTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    StudioApp(container = container)
                }
            }
        }
    }
}
