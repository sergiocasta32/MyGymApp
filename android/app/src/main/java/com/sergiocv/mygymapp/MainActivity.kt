package com.sergiocv.mygymapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sergiocv.mygymapp.ui.theme.MyGymTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La app dibuja detrás de las barras del sistema; safeDrawingPadding evita que el texto quede debajo.
        enableEdgeToEdge()
        setContent {
            MyGymTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "Ejercicios",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier
                            .safeDrawingPadding()
                            .padding(16.dp),
                    )
                }
            }
        }
    }
}
