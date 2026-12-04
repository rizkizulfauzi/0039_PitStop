package com.example.pitstop.ui.screens.vehicle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.components.SectionTitle
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopDanger
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.data.model.VehicleRequest
import com.example.pitstop.ui.viewmodel.VehicleViewModel

private data class SpecRow(val key: String, val value: String)

@Composable
fun VehicleFormScreen(
    customerId: String,
    vehicleId: String?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val viewModel: VehicleViewModel = containerViewModel { VehicleViewModel(it.repository) }

    var plate by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var engineType by remember { mutableStateOf("") }
    var specs by remember { mutableStateOf<List<SpecRow>>(emptyList()) }
    var newKey by remember { mutableStateOf("") }
    var newValue by remember { mutableStateOf("") }

    LaunchedEffect(customerId, vehicleId) {
        viewModel.clearError()
        if (vehicleId != null) {
            viewModel.load(customerId)
            viewModel.vehicles.firstOrNull { it.id == vehicleId }?.let { vehicle ->
                plate = vehicle.plateNumber
                brand = vehicle.brand
                model = vehicle.model
                year = vehicle.year.toString()
                engineType = vehicle.engineType
                specs = vehicle.customSpecs.orEmpty().map { SpecRow(it.key, it.value) }
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        PitStopTopBar(
            title = if (vehicleId == null) "Tambah Kendaraan" else "Edit Kendaraan",
            subtitle = "Nomor polisi dan spesifikasi teknis",
            onBack = onBack
        )
        OutlinedTextField(
            value = plate,
            onValueChange = { plate = it.uppercase() },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Nomor polisi *") },
            placeholder = { Text("AB 1234 CD") },
            singleLine = true
        )
        OutlinedTextField(
            value = brand,
            onValueChange = { brand = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Merek *") },
            singleLine = true
        )
        OutlinedTextField(
            value = model,
            onValueChange = { model = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Model *") },
            singleLine = true
        )
        OutlinedTextField(
            value = year,
            onValueChange = { year = it.filter(Char::isDigit).take(4) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Tahun (>= 1980) *") },
            singleLine = true
        )
        OutlinedTextField(
            value = engineType,
            onValueChange = { engineType = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Tipe mesin *") },
            placeholder = { Text("150cc DOHC / Matic") },
            singleLine = true
        )

        SectionTitle("Spesifikasi Modifikasi (JSON)")
        specs.forEachIndexed { index, spec ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${spec.key}: ${spec.value}", color = PitStopMuted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = { specs = specs.filterIndexed { i, _ -> i != index } }) {
                    Text("Hapus", color = PitStopDanger, fontSize = 11.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newKey,
                onValueChange = { newKey = it },
                modifier = Modifier.weight(1f),
                label = { Text("Kunci") },
                singleLine = true
            )
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(
                value = newValue,
                onValueChange = { newValue = it },
                modifier = Modifier.weight(1f),
                label = { Text("Nilai") },
                singleLine = true
            )
            TextButton(onClick = {
                if (newKey.isNotBlank() && newValue.isNotBlank()) {
                    specs = specs + SpecRow(newKey.trim(), newValue.trim())
                    newKey = ""
                    newValue = ""
                }
            }) { Text("+", color = PitStopOrange) }
        }
        Text(
            "Contoh: knalpot = racing, velg = ring 17. Disimpan ke kolom JSON custom_specs.",
            color = PitStopMuted,
            fontSize = 11.sp
        )

        ErrorBanner(viewModel.error)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                viewModel.save(
                    id = vehicleId,
                    request = VehicleRequest(
                        customerId = customerId,
                        plateNumber = plate.trim(),
                        brand = brand.trim(),
                        model = model.trim(),
                        year = year.toIntOrNull() ?: 0,
                        engineType = engineType.trim(),
                        customSpecs = specs.associate { it.key to it.value }.ifEmpty { null }
                    )
                ) { onSaved() }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.saving,
            colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange)
        ) { Text(if (viewModel.saving) "Menyimpan..." else "Simpan Kendaraan") }
        Spacer(Modifier.height(24.dp))
    }
}
