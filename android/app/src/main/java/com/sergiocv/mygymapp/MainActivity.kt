package com.sergiocv.mygymapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.sergiocv.mygymapp.ui.MyGymApp
import com.sergiocv.mygymapp.ui.theme.MyGymTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // La app dibuja detrás de las barras del sistema; Scaffold deja el hueco de cada barra.
        enableEdgeToEdge()
        setContent {
            MyGymTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MyGymApp()
                }
            }
        }
    }
}
