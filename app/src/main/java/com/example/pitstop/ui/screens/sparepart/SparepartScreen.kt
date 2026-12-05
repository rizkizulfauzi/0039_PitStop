package com.example.pitstop.ui.screens.sparepart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import com.example.pitstop.core.ui.components.DropdownField
import com.example.pitstop.core.ui.components.EmptyState
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.LoadingBar
import com.example.pitstop.core.ui.components.LoadingBox
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.components.StockBadge
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopDanger
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.data.model.SparePartDto
import com.example.pitstop.ui.viewmodel.SparePartViewModel
import com.example.pitstop.utils.asRupiah

@Composable
fun SparepartScreen(
    role: String,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    onOpenCategories: () -> Unit,
    onProfile: () -> Unit = {}
) {
    val viewModel: SparePartViewModel = containerViewModel { SparePartViewModel(it.repository) }
    var pendingDelete by remember { mutableStateOf<SparePartDto?>(null) }
    val isAdmin = role.equals("Admin", ignoreCase = true)

    LaunchedEffect(Unit) {
        viewModel.loadCategories()
        viewModel.load()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd, containerColor = PitStopOrange) { Text("+") }
        }
    ) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 20.dp)) {
            PitStopTopBar("Sparepart", "${viewModel.total} item inventaris", onProfile = onProfile)
            OutlinedTextField(
                value = viewModel.query,
                onValueChange = { viewModel.query = it },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                placeholder = { Text("Cari nama, SKU, atau merek...", fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                trailingIcon = {
                    TextButton(onClick = { viewModel.load() }) { Text("Cari", color = PitStopOrange) }
                }
            )
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !viewModel.lowStockOnly,
                    onClick = { viewModel.lowStockOnly = false; viewModel.load() },
                    label = { Text("Semua", fontSize = 12.sp) }
                )
                FilterChip(
                    selected = viewModel.lowStockOnly,
                    onClick = { viewModel.lowStockOnly = true; viewModel.load() },
                    label = { Text("Stok Menipis", fontSize = 12.sp) }
                )
                TextButton(onClick = onOpenCategories) {
                    Text("Kategori", color = PitStopNavy, fontSize = 12.sp)
                }
            }
            DropdownField(
                label = "Semua kategori",
                selectedText = viewModel.categories.firstOrNull { it.id == viewModel.categoryId }?.name.orEmpty(),
                options = listOf("" to "Semua kategori") + viewModel.categories.map { it.id to it.name }
            ) {
                viewModel.categoryId = it.ifBlank { null }
                viewModel.load()
            }
            LoadingBar(viewModel.loading)
            ErrorBanner(viewModel.error) { viewModel.load() }
            viewModel.notice?.let { notice ->
                Text(
                    notice,
                    color = PitStopOrange,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (viewModel.loading && viewModel.items.isEmpty()) {
                LoadingBox()
            } else if (viewModel.items.isEmpty()) {
                EmptyState("Sparepart tidak ditemukan", "Ubah kata kunci atau tambah sparepart baru")
            } else {
                LazyColumn {
                    items(viewModel.items) { part ->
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
                                        part.name,
                                        color = PitStopNavy,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StockBadge(part.stockStatus)
                                }
                                Text("${part.sku} · ${part.brand}", color = PitStopMuted, fontSize = 12.sp)
                                Text(part.categoryName ?: "-", color = PitStopMuted, fontSize = 11.sp)
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(part.price.asRupiah(), color = PitStopOrange, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("Stok ${part.stock} / min ${part.minStock}", color = PitStopNavy, fontSize = 12.sp)
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = { onEdit(part.id) }) {
                                        Text(if (isAdmin) "Edit" else "Perbarui Stok", color = PitStopNavy, fontSize = 12.sp)
                                    }
                                    if (isAdmin) {
                                        TextButton(onClick = { pendingDelete = part }) {
                                            Text("Hapus", color = PitStopDanger, fontSize = 12.sp)
                                        }
                                    }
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

    pendingDelete?.let { part ->
        ConfirmDialog(
            title = "Hapus Sparepart",
            message = "Hapus ${part.name}? Sparepart yang sudah dipakai pada servis tidak dapat dihapus.",
            onConfirm = { viewModel.delete(part.id) },
            onDismiss = { pendingDelete = null }
        )
    }
}
