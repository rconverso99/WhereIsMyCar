package com.riccardoconverso.whereismycar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.riccardoconverso.whereismycar.ui.screens.HomeScreen
import com.riccardoconverso.whereismycar.ui.theme.WhereIsMyCarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WhereIsMyCarTheme {
                HomeScreen()
            }
        }
    }
}
