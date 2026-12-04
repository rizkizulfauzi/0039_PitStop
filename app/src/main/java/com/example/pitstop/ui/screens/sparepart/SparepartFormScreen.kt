package com.example.pitstop.ui.screens.sparepart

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
import com.example.pitstop.core.ui.components.DropdownField
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.data.repository.PitStopRepository
import com.example.pitstop.data.model.SparePartRequest
import com.example.pitstop.ui.viewmodel.CategoryViewModel
import com.example.pitstop.ui.viewmodel.SparePartViewModel

@Composable
fun SparepartFormScreen(sparePartId: String?, onBack: () -> Unit, onSaved: () -> Unit) {
    val viewModel: SparePartViewModel = containerViewModel { SparePartViewModel(it.repository) }
    val categoryViewModel: CategoryViewModel = containerViewModel { CategoryViewModel(it.repository) }

    var sku by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("0") }
    var minStock by remember { mutableStateOf("0") }
    var categoryId by remember { mutableStateOf("") }

    LaunchedEffect(sparePartId) {
        viewModel.clearMessages()
        categoryViewModel.load()
        if (sparePartId != null) {
            runCatching { viewModel.loadOne(sparePartId) }.onSuccess { part ->
                if (part != null) {
                    sku = part.sku
                    name = part.name
                    brand = part.brand
                    price = part.price.toInt().toString()
                    stock = part.stock.toString()
                    minStock = part.minStock.toString()
                    categoryId = part.categoryId
                }
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
    ) {
        PitStopTopBar(
            title = if (sparePartId == null) "Tambah Sparepart" else "Edit Sparepart",
            subtitle = "Harga, stok, dan batas minimum",
            onBack = onBack
        )

        DropdownField(
            label = "Kategori *",
            selectedText = categoryViewModel.items.firstOrNull { it.id == categoryId }?.name.orEmpty(),
            options = categoryViewModel.items.map { it.id to it.name }
        ) { categoryId = it }

        OutlinedTextField(
            value = sku,
            onValueChange = { sku = it.uppercase() },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("SKU *") },
            singleLine = true
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Nama sparepart *") },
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
            value = price,
            onValueChange = { price = it.filter(Char::isDigit) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Harga jual (Rp) *") },
            singleLine = true
        )
        OutlinedTextField(
            value = stock,
            onValueChange = { stock = it.filter(Char::isDigit) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Stok tersedia *") },
            singleLine = true
        )
        OutlinedTextField(
            value = minStock,
            onValueChange = { minStock = it.filter(Char::isDigit) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
            label = { Text("Stok minimum *") },
            singleLine = true
        )

        Text(
            "Status stok dihitung server: Habis (0), Menipis (<= minimum), Aman.",
            color = PitStopMuted,
            fontSize = 11.sp,
            modifier = Modifier.padding(vertical = 4.dp)
        )
        ErrorBanner(viewModel.error)
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = {
                viewModel.save(
                    id = sparePartId,
                    request = SparePartRequest(
                        categoryId = categoryId,
                        sku = sku.trim(),
                        name = name.trim(),
                        brand = brand.trim(),
                        price = price.toDoubleOrNull() ?: 0.0,
                        stock = stock.toIntOrNull() ?: 0,
                        minStock = minStock.toIntOrNull() ?: 0
                    )
                ) { onSaved() }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !viewModel.saving,
            colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange)
        ) { Text(if (viewModel.saving) "Menyimpan..." else "Simpan Sparepart") }
        Spacer(Modifier.height(24.dp))
    }
}
