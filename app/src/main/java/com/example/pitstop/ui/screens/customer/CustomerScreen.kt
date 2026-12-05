package com.example.pitstop.ui.screens.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.pitstop.data.model.CustomerDto
import com.example.pitstop.ui.viewmodel.CustomerViewModel

@Composable
fun CustomerScreen(
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    onOpenVehicles: (String, String) -> Unit
) {
    val viewModel: CustomerViewModel = containerViewModel { CustomerViewModel(it.repository) }
    var pendingDelete by remember { mutableStateOf<CustomerDto?>(null) }

    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd, containerColor = PitStopOrange) { Text("+") }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 20.dp)) {
            PitStopTopBar("Pelanggan", "${viewModel.total} pelanggan terdaftar")
            OutlinedTextField(
                value = viewModel.query,
                onValueChange = { viewModel.query = it },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                placeholder = { Text("Cari nama, telepon, atau alamat...", fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    TextButton(onClick = { viewModel.load() }) { Text("Cari", color = PitStopOrange) }
                }
            )
            LoadingBar(viewModel.loading)
            ErrorBanner(viewModel.error) { viewModel.load() }

            if (viewModel.loading && viewModel.customers.isEmpty()) {
                LoadingBox()
            } else if (viewModel.customers.isEmpty()) {
                EmptyState("Belum ada pelanggan", "Tambahkan pelanggan lewat tombol +")
            } else {
                LazyColumn {
                    items(viewModel.customers) { customer ->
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
                                    Text(
                                        customer.name,
                                        color = PitStopNavy,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        "${customer.vehicleCount ?: 0} kendaraan",
                                        color = PitStopOrange,
                                        fontSize = 11.sp
                                    )
                                }
                                Text(customer.phone, color = PitStopMuted, fontSize = 12.sp)
                                Text(customer.address ?: "Alamat belum diisi", color = PitStopMuted, fontSize = 12.sp)
                                customer.notes?.let {
                                    Text(it, color = PitStopMuted, fontSize = 11.sp)
                                }
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = { onOpenVehicles(customer.id, customer.name) }) {
                                        Text("Kendaraan", color = PitStopNavy, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = { onEdit(customer.id) }) {
                                        Text("Edit", color = PitStopNavy, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = { pendingDelete = customer }) {
                                        Text("Hapus", color = PitStopDanger, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        if (viewModel.customers.size < viewModel.total) {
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

    pendingDelete?.let { customer ->
        ConfirmDialog(
            title = "Hapus Pelanggan",
            message = "Hapus ${customer.name}? Pelanggan yang masih memiliki kendaraan tidak dapat dihapus.",
            onConfirm = { viewModel.delete(customer.id) },
            onDismiss = { pendingDelete = null }
        )
    }
}
