package com.awqat.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.awqat.app.ui.AwqatApp
import com.awqat.app.ui.theme.AwqatTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as AwqatApplication).container
        setContent {
            AwqatTheme {
                AwqatApp(container)
            }
        }
    }
}
