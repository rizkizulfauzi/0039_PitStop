package com.example.pitstop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.example.pitstop.app.navigation.PitStopNavigation
import com.example.pitstop.core.ui.theme.PitStopBackground

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        setContent {
            Surface(modifier = Modifier.fillMaxSize(), color = PitStopBackground) {
                PitStopNavigation()
            }
        }
    }
}
