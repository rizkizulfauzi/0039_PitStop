package com.example.pitstop.ui.screens.sparepart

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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pitstop.core.ui.components.ConfirmDialog
import com.example.pitstop.core.ui.components.EmptyState
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.LoadingBar
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.containerViewModel
import com.example.pitstop.core.ui.theme.PitStopDanger
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.data.model.CategoryDto
import com.example.pitstop.ui.viewmodel.CategoryViewModel

@Composable
fun CategoryScreen(role: String, onBack: () -> Unit) {
    val viewModel: CategoryViewModel = containerViewModel { CategoryViewModel(it.repository) }
    val isAdmin = role.equals("Admin", ignoreCase = true)
    var editing by remember { mutableStateOf<CategoryDto?>(null) }
    var showForm by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<CategoryDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.clearError()
        viewModel.load()
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        PitStopTopBar(
            "Kategori",
            if (isAdmin) "Kelola kategori sparepart" else "Daftar kategori (hanya baca)",
            onBack = onBack
        )
        OutlinedTextField(
            value = viewModel.query,
            onValueChange = { viewModel.query = it },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            placeholder = { Text("Cari kategori...", fontSize = 12.sp) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                TextButton(onClick = { viewModel.load() }) { Text("Cari", color = PitStopOrange) }
            }
        )
        if (isAdmin) {
            Button(
                onClick = { viewModel.clearError(); editing = null; showForm = true },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange)
            ) { Text("+ Tambah Kategori") }
        }
        LoadingBar(viewModel.loading)
        ErrorBanner(viewModel.error) { viewModel.load() }

        if (viewModel.items.isEmpty() && !viewModel.loading) {
            EmptyState("Belum ada kategori", "Tambahkan kategori untuk mengelompokkan sparepart")
        } else {
            LazyColumn {
                items(viewModel.items) { category ->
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
                                    category.name,
                                    color = PitStopNavy,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    "${category.partCount ?: 0} sparepart",
                                    color = PitStopOrange,
                                    fontSize = 11.sp
                                )
                            }
                            Text(category.description ?: "Tanpa deskripsi", color = PitStopMuted, fontSize = 12.sp)
                            if (isAdmin) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = { viewModel.clearError(); editing = category; showForm = true }) {
                                        Text("Edit", color = PitStopNavy, fontSize = 12.sp)
                                    }
                                    TextButton(onClick = { pendingDelete = category }) {
                                        Text("Hapus", color = PitStopDanger, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        CategoryFormDialog(
            initial = editing,
            saving = viewModel.saving,
            error = viewModel.error,
            onDismiss = { showForm = false; viewModel.clearError() },
            onSave = { name, description ->
                viewModel.save(editing?.id, name, description) { showForm = false }
            }
        )
    }

    pendingDelete?.let { category ->
        ConfirmDialog(
            title = "Hapus Kategori",
            message = "Hapus kategori ${category.name}? Kategori yang masih dipakai sparepart tidak dapat dihapus.",
            onConfirm = { viewModel.delete(category.id) },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun CategoryFormDialog(
    initial: CategoryDto?,
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onSave: (String, String?) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var description by remember { mutableStateOf(initial?.description.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Kategori" else "Edit Kategori") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama kategori *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                if (!error.isNullOrBlank()) {
                    Text(
                        error,
                        color = PitStopDanger,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, description.ifBlank { null }) }, enabled = !saving) {
                Text("Simpan", color = PitStopOrange)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
