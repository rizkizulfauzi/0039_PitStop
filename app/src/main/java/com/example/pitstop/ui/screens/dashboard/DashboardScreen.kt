package com.example.pitstop.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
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
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.KpiCard
import com.example.pitstop.core.ui.components.LoadingBox
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.components.SectionTitle
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopDanger
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.ui.viewmodel.DashboardViewModel
import com.example.pitstop.utils.asRupiah
import com.example.pitstop.utils.formatDate

@Composable
fun DashboardScreen(
    userName: String,
    onNavigate: (String) -> Unit,
    onOpenService: (String) -> Unit
) {
    val viewModel: DashboardViewModel = containerViewModel { DashboardViewModel(it.repository) }
    LaunchedEffect(Unit) { viewModel.load() }
    val summary = viewModel.summary

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { PitStopTopBar("Beranda", "Halo, $userName", onProfile = { onNavigate("profile") }) }
        item {
            Text(
                "Ringkasan bengkel Anda",
                color = PitStopMuted,
                fontSize = 13.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
        if (viewModel.loading && summary == null) item { LoadingBox() }
        item { ErrorBanner(viewModel.error) { viewModel.load() } }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Servis Bulan Ini", summary?.servicesThisMonth?.toString() ?: "-", Modifier.weight(1f), PitStopOrange)
                KpiCard("Pendapatan Bulan Ini", summary?.revenueThisMonth?.asRupiah() ?: "-", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Pelanggan", summary?.customers?.toString() ?: "-", Modifier.weight(1f))
                KpiCard("Kendaraan", summary?.vehicles?.toString() ?: "-", Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Sparepart", summary?.spareParts?.toString() ?: "-", Modifier.weight(1f))
                KpiCard("Stok Menipis", summary?.lowStockCount?.toString() ?: "-", Modifier.weight(1f), PitStopDanger)
            }
        }

        item { SectionTitle("Peringatan Stok Menipis", "Lihat semua") { onNavigate("spareparts") } }
        val lowStock = summary?.lowStockParts.orEmpty()
        if (lowStock.isEmpty() && summary != null) {
            item {
                Text(
                    "Semua stok dalam kondisi aman.",
                    color = PitStopMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        }
        items(lowStock) { part ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF4E8))
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(part.name, color = PitStopNavy, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text("${part.sku} · ${part.brand}", color = PitStopMuted, fontSize = 11.sp)
                    }
                    Text(
                        "Sisa ${part.stock} / min ${part.minStock}",
                        color = PitStopDanger,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item { SectionTitle("Servis Terbaru", "Ekspor CSV") { onNavigate("export") } }
        items(summary?.recentServices.orEmpty()) { service ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(service.serviceType, color = PitStopNavy, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text(
                            service.totalCost.asRupiah(),
                            color = PitStopOrange,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        "${service.plateNumber ?: "-"} · ${service.customerName ?: "-"}",
                        color = PitStopMuted,
                        fontSize = 12.sp
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(formatDate(service.serviceDate), color = PitStopMuted, fontSize = 11.sp)
                        TextButton(onClick = { onOpenService(service.id) }) {
                            Text("Detail", color = PitStopOrange, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
        if (summary != null && summary.recentServices.isEmpty()) {
            item { Text("Belum ada servis tercatat.", color = PitStopMuted, fontSize = 13.sp) }
        }
        item {
            Card(
                Modifier.fillMaxWidth().padding(top = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text("Mekanik terdaftar", color = PitStopMuted, fontSize = 12.sp)
                    Text(
                        "${summary?.mechanics ?: 0} akun mekanik",
                        color = PitStopNavy,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Semua data berasal langsung dari server PitStop.", color = PitStopMuted, fontSize = 11.sp)
                }
            }
        }
    }
}
