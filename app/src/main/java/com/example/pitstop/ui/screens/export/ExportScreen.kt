package com.example.pitstop.ui.screens.export

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.components.SectionTitle
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.ui.viewmodel.ExportViewModel
import com.example.pitstop.utils.startOfMonthIso
import com.example.pitstop.utils.todayIso

@Composable
fun ExportScreen(onBack: () -> Unit) {
    val viewModel: ExportViewModel = containerViewModel { ExportViewModel(it.repository, it.csvExport) }
    var from by remember { mutableStateOf(startOfMonthIso()) }
    var to by remember { mutableStateOf(todayIso()) }
    var lastUri by remember { mutableStateOf<Uri?>(null) }
    var lastLabel by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        PitStopTopBar("Ekspor Data", "Format CSV UTF-8", onBack = onBack)

        Card(
            Modifier.fillMaxWidth().padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F6FC))
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("Ekspor inventaris sparepart", color = PitStopNavy, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(
                    "Berkas pitstop-sparepart.csv berisi SKU, nama, merek, kategori, harga, stok, dan status stok.",
                    color = PitStopMuted,
                    fontSize = 11.sp
                )
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        viewModel.exportSpareParts { uri ->
                            lastUri = uri
                            lastLabel = "pitstop-sparepart.csv"
                        }
                    },
                    enabled = !viewModel.loading,
                    colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange),
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (viewModel.loading) "Menyiapkan..." else "Ekspor Sparepart") }
            }
        }

        SectionTitle("Ekspor Riwayat Servis")
        OutlinedTextField(
            value = from,
            onValueChange = { from = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Dari tanggal (YYYY-MM-DD)") },
            singleLine = true
        )
        OutlinedTextField(
            value = to,
            onValueChange = { to = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Sampai tanggal (YYYY-MM-DD)") },
            singleLine = true
        )
        Button(
            onClick = {
                viewModel.exportServices(from.ifBlank { null }, to.ifBlank { null }) { uri ->
                    lastUri = uri
                    lastLabel = "pitstop-servis.csv"
                }
            },
            enabled = !viewModel.loading,
            colors = ButtonDefaults.buttonColors(containerColor = PitStopNavy),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        ) { Text(if (viewModel.loading) "Menyiapkan..." else "Ekspor Riwayat Servis") }

        ErrorBanner(viewModel.error)

        lastUri?.let { uri ->
            Spacer(Modifier.height(16.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("Berkas siap: $lastLabel", color = PitStopNavy, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    Text(
                        "Tersimpan di penyimpanan internal aplikasi (cache/exports).",
                        color = PitStopMuted,
                        fontSize = 11.sp
                    )
                    Button(
                        onClick = { viewModel.share(uri, lastLabel) },
                        colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                    ) { Text("Bagikan CSV") }
                }
            }
        }
    }
}
