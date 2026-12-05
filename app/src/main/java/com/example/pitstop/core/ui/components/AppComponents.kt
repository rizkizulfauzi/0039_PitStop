package com.example.pitstop.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pitstop.core.ui.theme.BorderBlue
import com.example.pitstop.core.ui.theme.PitStopDanger
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.utils.asRupiah

data class BottomTab(val route: String, val label: String, val icon: ImageVector)

/** SRS 4.1: Admin 5 tab, Mekanik 2 tab. */
fun bottomTabsForRole(role: String): List<BottomTab> =
    if (role.equals("Admin", ignoreCase = true)) {
        listOf(
            BottomTab("dashboard", "Beranda", Icons.Rounded.Home),
            BottomTab("services", "Servis", Icons.Rounded.Build),
            BottomTab("spareparts", "Sparepart", Icons.Rounded.Inventory2),
            BottomTab("customers", "Pelanggan", Icons.Rounded.People),
            BottomTab("users", "Pengguna", Icons.Rounded.Person)
        )
    } else {
        listOf(
            BottomTab("spareparts", "Sparepart", Icons.Rounded.Inventory2),
            BottomTab("categories", "Kategori", Icons.Rounded.Category)
        )
    }

@Composable
fun PitStopTopBar(
    title: String,
    subtitle: String? = null,
    onProfile: (() -> Unit)? = null,
    onBack: (() -> Unit)? = null
) {
    Column(Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 10.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    TextButton(onClick = onBack) { Text("←", fontSize = 22.sp, color = PitStopNavy) }
                }
                PitStopLogo(Modifier.size(42.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(title, color = PitStopNavy, style = MaterialTheme.typography.titleLarge)
                    if (!subtitle.isNullOrBlank()) {
                        Text(subtitle, color = PitStopMuted, fontSize = 12.sp)
                    }
                }
            }
            if (onProfile != null) {
                TextButton(onClick = onProfile) {
                    Text("Akun", color = PitStopOrange, fontWeight = FontWeight.Medium)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Surface(Modifier.fillMaxWidth().height(1.dp), color = BorderBlue) {}
    }
}

@Composable
fun PitStopBottomBar(role: String, selected: String, onSelect: (String) -> Unit) {
    NavigationBar(containerColor = PitStopNavy) {
        bottomTabsForRole(role).forEach { tab ->
            NavigationBarItem(
                selected = selected == tab.route,
                onClick = { onSelect(tab.route) },
                icon = { Icon(tab.icon, contentDescription = tab.label, modifier = Modifier.size(26.dp)) },
                label = { Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PitStopOrange,
                    selectedTextColor = PitStopOrange,
                    unselectedIconColor = Color.White.copy(alpha = .65f),
                    unselectedTextColor = Color.White.copy(alpha = .65f),
                    indicatorColor = PitStopOrange.copy(alpha = .18f)
                )
            )
        }
    }
}

@Composable
fun KpiCard(title: String, value: String, modifier: Modifier = Modifier, accent: Color = PitStopNavy) {
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(title, color = PitStopMuted, fontSize = 12.sp, maxLines = 2)
            Spacer(Modifier.height(6.dp))
            Text(value, color = accent, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

/** Kartu KPI gaya dashboard baru: kotak ikon berwarna + angka besar. */
@Composable
fun KpiTile(
    title: String,
    value: String,
    icon: ImageVector,
    tint: Color,
    tileColor: Color,
    modifier: Modifier = Modifier,
    caption: String? = null
) {
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(14.dp)) {
            Box(
                Modifier
                    .size(52.dp)
                    .background(tileColor, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(
                value,
                color = PitStopNavy,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(title, color = PitStopMuted, fontSize = 11.sp, lineHeight = 14.sp, maxLines = 2)
            if (caption != null) {
                Spacer(Modifier.height(2.dp))
                Text(caption, color = tint, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun SectionTitle(text: String, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text, color = PitStopNavy, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (actionLabel != null && onAction != null) {
            TextButton(onClick = onAction) { Text(actionLabel, color = PitStopOrange, fontSize = 13.sp) }
        }
    }
}

@Composable
fun StockBadge(status: String) {
    val color = when (status) {
        "Habis" -> PitStopDanger
        "Menipis" -> PitStopOrange
        else -> Color(0xFF15803D)
    }
    AssistChip(
        onClick = {},
        enabled = false,
        label = { Text(status, fontSize = 11.sp, color = color) },
        colors = AssistChipDefaults.assistChipColors(disabledContainerColor = color.copy(alpha = .12f), disabledLabelColor = color),
        border = null,
        modifier = Modifier.height(26.dp)
    )
}

@Composable
fun PriceText(label: String, amount: Double) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = PitStopMuted, fontSize = 12.sp)
        Spacer(Modifier.width(6.dp))
        Text(amount.asRupiah(), color = PitStopOrange, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}

@Composable
fun ErrorBanner(message: String?, onRetry: (() -> Unit)? = null) {
    if (message.isNullOrBlank()) return
    Card(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = PitStopDanger.copy(alpha = .08f))
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(message, color = PitStopDanger, fontSize = 12.sp)
            if (onRetry != null) {
                TextButton(onClick = onRetry) { Text("Coba lagi", color = PitStopDanger, fontSize = 12.sp) }
            }
        }
    }
}

@Composable
fun LoadingBar(visible: Boolean) {
    if (visible) {
        LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 6.dp), color = PitStopOrange)
    }
}

@Composable
fun LoadingBox(message: String = "Memuat data...") {
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = PitStopOrange, modifier = Modifier.size(32.dp))
        Spacer(Modifier.height(10.dp))
        Text(message, color = PitStopMuted, fontSize = 12.sp)
    }
}

@Composable
fun EmptyState(
    message: String = "Tidak ada data",
    hint: String = "Belum ada data untuk ditampilkan",
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        Modifier.fillMaxWidth().padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("📦", fontSize = 38.sp)
        Spacer(Modifier.height(8.dp))
        Text(message, color = PitStopNavy, fontWeight = FontWeight.Medium)
        Text(hint, color = PitStopMuted, fontSize = 12.sp)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onAction,
                colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange)
            ) { Text(actionLabel) }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String = "Hapus",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = { onDismiss(); onConfirm() }) { Text(confirmLabel, color = PitStopDanger) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}

@Composable
fun InfoDialog(title: String, message: String, onClose: () -> Unit) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(onClick = onClose, colors = ButtonDefaults.buttonColors(containerColor = PitStopOrange)) {
                Text("OK")
            }
        }
    )
}

/** Dropdown sederhana untuk memilih relasi (kendaraan, kategori, peran). */
@Composable
fun DropdownField(
    label: String,
    selectedText: String,
    options: List<Pair<String, String>>,
    enabled: Boolean = true,
    onSelect: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = enabled
        ) {
            Text(
                if (selectedText.isBlank()) label else selectedText,
                color = if (selectedText.isBlank()) PitStopMuted else PitStopNavy,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
                fontSize = 13.sp
            )
            Text("▾", color = PitStopMuted)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (options.isEmpty()) {
                DropdownMenuItem(text = { Text("Belum ada pilihan") }, onClick = { expanded = false })
            }
            options.forEach { (value, text) ->
                DropdownMenuItem(
                    text = { Text(text) },
                    onClick = {
                        expanded = false
                        onSelect(value)
                    }
                )
            }
        }
    }
}
