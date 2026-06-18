package com.btb.tash

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.btb.tash.ui.TashApp
import com.btb.tash.ui.theme.TashTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TashTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TashApp()
                }
            }
        }
    }
}
