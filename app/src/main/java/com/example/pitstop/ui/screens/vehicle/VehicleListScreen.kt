package com.example.pitstop.ui.screens.vehicle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pitstop.core.ui.components.ConfirmDialog
import com.example.pitstop.core.ui.components.EmptyState
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.LoadingBar
import com.example.pitstop.core.ui.components.LoadingBox
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopDanger
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.data.model.VehicleDto
import com.example.pitstop.ui.viewmodel.VehicleViewModel

@Composable
fun VehicleListScreen(
    customerId: String,
    customerName: String,
    onBack: () -> Unit,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    onOpen: (String) -> Unit
) {
    val viewModel: VehicleViewModel = containerViewModel { VehicleViewModel(it.repository) }
    var pendingDelete by remember { mutableStateOf<VehicleDto?>(null) }

    LaunchedEffect(customerId) { viewModel.load(customerId) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd, containerColor = PitStopOrange) { Text("+") }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 20.dp)) {
            PitStopTopBar(
                "Kendaraan",
                "${viewModel.total} kendaraan · ${customerName.ifBlank { "semua pelanggan" }}",
                onBack = onBack
            )
            Text("Data kendaraan pelanggan", color = PitStopMuted, fontSize = 12.sp)
            LoadingBar(viewModel.loading)
            ErrorBanner(viewModel.error) { viewModel.load(customerId) }

            if (viewModel.loading && viewModel.vehicles.isEmpty()) {
                LoadingBox()
            } else if (viewModel.vehicles.isEmpty()) {
                EmptyState("Pelanggan belum punya kendaraan", "Tambahkan kendaraan lewat tombol +")
            } else {
                LazyColumn {
                    items(viewModel.vehicles) { vehicle ->
                        Card(
                            Modifier.fillMaxWidth().padding(vertical = 5.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(Modifier.padding(14.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            "${vehicle.brand} ${vehicle.model}",
                                            color = PitStopNavy,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        )
                                        Text(vehicle.plateNumber, color = PitStopOrange, fontSize = 12.sp)
                                    }
                                    Text("${vehicle.year}", color = PitStopMuted, fontSize = 12.sp)
                                }
                                Text("Pemilik: ${vehicle.customerName ?: customerName}", color = PitStopMuted, fontSize = 12.sp)
                                Text("Mesin: ${vehicle.engineType}", color = PitStopMuted, fontSize = 12.sp)
                                if (!vehicle.customSpecs.isNullOrEmpty()) {
                                    Text(
                                        vehicle.customSpecs.entries.joinToString(" · ") { "${it.key}: ${it.value}" },
                                        color = PitStopMuted,
                                        fontSize = 11.sp
                                    )
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = { onOpen(vehicle.id) }) {
                                        Text("Detail", color = PitStopNavy, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = { onEdit(vehicle.id) }) {
                                        Text("Edit", color = PitStopNavy, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = { pendingDelete = vehicle }) {
                                        Text("Hapus", color = PitStopDanger, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        if (viewModel.vehicles.size < viewModel.total) {
                            TextButton(
                                onClick = { viewModel.loadMore() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (viewModel.loadingMore) "Memuat..." else "Muat lebih banyak",
                                    color = PitStopNavy
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { vehicle ->
        ConfirmDialog(
            title = "Hapus Kendaraan",
            message = "Hapus ${vehicle.plateNumber}? Kendaraan dengan riwayat servis tidak dapat dihapus.",
            onConfirm = { viewModel.delete(vehicle.id, customerId) },
            onDismiss = { pendingDelete = null }
        )
    }
}
