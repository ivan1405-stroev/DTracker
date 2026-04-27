package com.example.dtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.dtracker.presentation.core.di.AppContainer
import com.example.dtracker.presentation.navigation.AppNavHost
import com.example.dtracker.ui.theme.DTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppContainer.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            DTrackerTheme {
                AppNavHost()
            }
        }
    }
}