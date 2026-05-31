package com.example.pr25

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.pr25.ui.screens.PaintScreen
import com.example.pr25.ui.theme.Pr25Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Pr25Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    PaintScreen(contentPadding = innerPadding)
                }
            }
        }
    }
}
