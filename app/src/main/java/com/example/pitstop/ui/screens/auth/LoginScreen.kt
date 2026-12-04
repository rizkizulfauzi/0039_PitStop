package com.example.pitstop.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.pitstop.core.ui.components.PitStopLogo
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onRegister: () -> Unit,
    onForgot: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(
        Modifier.fillMaxSize().padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PitStopLogo(Modifier.height(84.dp))
        Spacer(Modifier.height(16.dp))
        Text("Masuk ke Akun Anda", color = PitStopNavy, style = MaterialTheme.typography.headlineSmall)
        Text("Kelola bengkel Anda dengan mudah", color = PitStopMuted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(22.dp))

        AuthField(email, { email = it; viewModel.clearMessages() }, "Email", keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(10.dp))
        AuthField(password, { password = it; viewModel.clearMessages() }, "Kata sandi", password = true, keyboardType = KeyboardType.Password)

        viewModel.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        viewModel.notice?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = PitStopOrange, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(14.dp))
        AuthButton("Masuk", enabled = !viewModel.loading) {
            viewModel.login(email, password) { viewModel.clearMessages() }
        }
        TextButton(onClick = onForgot) { Text("Lupa kata sandi?", color = PitStopMuted) }
        TextButton(onClick = onRegister) {
            Text("Belum punya akun? ", color = PitStopMuted)
            Text("Daftar", color = PitStopOrange)
        }
    }
}
