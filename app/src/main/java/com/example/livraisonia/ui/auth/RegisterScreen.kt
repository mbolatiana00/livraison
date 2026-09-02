package com.example.livraisonia.ui.auth



import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel = viewModel(),
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    // Navigue vers l'écran suivant dès que l'inscription + vérification sont terminées.
    if (state.isRegisterSuccess) {
        onRegisterSuccess()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (state.step == RegisterStep.FORM_INPUT) "Créer un compte" else "Vérification email",
            style = MaterialTheme.typography.headlineSmall
        )

        Column(modifier = Modifier.padding(top = 24.dp)) {
            when (state.step) {
                RegisterStep.FORM_INPUT -> RegisterFormContent(state, viewModel)
                RegisterStep.CODE_INPUT -> RegisterCodeContent(state, viewModel)
            }
        }

        state.infoMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        state.errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        if (state.step == RegisterStep.FORM_INPUT) {
            TextButton(
                onClick = onBackToLogin,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text("Déjà un compte ? Se connecter")
            }
        }
    }
}

@Composable
private fun RegisterFormContent(
    state: RegisterUiState,
    viewModel: RegisterViewModel
) {
    OutlinedTextField(
        value = state.name,
        onValueChange = viewModel::onNameChange,
        label = { Text("Nom complet") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        enabled = !state.isLoading
    )

    OutlinedTextField(
        value = state.email,
        onValueChange = viewModel::onEmailChange,
        label = { Text("Email") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        enabled = !state.isLoading
    )

    OutlinedTextField(
        value = state.phone,
        onValueChange = viewModel::onPhoneChange,
        label = { Text("Téléphone (optionnel)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        enabled = !state.isLoading
    )

    OutlinedTextField(
        value = state.password,
        onValueChange = viewModel::onPasswordChange,
        label = { Text("Mot de passe") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        enabled = !state.isLoading
    )

    OutlinedTextField(
        value = state.confirmPassword,
        onValueChange = viewModel::onConfirmPasswordChange,
        label = { Text("Confirmer le mot de passe") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        enabled = !state.isLoading
    )

    Button(
        onClick = viewModel::register,
        enabled = !state.isLoading,
        modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Text("S'inscrire")
        }
    }
}

@Composable
private fun RegisterCodeContent(
    state: RegisterUiState,
    viewModel: RegisterViewModel
) {
    Text(
        text = "Un code a été envoyé à ${state.email}.",
        style = MaterialTheme.typography.bodyMedium
    )

    OutlinedTextField(
        value = state.verificationCode,
        onValueChange = viewModel::onCodeChange,
        label = { Text("Code de vérification") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        enabled = !state.isLoading
    )

    Button(
        onClick = viewModel::verifyEmailCode,
        enabled = !state.isLoading,
        modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
    ) {
        if (state.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Text("Vérifier")
        }
    }

    TextButton(
        onClick = viewModel::backToFormInput,
        enabled = !state.isLoading,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
    ) {
        Text("Retour")
    }
}