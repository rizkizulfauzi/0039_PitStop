package com.example.pitstop.ui.screens.service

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pitstop.core.ui.components.EmptyState
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.LoadingBar
import com.example.pitstop.core.ui.components.LoadingBox
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.ui.viewmodel.ServiceViewModel
import com.example.pitstop.utils.asRupiah
import com.example.pitstop.utils.formatDate

@Composable
fun ServiceScreen(
    onAdd: () -> Unit,
    onOpen: (String) -> Unit,
    onExport: () -> Unit
) {
    val viewModel: ServiceViewModel = containerViewModel { ServiceViewModel(it.repository) }
    LaunchedEffect(Unit) { viewModel.load() }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd, containerColor = PitStopOrange) { Text("+") }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 20.dp)) {
            PitStopTopBar("Riwayat Servis", "${viewModel.total} transaksi")
            OutlinedTextField(
                value = viewModel.query,
                onValueChange = { viewModel.query = it },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                placeholder = { Text("Cari plat, pelanggan, atau jenis servis...", fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    TextButton(onClick = { viewModel.load() }) { Text("Cari", color = PitStopOrange) }
                }
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onExport) { Text("Ekspor CSV", color = PitStopOrange) }
                TextButton(onClick = { viewModel.load() }) { Text("Muat ulang", color = PitStopNavy) }
            }
            LoadingBar(viewModel.loading)
            ErrorBanner(viewModel.error) { viewModel.load() }

            if (viewModel.loading && viewModel.items.isEmpty()) {
                LoadingBox()
            } else if (viewModel.items.isEmpty()) {
                EmptyState("Belum ada riwayat servis", "Catat servis pertama lewat tombol +")
            } else {
                LazyColumn {
                    items(viewModel.items) { service ->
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
                                        service.serviceType,
                                        color = PitStopNavy,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        service.totalCost.asRupiah(),
                                        color = PitStopOrange,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp
                                    )
                                }
                                Text(
                                    "${service.plateNumber ?: "-"} · ${service.customerName ?: "-"}",
                                    color = PitStopMuted,
                                    fontSize = 12.sp
                                )
                                Text(
                                    "${formatDate(service.serviceDate)} · ${service.odometer} km · ${service.partCount ?: 0} sparepart",
                                    color = PitStopMuted,
                                    fontSize = 11.sp
                                )
                                TextButton(onClick = { onOpen(service.id) }, modifier = Modifier.align(Alignment.End)) {
                                    Text("Detail", color = PitStopOrange, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    item {
                        if (viewModel.items.size < viewModel.total) {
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
}
