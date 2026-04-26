package com.example.supercalc2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.supercalc2.ui.CalculatorScreen
import com.example.supercalc2.ui.theme.SuperCalc2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SuperCalc2Theme {
                CalculatorScreen(modifier = Modifier.fillMaxSize())
            }
        }
    }
}
