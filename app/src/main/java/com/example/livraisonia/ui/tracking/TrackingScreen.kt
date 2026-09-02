package com.example.livraisonia.ui.tracking

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun TrackingScreen(deliveryId: Int?) {
    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(title = { Text("Suivi de Livraison") })
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Livraison ID: $deliveryId")
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "La position GPS est envoyée au serveur...")
            Spacer(modifier = Modifier.height(32.dp))
            CircularProgressIndicator()
        }
    }
}