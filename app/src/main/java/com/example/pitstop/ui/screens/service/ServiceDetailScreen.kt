package com.example.pitstop.ui.screens.service

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.pitstop.appContainer
import com.example.pitstop.core.ui.components.ConfirmDialog
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.LoadingBox
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.components.SectionTitle
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopDanger
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.ui.viewmodel.ServiceViewModel
import com.example.pitstop.utils.asRupiah
import com.example.pitstop.utils.formatDate

@Composable
fun ServiceDetailScreen(serviceId: String, onBack: () -> Unit, onDeleted: () -> Unit) {
    val viewModel: ServiceViewModel = containerViewModel { ServiceViewModel(it.repository) }
    val container = appContainer()
    var confirmDelete by remember { mutableStateOf(false) }

    LaunchedEffect(serviceId) {
        viewModel.clearMessages()
        viewModel.loadDetail(serviceId)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        PitStopTopBar("Detail Servis", onBack = onBack)
        ErrorBanner(viewModel.error)

        if (viewModel.detailLoading && viewModel.detail == null) {
            LoadingBox()
            return@Column
        }

        val detail = viewModel.detail ?: run {
            Text("Data tidak ditemukan", color = PitStopMuted)
            return@Column
        }

        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(detail.serviceType, color = PitStopNavy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(detail.totalCost.asRupiah(), color = PitStopOrange, fontWeight = FontWeight.Bold)
                }
                Text(
                    "${detail.plateNumber ?: "-"} · ${detail.vehicleLabel ?: "-"}",
                    color = PitStopMuted,
                    fontSize = 12.sp
                )
                Text("Pelanggan: ${detail.customerName ?: "-"}", color = PitStopMuted, fontSize = 12.sp)
                Text(
                    "${formatDate(detail.serviceDate)} · ${detail.odometer} km",
                    color = PitStopMuted,
                    fontSize = 12.sp
                )
                Text("Dicatat oleh: ${detail.recordedBy ?: "-"}", color = PitStopMuted, fontSize = 12.sp)
                detail.description?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = PitStopNavy, fontSize = 13.sp)
                }
            }
        }

        SectionTitle("Rincian Biaya")
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Biaya jasa", color = PitStopMuted, fontSize = 12.sp)
                    Text(detail.laborCost.asRupiah(), color = PitStopNavy, fontSize = 12.sp)
                }
                detail.parts.forEach { line ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "${line.name ?: "-"} x${line.qty}",
                            color = PitStopMuted,
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(line.subtotal.asRupiah(), color = PitStopNavy, fontSize = 12.sp)
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total", color = PitStopNavy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(detail.totalCost.asRupiah(), color = PitStopOrange, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (!detail.photoPath.isNullOrBlank()) {
            SectionTitle("Foto Bukti")
            val uri = container.photoStore.uriByName(detail.photoPath)
            if (uri != null) {
                AsyncImage(
                    model = uri,
                    contentDescription = "Foto bukti servis",
                    modifier = Modifier.fillMaxWidth().height(220.dp)
                )
            } else {
                Text(
                    "${detail.photoPath} (berkas tidak ada di perangkat ini)",
                    color = PitStopMuted,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { confirmDelete = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = PitStopDanger)
        ) { Text("Hapus Riwayat Servis") }
        Text(
            "Penghapusan mengembalikan stok sparepart yang terpakai.",
            color = PitStopMuted,
            fontSize = 11.sp,
            modifier = Modifier.padding(vertical = 6.dp)
        )
        Spacer(Modifier.height(24.dp))
    }

    if (confirmDelete) {
        ConfirmDialog(
            title = "Hapus Servis",
            message = "Riwayat servis ini akan dihapus dan stok sparepart dikembalikan. Lanjutkan?",
            onConfirm = { viewModel.delete(serviceId) { onDeleted() } },
            onDismiss = { confirmDelete = false }
        )
    }
}
