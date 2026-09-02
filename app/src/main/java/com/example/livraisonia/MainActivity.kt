package com.example.livraisonia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.livraisonia.di.AppContainer
import com.example.livraisonia.ui.navigation.SakafoNavHost
import com.example.livraisonia.ui.theme.LivraisonIATheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LivraisonIATheme {
                val navController = rememberNavController()
                val appContainer = remember { AppContainer(applicationContext) }
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SakafoNavHost(
                        navController = navController,
                        appContainer = appContainer
                    )
                }
            }
        }
    }
}