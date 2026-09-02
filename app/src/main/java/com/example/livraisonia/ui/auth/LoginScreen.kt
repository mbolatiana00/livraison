package com.example.livraisonia.ui.auth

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Écran de connexion livreur : email + mot de passe, avec bascule automatique
 * vers un écran de code de vérification si le compte n'est pas encore activé.
 *
 * @param onLoginSuccess appelé une fois la session sauvegardée, pour naviguer vers l'accueil.
 */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(LocalContext.current)),
    onNavigateToRegister: () -> Unit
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
            AuthStep.LOGIN_INPUT -> LoginInputStep(uiState, viewModel, onNavigateToRegister)
            AuthStep.CODE_INPUT -> CodeInputStep(uiState, viewModel)
        }

        uiState.infoMessage?.let { info ->
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = info,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium
            )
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
private fun LoginInputStep(
    uiState: AuthUiState,
    viewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit
) {
    OutlinedTextField(
        value = uiState.email,
        onValueChange = viewModel::onEmailChange,
        label = { Text("Email") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = uiState.password,
        onValueChange = viewModel::onPasswordChange,
        label = { Text("Mot de passe") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = PasswordVisualTransformation(),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    Spacer(modifier = Modifier.height(16.dp))
    Button(
        onClick = viewModel::login,
        enabled = !uiState.isLoading,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (uiState.isLoading) {
            CircularProgressIndicator(modifier = Modifier.height(20.dp))
        } else {
            Text("Se connecter")
        }
    }
    TextButton(onClick = onNavigateToRegister) {
        Text("Pas encore de compte ? S'inscrire")
    }
}

@Composable
private fun CodeInputStep(uiState: AuthUiState, viewModel: AuthViewModel) {
    Text(
        text = "Code envoyé à ${uiState.email}",
        style = MaterialTheme.typography.bodyMedium
    )
    Spacer(modifier = Modifier.height(16.dp))
    OutlinedTextField(
        value = uiState.verificationCode,
        onValueChange = viewModel::onCodeChange,
        label = { Text("Code reçu par email") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
    Spacer(modifier = Modifier.height(16.dp))
    Button(
        onClick = viewModel::verifyEmailCode,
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
    TextButton(onClick = viewModel::backToLoginInput) {
        Text("Retour à la connexion")
    }
}