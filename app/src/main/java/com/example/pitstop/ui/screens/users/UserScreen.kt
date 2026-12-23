package com.example.pitstop.ui.screens.users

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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import com.example.pitstop.data.model.UserDto
import com.example.pitstop.ui.viewmodel.UserViewModel

@Composable
fun UserScreen(currentUserEmail: String) {
    val viewModel: UserViewModel = containerViewModel { UserViewModel(it.repository) }
    var showCreate by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<UserDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.clearMessages()
        viewModel.load()
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        PitStopTopBar("Pengguna", "${viewModel.total} akun · aktivasi & peran (RBAC)")
        OutlinedTextField(
            value = viewModel.query,
            onValueChange = { viewModel.query = it },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            placeholder = { Text("Cari nama atau email...", fontSize = 12.sp) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                TextButton(onClick = { viewModel.load() }) { Text("Cari", color = PitStopOrange) }
            }
        )
        Button(
            onClick = { viewModel.clearMessages(); showCreate = true },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange)
        ) { Text("+ Tambah Pengguna") }
        LoadingBar(viewModel.loading)
        ErrorBanner(viewModel.error) { viewModel.load() }
        viewModel.notice?.let { Text(it, color = PitStopOrange, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)) }

        if (viewModel.items.isEmpty() && !viewModel.loading) {
            EmptyState("Belum ada pengguna", "Tambahkan akun Admin atau Mekanik")
        } else {
            LazyColumn {
                items(viewModel.items) { user ->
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
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        user.name,
                                        color = PitStopNavy,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                    Text(user.email, color = PitStopMuted, fontSize = 11.sp)
                                }
                                Text(
                                    user.roleLabel,
                                    color = if (user.isAdmin) PitStopNavy else PitStopOrange,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            Row(
                                Modifier.fillMaxWidth().padding(top = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    if (user.isActive) "Aktif" else "Menunggu aktivasi",
                                    color = if (user.isActive) Color(0xFF15803D) else PitStopDanger,
                                    fontSize = 12.sp
                                )
                                Switch(
                                    checked = user.isActive,
                                    enabled = !user.email.equals(currentUserEmail, ignoreCase = true),
                                    onCheckedChange = { viewModel.setActive(user, it) }
                                )
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = user.role == "Admin",
                                    onClick = { viewModel.setRole(user, "Admin") },
                                    label = { Text("Admin", fontSize = 11.sp) }
                                )
                                FilterChip(
                                    selected = user.role == "Mekanik",
                                    onClick = { viewModel.setRole(user, "Mekanik") },
                                    label = { Text("Mekanik", fontSize = 11.sp) }
                                )
                                if (!user.email.equals(currentUserEmail, ignoreCase = true)) {
                                    TextButton(onClick = { pendingDelete = user }) {
                                        Text("Hapus", color = PitStopDanger, fontSize = 11.sp)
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

    if (showCreate) {
        CreateUserDialog(
            saving = viewModel.saving,
            error = viewModel.error,
            onDismiss = { showCreate = false; viewModel.clearMessages() },
            onCreate = { name, email, password, role ->
                viewModel.create(name, email, password, role) { showCreate = false }
            }
        )
    }

    pendingDelete?.let { user ->
        ConfirmDialog(
            title = "Hapus Pengguna",
            message = "Hapus akun ${user.name}? Akun yang memiliki riwayat servis tidak dapat dihapus.",
            onConfirm = { viewModel.delete(user.id) },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
private fun CreateUserDialog(
    saving: Boolean,
    error: String?,
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Mekanik") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Pengguna") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata sandi (min. 8) *") },
                    singleLine = true,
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
                Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = role == "Admin",
                        onClick = { role = "Admin" },
                        label = { Text("Admin") }
                    )
                    FilterChip(
                        selected = role == "Mekanik",
                        onClick = { role = "Mekanik" },
                        label = { Text("Mekanik") }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onCreate(name, email, password, role) },
                enabled = !saving
            ) { Text("Buat Akun", color = PitStopOrange) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
