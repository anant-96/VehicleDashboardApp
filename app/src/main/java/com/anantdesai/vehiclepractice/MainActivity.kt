package com.anantdesai.vehiclepractice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import com.anantdesai.vehiclepractice.ui.VehicleNavHost

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as VehicleApp
        setContent {
            MaterialTheme { VehicleNavHost(app) }
        }
    }
}
