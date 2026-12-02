package com.motortest.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import com.motortest.core.Combinacion

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Comprobación de que la app y el módulo core están conectados.
        setContent { Text("Hola MotorTest · ${Combinacion.todas.size} combinaciones") }
    }
}
