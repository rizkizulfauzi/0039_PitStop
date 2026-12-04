package com.example.pitstop.ui.screens.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pitstop.core.ui.components.PitStopLogo
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.theme.PitStopDanger
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange

@Composable
fun ProfileScreen(
    name: String,
    email: String,
    role: String,
    onBack: () -> Unit,
    onLogout: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        PitStopTopBar("Profil", "Akun yang sedang aktif", onBack = onBack)

        Card(
            Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PitStopLogo(Modifier.size(72.dp))
                Spacer(Modifier.height(8.dp))
                Text(name.ifBlank { "Pengguna" }, color = PitStopNavy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(role, color = PitStopOrange, fontSize = 13.sp)
                Text(email, color = PitStopMuted, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color.White)) {
            Column(Modifier.padding(16.dp)) {
                Text("Hak akses", color = PitStopNavy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(
                    if (role.equals("Admin", true)) {
                        "Admin: beranda, servis, pelanggan, pengguna, sparepart, ekspor CSV."
                    } else {
                        "Mekanik: melihat kategori serta melihat dan memperbarui inventaris sparepart."
                    },
                    color = PitStopMuted,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Masa berlaku access token 15 menit; sesi diperbarui otomatis dengan refresh token 7 hari.",
                    color = PitStopMuted,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = PitStopDanger)
        ) { Text("Keluar") }
    }
}
