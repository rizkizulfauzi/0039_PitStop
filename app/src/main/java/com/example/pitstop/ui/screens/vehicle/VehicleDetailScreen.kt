package com.example.pitstop.ui.screens.vehicle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.ui.viewmodel.VehicleViewModel
import com.example.pitstop.containerViewModel

@Composable
fun VehicleDetailScreen(vehicleId: String, onBack: () -> Unit) {
    val viewModel: VehicleViewModel = containerViewModel { VehicleViewModel(it.repository) }
    LaunchedEffect(vehicleId) { viewModel.load() }
    val vehicle = viewModel.vehicles.firstOrNull { it.id == vehicleId }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        PitStopTopBar("Detail Kendaraan", onBack = onBack)
        if (vehicle == null) {
            Text("Data kendaraan tidak ditemukan", color = PitStopMuted)
            return@Column
        }
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("${vehicle.brand} ${vehicle.model}", color = PitStopNavy, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(vehicle.plateNumber, color = PitStopOrange, fontSize = 13.sp)
                Text("Tahun ${vehicle.year} · ${vehicle.engineType}", color = PitStopMuted, fontSize = 12.sp)
                Text("Pemilik: ${vehicle.customerName ?: "-"}", color = PitStopMuted, fontSize = 12.sp)
                Text("Telepon: ${vehicle.customerPhone ?: "-"}", color = PitStopMuted, fontSize = 12.sp)
            }
        }

        Card(
            Modifier.fillMaxWidth().padding(top = 12.dp),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Spesifikasi Modifikasi", color = PitStopNavy, fontWeight = FontWeight.SemiBold)
                val specs = vehicle.customSpecs.orEmpty()
                if (specs.isEmpty()) {
                    Text("Belum ada spesifikasi tambahan.", color = PitStopMuted, fontSize = 12.sp)
                } else {
                    specs.forEach { (key, value) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(key, color = PitStopMuted, fontSize = 12.sp)
                            Text(value, color = PitStopNavy, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
