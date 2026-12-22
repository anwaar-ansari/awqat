package com.adhkar.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.adhkar.app.ui.AdhkarApp
import com.adhkar.app.ui.theme.AdhkarTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as AdhkarApplication).container
        setContent {
            AdhkarTheme {
                AdhkarApp(container)
            }
        }
    }
}
