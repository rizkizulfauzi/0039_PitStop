package com.example.pitstop.ui.screens.auth

import android.content.Intent
import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pitstop.core.ui.components.PitStopLogo
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange

/**
 * SRS v1.0 tidak mengatur reset kata sandi mandiri, jadi layar ini tidak berpura-pura
 * mengirim email reset. Permintaan diteruskan ke Admin bengkel lewat Share Sheet
 * (WhatsApp/email); Admin mereset lewat menu Pengguna atau `npm run user:create`.
 */
@Composable
fun ForgotPasswordScreen(onBack: () -> Unit = {}) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().padding(22.dp),
        verticalArrangement = Arrangement.Center
    ) {
        PitStopLogo()
        Text("Lupa Password?", color = PitStopNavy, style = MaterialTheme.typography.headlineSmall)
        Text(
            "Reset kata sandi dilakukan oleh Admin bengkel. Masukkan email akun Anda, " +
                "lalu kirim permintaan ke Admin.",
            color = PitStopMuted,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it; message = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Email") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done
            )
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = {
                val target = email.trim()
                if (!Patterns.EMAIL_ADDRESS.matcher(target).matches()) {
                    message = "Masukkan email yang valid, contoh: nama@pitstop.local"
                    return@Button
                }
                val kirim = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Permintaan Reset Kata Sandi PitStop")
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Halo Admin, mohon reset kata sandi akun PitStop untuk email $target."
                    )
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                val ok = runCatching {
                    context.startActivity(Intent.createChooser(kirim, "Kirim permintaan reset"))
                }.isSuccess
                message = if (ok) {
                    "Permintaan disiapkan. Pilih aplikasi untuk mengirim ke Admin."
                } else {
                    "Tidak ada aplikasi pesan di perangkat ini. Hubungi Admin bengkel secara langsung."
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange)
        ) { Text("Kirim Permintaan ke Admin") }
        message?.let {
            Spacer(Modifier.height(10.dp))
            Text(it, color = PitStopNavy, style = MaterialTheme.typography.bodySmall)
        }
        TextButton(onClick = onBack) { Text("Kembali ke Login", color = PitStopOrange) }
    }
}
