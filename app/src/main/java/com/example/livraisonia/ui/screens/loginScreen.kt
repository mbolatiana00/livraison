package com.example.livraisonia.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.livraisonia.ui.auth.AuthStep
import com.example.livraisonia.ui.auth.AuthUiState
import com.example.livraisonia.ui.auth.AuthViewModel

/**
 * Écran de connexion livreur : saisie du numéro puis du code OTP reçu par SMS.
 *
 * @param onLoginSuccess appelé une fois la session sauvegardée, pour naviguer vers l'accueil.
 */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isLoginSuccess) {
        if (uiState.isLoginSuccess) {
            onLoginSuccess()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Espace Livreur",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(32.dp))

        when (uiState.step) {
            AuthStep.PHONE_INPUT -> PhoneInputStep(uiState, viewModel)
            AuthStep.OTP_INPUT -> OtpInputStep(uiState, viewModel)
        }

        uiState.errorMessage?.let { error ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun PhoneInputStep(uiState: AuthUiState, viewModel: AuthViewModel) {
    OutlinedTextField(
        value = uiState.phone,
        onValueChange = viewModel::onPhoneChange,
        label = { Text("Numéro de téléphone") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    Spacer(modifier = Modifier.height(16.dp))
    Button(
        onClick = viewModel::sendOtp,
        enabled = !uiState.isLoading,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.height(20.dp))
        } else {
            Text("Recevoir le code")
        }
    }
}

@Composable
private fun OtpInputStep(uiState: AuthUiState, viewModel: AuthViewModel) {
    Text(
        text = "Code envoyé au ${uiState.phone}",
        style = MaterialTheme.typography.bodyMedium
    )
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = uiState.otp,
        onValueChange = viewModel::onOtpChange,
        label = { Text("Code reçu par SMS") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    Spacer(modifier = Modifier.height(16.dp))
    Button(
        onClick = viewModel::verifyOtp,
        enabled = !uiState.isLoading,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.height(20.dp))
        } else {
            Text("Valider")
        }
    }
    Spacer(modifier = Modifier.height(8.dp))
    TextButton(
        onClick = viewModel::resendOtp,
        enabled = !uiState.isLoading && uiState.cooldownSeconds == 0
    ) {
        Text(
            if (uiState.cooldownSeconds > 0)
                "Renvoyer dans ${uiState.cooldownSeconds}s"
            else
                "Renvoyer le code"
        )
    }
    TextButton(onClick = viewModel::backToPhoneInput) {
        Text("Changer de numéro")
    }
}