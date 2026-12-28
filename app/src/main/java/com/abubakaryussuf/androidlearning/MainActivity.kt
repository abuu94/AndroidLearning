package com.abubakaryussuf.androidlearning

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.abubakaryussuf.androidlearning.core.navigation.ShopNavHost
import com.abubakaryussuf.androidlearning.ui.theme.AndroidLearningTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ShopLocalApplication).container
        setContent {
            val darkMode by container.sessionStore.darkModeFlow.collectAsState(initial = false)
            AndroidLearningTheme(darkTheme = darkMode) {
                ShopNavHost(container = container)
            }
        }
    }
}
