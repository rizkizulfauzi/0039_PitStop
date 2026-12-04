package com.example.pitstop.ui.screens.service

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.pitstop.appContainer
import com.example.pitstop.core.ui.components.DropdownField
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.components.SectionTitle
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopDanger
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.data.model.ServicePartRequest
import com.example.pitstop.data.model.ServiceRequest
import com.example.pitstop.data.model.SparePartDto
import com.example.pitstop.ui.viewmodel.ServiceViewModel
import com.example.pitstop.utils.asRupiah
import com.example.pitstop.utils.todayIso
import java.io.File

private data class PickedPart(val part: SparePartDto, val qty: Int)

@Composable
fun ServiceFormScreen(onBack: () -> Unit, onSaved: (String) -> Unit) {
    val viewModel: ServiceViewModel = containerViewModel { ServiceViewModel(it.repository) }
    val context = LocalContext.current
    val container = appContainer()

    var vehicleId by remember { mutableStateOf("") }
    var serviceDate by remember { mutableStateOf(todayIso()) }
    var serviceType by remember { mutableStateOf("") }
    var odometer by remember { mutableStateOf("") }
    var laborCost by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var picked by remember { mutableStateOf<List<PickedPart>>(emptyList()) }
    var extraRows by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var extraKey by remember { mutableStateOf("") }
    var extraValue by remember { mutableStateOf("") }
    var photoName by remember { mutableStateOf<String?>(null) }
    var photoFile by remember { mutableStateOf<File?>(null) }
    var showPicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadFormOptions()
        viewModel.clearMessages()
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) photoName = photoFile?.name
    }
    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val file = container.photoStore.importFromUri(context, uri)
            if (file != null) {
                photoFile = file
                photoName = file.name
            }
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            val file = container.photoStore.newPhotoFile()
            photoFile = file
            cameraLauncher.launch(container.photoStore.uriFor(file))
        }
    }

    fun takePhoto() {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        if (granted) {
            val file = container.photoStore.newPhotoFile()
            photoFile = file
            cameraLauncher.launch(container.photoStore.uriFor(file))
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        PitStopTopBar("Form Servis", onBack = onBack)
        Text("Catat servis dan potong stok sparepart", color = PitStopMuted, fontSize = 12.sp)

        DropdownField(
            label = "Pilih kendaraan *",
            selectedText = viewModel.vehicles.firstOrNull { it.id == vehicleId }
                ?.let { "${it.plateNumber} · ${it.brand} ${it.model} (${it.customerName ?: "-"})" }
                .orEmpty(),
            options = viewModel.vehicles.map {
                it.id to "${it.plateNumber} · ${it.brand} ${it.model} — ${it.customerName ?: "-"}"
            }
        ) { vehicleId = it }

        OutlinedTextField(
            value = serviceDate,
            onValueChange = { serviceDate = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Tanggal servis (YYYY-MM-DD)") },
            singleLine = true
        )
        OutlinedTextField(
            value = serviceType,
            onValueChange = { serviceType = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Jenis layanan *") },
            placeholder = { Text("Ganti Oli, Servis Rem, ...") },
            singleLine = true
        )
        OutlinedTextField(
            value = odometer,
            onValueChange = { odometer = it.filter(Char::isDigit) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Odometer (km) *") },
            singleLine = true
        )
        OutlinedTextField(
            value = laborCost,
            onValueChange = { laborCost = it.filter { ch -> ch.isDigit() } },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Biaya jasa (Rp)") },
            singleLine = true
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Keluhan / catatan") },
            minLines = 2
        )

        SectionTitle("Sparepart Digunakan", "+ Tambah") { showPicker = true }
        if (picked.isEmpty()) {
            Text("Belum ada sparepart dipilih.", color = PitStopMuted, fontSize = 12.sp)
        }
        picked.forEach { line ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(line.part.name, color = PitStopNavy, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Text(
                            "${line.part.sku} · ${(line.part.price * line.qty).asRupiah()}",
                            color = PitStopMuted,
                            fontSize = 11.sp
                        )
                    }
                    TextButton(onClick = {
                        picked = picked.map {
                            if (it.part.id == line.part.id) it.copy(qty = (it.qty - 1).coerceAtLeast(1)) else it
                        }
                    }) { Text("−", color = PitStopNavy) }
                    Text("${line.qty}", color = PitStopNavy, fontSize = 13.sp)
                    TextButton(onClick = {
                        picked = picked.map {
                            if (it.part.id == line.part.id) it.copy(qty = (it.qty + 1).coerceAtMost(it.part.stock)) else it
                        }
                    }) { Text("+", color = PitStopNavy) }
                    TextButton(onClick = { picked = picked.filterNot { it.part.id == line.part.id } }) {
                        Text("Hapus", color = PitStopDanger, fontSize = 11.sp)
                    }
                }
            }
        }

        SectionTitle("Detail Tambahan (JSON)")
        extraRows.forEachIndexed { index, row ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("${row.first}: ${row.second}", color = PitStopMuted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = { extraRows = extraRows.filterIndexed { i, _ -> i != index } }) {
                    Text("Hapus", color = PitStopDanger, fontSize = 11.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = extraKey,
                onValueChange = { extraKey = it },
                modifier = Modifier.weight(1f),
                label = { Text("Kunci") },
                singleLine = true
            )
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(
                value = extraValue,
                onValueChange = { extraValue = it },
                modifier = Modifier.weight(1f),
                label = { Text("Nilai") },
                singleLine = true
            )
            TextButton(onClick = {
                if (extraKey.isNotBlank() && extraValue.isNotBlank()) {
                    extraRows = extraRows + (extraKey.trim() to extraValue.trim())
                    extraKey = ""
                    extraValue = ""
                }
            }) { Text("+", color = PitStopOrange) }
        }
        Text(
            "Contoh: kondisi = normal, garansi = 1 bulan. Disimpan ke kolom JSON extra_details.",
            color = PitStopMuted,
            fontSize = 11.sp
        )

        SectionTitle("Foto Bukti")
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedButton(onClick = { takePhoto() }) {
                Text(if (photoName == null) "Kamera" else "Ganti Foto", color = PitStopNavy)
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(onClick = {
                galleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            }) { Text("Galeri", color = PitStopNavy) }
            Spacer(Modifier.width(10.dp))
            photoName?.let {
                AsyncImage(
                    model = container.photoStore.uriByName(it),
                    contentDescription = "Foto bukti servis",
                    modifier = Modifier.size(56.dp)
                )
            }
        }
        Text(
            photoName ?: "Foto disimpan lokal di perangkat, server hanya menerima nama berkas.",
            color = PitStopMuted,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(Modifier.height(12.dp))
        val partsTotal = picked.sumOf { it.part.price * it.qty }
        val total = (laborCost.toDoubleOrNull() ?: 0.0) + partsTotal
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F6FC))
        ) {
            Column(Modifier.padding(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Biaya jasa", color = PitStopMuted, fontSize = 12.sp)
                    Text((laborCost.toDoubleOrNull() ?: 0.0).asRupiah(), color = PitStopNavy, fontSize = 12.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Sparepart", color = PitStopMuted, fontSize = 12.sp)
                    Text(partsTotal.asRupiah(), color = PitStopNavy, fontSize = 12.sp)
                }
                HorizontalDivider(Modifier.padding(vertical = 6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total (dihitung server)", color = PitStopNavy, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text(total.asRupiah(), color = PitStopOrange, fontWeight = FontWeight.Bold)
                }
            }
        }

        ErrorBanner(viewModel.error)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                viewModel.create(
                    ServiceRequest(
                        vehicleId = vehicleId,
                        serviceDate = serviceDate,
                        serviceType = serviceType,
                        description = description.ifBlank { null },
                        odometer = odometer.toIntOrNull() ?: 0,
                        laborCost = laborCost.toDoubleOrNull() ?: 0.0,
                        parts = picked.map { ServicePartRequest(it.part.id, it.qty) },
                        photoPath = photoName,
                        extraDetails = extraRows.toMap().ifEmpty { null }
                    )
                ) { created -> onSaved(created.id) }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.saving,
            colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange)
        ) { Text(if (viewModel.saving) "Menyimpan..." else "Simpan Servis") }
        Spacer(Modifier.height(24.dp))
    }

    if (showPicker) {
        PartPickerDialog(
            parts = viewModel.spareParts,
            onDismiss = { showPicker = false },
            onPick = { part, qty ->
                picked = picked.filterNot { it.part.id == part.id } + PickedPart(part, qty)
                showPicker = false
            }
        )
    }
}

@Composable
private fun PartPickerDialog(
    parts: List<SparePartDto>,
    onDismiss: () -> Unit,
    onPick: (SparePartDto, Int) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<SparePartDto?>(null) }
    var qty by remember { mutableStateOf("1") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Sparepart") },
        text = {
            Column {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Cari nama atau SKU", fontSize = 12.sp) },
                    singleLine = true
                )
                Column(Modifier.height(220.dp).verticalScroll(rememberScrollState())) {
                    parts
                        .filter { it.stock > 0 && (it.name.contains(search, true) || it.sku.contains(search, true)) }
                        .forEach { part ->
                            TextButton(
                                onClick = { selected = part },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(
                                        part.name,
                                        color = if (selected?.id == part.id) PitStopOrange else PitStopNavy,
                                        fontSize = 13.sp
                                    )
                                    Text("stok ${part.stock}", color = PitStopMuted, fontSize = 11.sp)
                                }
                            }
                        }
                    if (parts.none { it.stock > 0 }) {
                        Text("Tidak ada sparepart dengan stok tersedia.", color = PitStopMuted, fontSize = 12.sp)
                    }
                }
                selected?.let { part ->
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it.filter(Char::isDigit) },
                        label = { Text("Kuantitas (maks ${part.stock})") },
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { selected?.let { onPick(it, (qty.toIntOrNull() ?: 1).coerceIn(1, it.stock)) } },
                enabled = selected != null
            ) { Text("Tambahkan", color = PitStopOrange) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
