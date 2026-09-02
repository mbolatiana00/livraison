package com.example.livraisonia.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.livraisonia.SakafoLivreurApp
import com.example.livraisonia.data.remote.dto.DeliveryDto
import com.example.livraisonia.data.remote.dto.DeliveryStatus
import com.example.livraisonia.di.ViewModelFactory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(
        factory = ViewModelFactory((LocalContext.current.applicationContext as SakafoLivreurApp).container)
    )
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Mes Livraisons") })
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.align(Alignment.Center).padding(16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.deliveries) { delivery ->
                        DeliveryItem(
                            delivery = delivery,
                            onStart = { viewModel.startDelivery(delivery.id) },
                            onComplete = { viewModel.completeDelivery(delivery.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeliveryItem(
    delivery: DeliveryDto,
    onStart: () -> Unit,
    onComplete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Livraison #${delivery.id}", style = MaterialTheme.typography.titleMedium)
            Text(text = "Status: ${delivery.status}")
            Text(text = "Adresse: ${delivery.order?.deliveryAddress ?: "Inconnue"}")
            Text(text = "Client: ${delivery.order?.user?.name ?: "Inconnu"}")
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (delivery.status == DeliveryStatus.ASSIGNED) {
                    Button(onClick = onStart) {
                        Text("Commencer")
                    }
                } else if (delivery.status != DeliveryStatus.DELIVERED && delivery.status != DeliveryStatus.FAILED) {
                    Button(onClick = onComplete) {
                        Text("Terminer")
                    }
                }
            }
        }
    }
}

