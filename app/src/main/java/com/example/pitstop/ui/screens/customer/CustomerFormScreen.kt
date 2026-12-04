package com.example.pitstop.ui.screens.customer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.data.model.CustomerRequest
import com.example.pitstop.ui.viewmodel.CustomerViewModel

@Composable
fun CustomerFormScreen(customerId: String?, onBack: () -> Unit, onSaved: () -> Unit) {
    val viewModel: CustomerViewModel = containerViewModel { CustomerViewModel(it.repository) }

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    LaunchedEffect(customerId) {
        viewModel.clearError()
        if (customerId != null) {
            viewModel.loadOne(customerId)?.let { customer ->
                name = customer.name
                phone = customer.phone
                address = customer.address.orEmpty()
                notes = customer.notes.orEmpty()
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        PitStopTopBar(
            title = if (customerId == null) "Tambah Pelanggan" else "Edit Pelanggan",
            subtitle = "Profil pemilik kendaraan",
            onBack = onBack
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Nama lengkap *") },
            singleLine = true
        )
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == '-' } },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Nomor telepon / WhatsApp *") },
            singleLine = true
        )
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Alamat") },
            minLines = 2
        )
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Catatan") },
            minLines = 2
        )
        Text(
            "Kendaraan dikelola terpisah melalui menu Kendaraan pada kartu pelanggan.",
            color = com.example.pitstop.core.ui.theme.PitStopMuted,
            fontSize = 11.sp,
            modifier = Modifier.padding(top = 4.dp)
        )
        ErrorBanner(viewModel.error)
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                viewModel.save(
                    id = customerId,
                    request = CustomerRequest(
                        name = name.trim(),
                        phone = phone.trim(),
                        address = address.ifBlank { null },
                        notes = notes.ifBlank { null }
                    )
                ) { onSaved() }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.saving,
            colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange)
        ) { Text(if (viewModel.saving) "Menyimpan..." else "Simpan Pelanggan") }
        Spacer(Modifier.height(24.dp))
    }
}
