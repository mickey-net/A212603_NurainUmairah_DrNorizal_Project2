package com.example.a212603_NurainUmairah_drnorizal_Project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.a212603_NurainUmairah_drnorizal_Project2.ui.theme.A212603_NurainUmairah_DrNorizal_Project2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            A212603_NurainUmairah_DrNorizal_Project2Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) { //access theme
                    ShareHubApp()
                }
            }
        }
    }
}