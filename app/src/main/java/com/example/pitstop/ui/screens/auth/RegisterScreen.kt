package com.example.pitstop.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pitstop.core.ui.components.PitStopLogo
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.ui.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit,
    onRegistered: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var dialog by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
            Text("← Kembali", color = PitStopNavy)
        }
        PitStopLogo(Modifier.height(72.dp))
        Text("Daftar Akun", color = PitStopNavy, style = MaterialTheme.typography.headlineSmall)
        Text("Akun Mekanik aktif setelah disetujui Admin", color = PitStopMuted, style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(18.dp))

        AuthField(name, { name = it; viewModel.clearMessages() }, "Nama lengkap")
        Spacer(Modifier.height(8.dp))
        AuthField(email, { email = it; viewModel.clearMessages() }, "Email", keyboardType = KeyboardType.Email)
        Spacer(Modifier.height(8.dp))
        AuthField(password, { password = it; viewModel.clearMessages() }, "Kata sandi (min. 8 karakter)", password = true, keyboardType = KeyboardType.Password)
        Spacer(Modifier.height(8.dp))
        AuthField(confirm, { confirm = it; viewModel.clearMessages() }, "Konfirmasi kata sandi", password = true, keyboardType = KeyboardType.Password)

        viewModel.error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(14.dp))
        AuthButton("Daftar", orange = true, enabled = !viewModel.loading) {
            viewModel.register(name, email, password, confirm) {
                dialog = "Registrasi berhasil. Akun Anda menunggu aktivasi Admin sebelum dapat login."
            }
        }
        TextButton(onClick = onBack) {
            Text("Sudah punya akun? ", color = PitStopMuted)
            Text("Masuk", color = PitStopOrange)
        }
    }

    dialog?.let { message ->
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Registrasi Berhasil") },
            text = { Text(message) },
            confirmButton = {
                Button(
                    onClick = {
                        dialog = null
                        viewModel.clearMessages()
                        onRegistered()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange)
                ) { Text("Mengerti") }
            }
        )
    }
}
