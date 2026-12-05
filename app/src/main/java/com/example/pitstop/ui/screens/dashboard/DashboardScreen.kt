package com.example.pitstop.ui.screens.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pitstop.core.ui.components.ErrorBanner
import com.example.pitstop.core.ui.components.KpiTile
import com.example.pitstop.core.ui.components.LoadingBox
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.components.SectionTitle
import com.example.pitstop.core.ui.theme.PitStopDanger
import com.example.pitstop.core.ui.theme.PitStopMuted
import com.example.pitstop.core.ui.theme.PitStopNavy
import com.example.pitstop.core.ui.theme.PitStopOrange
import com.example.pitstop.containerViewModel
import com.example.pitstop.ui.viewmodel.DashboardViewModel
import com.example.pitstop.utils.asRupiah
import com.example.pitstop.utils.formatDate
import com.example.pitstop.utils.todayIso

private val TileBlue = Color(0xFFE8EFFB)
private val TileOrange = Color(0xFFFDEEE0)
private val TileGreen = Color(0xFFE6F5EA)
private val TilePurple = Color(0xFFF1E9FE)
private val InkBlue = Color(0xFF2563EB)
private val InkGreen = Color(0xFF15803D)
private val InkPurple = Color(0xFF7C3AED)

@Composable
fun DashboardScreen(
    userName: String,
    onNavigate: (String) -> Unit,
    onOpenService: (String) -> Unit
) {
    val viewModel: DashboardViewModel = containerViewModel { DashboardViewModel(it.repository) }
    LaunchedEffect(Unit) { viewModel.load() }
    val summary = viewModel.summary

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item { PitStopTopBar("Beranda", "Ringkasan operasional bengkel", onProfile = { onNavigate("profile") }) }

        item { HeroHeader(userName) }

        if (viewModel.loading && summary == null) item { LoadingBox() }
        item { ErrorBanner(viewModel.error) { viewModel.load() } }

        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    title = "Total Pelanggan",
                    value = summary?.customers?.toString() ?: "-",
                    icon = Icons.Rounded.People,
                    tint = InkBlue,
                    tileColor = TileBlue,
                    caption = "terdaftar",
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    title = "Total Kendaraan",
                    value = summary?.vehicles?.toString() ?: "-",
                    icon = Icons.Rounded.DirectionsCar,
                    tint = PitStopOrange,
                    tileColor = TileOrange,
                    caption = "terdaftar",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiTile(
                    title = "Servis Bulan Ini",
                    value = summary?.servicesThisMonth?.toString() ?: "-",
                    icon = Icons.Rounded.Build,
                    tint = InkGreen,
                    tileColor = TileGreen,
                    caption = "bulan berjalan",
                    modifier = Modifier.weight(1f)
                )
                KpiTile(
                    title = "Stok Menipis",
                    value = summary?.lowStockCount?.toString() ?: "-",
                    icon = Icons.Rounded.Warning,
                    tint = InkPurple,
                    tileColor = TilePurple,
                    caption = "perlu restok",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        item {
            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PitStopNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(52.dp)
                            .background(Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Payments,
                            contentDescription = null,
                            tint = PitStopOrange,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Pendapatan Bulan Ini",
                            color = Color.White.copy(alpha = 0.75f),
                            fontSize = 11.sp
                        )
                        Text(
                            summary?.revenueThisMonth?.asRupiah() ?: "-",
                            color = Color.White,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Text(
                        "${summary?.mechanics ?: 0} mekanik",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        item { SectionTitle("Servis Terbaru", "Ekspor CSV") { onNavigate("export") } }
        val recent = summary?.recentServices.orEmpty()
        if (recent.isEmpty() && summary != null) {
            item {
                Text(
                    "Belum ada servis tercatat.",
                    color = PitStopMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
        items(recent) { service ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(48.dp).background(TileBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = InkBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            service.customerName ?: "-",
                            color = PitStopNavy,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${service.serviceType} · ${service.plateNumber ?: "-"}",
                            color = PitStopMuted,
                            fontSize = 11.sp
                        )
                        Text(
                            formatDate(service.serviceDate),
                            color = PitStopMuted,
                            fontSize = 11.sp
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            service.totalCost.asRupiah(),
                            color = PitStopOrange,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = { onOpenService(service.id) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) { Text("Detail", color = PitStopNavy, fontSize = 11.sp) }
                    }
                }
            }
        }

        item { SectionTitle("Peringatan Stok", "Lihat semua") { onNavigate("spareparts") } }
        val lowStock = summary?.lowStockParts.orEmpty()
        if (lowStock.isEmpty() && summary != null) {
            item {
                Text(
                    "Semua stok dalam kondisi aman.",
                    color = PitStopMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
        items(lowStock) { part ->
            Card(
                Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = TilePurple)
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(48.dp).background(Color.White, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = InkPurple,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            part.name,
                            color = PitStopNavy,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "${part.sku} · ${part.brand}",
                            color = PitStopMuted,
                            fontSize = 11.sp
                        )
                        Text(
                            "Stok: ${part.stock} · minimum ${part.minStock}",
                            color = PitStopDanger,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PitStopDanger.copy(alpha = 0.12f)
                    ) {
                        Text(
                            "Segera Restok",
                            color = PitStopDanger,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        item {
            Card(
                Modifier.fillMaxWidth().padding(top = 16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Row(
                    Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(44.dp).background(TileGreen, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.People,
                            contentDescription = null,
                            tint = InkGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Column {
                        Text(
                            "${summary?.mechanics ?: 0} akun mekanik",
                            color = PitStopNavy,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Semua data berasal langsung dari server PitStop.",
                            color = PitStopMuted,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroHeader(userName: String) {
    val today = formatDate(todayIso())
    Box(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF13224A), Color(0xFF1E3F75), Color(0xFF24508F))
                )
            )
    ) {
        // Bentuk dekoratif: lingkaran lembut + siluet mobil sebagai watermark
        Canvas(Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.92f, size.height * 0.05f)
            )
            drawCircle(
                color = PitStopOrange.copy(alpha = 0.22f),
                radius = size.minDimension * 0.22f,
                center = Offset(size.width * 0.98f, size.height * 0.95f)
            )
        }
        Icon(
            Icons.Rounded.DirectionsCar,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.10f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 18.dp, y = 14.dp)
                .size(132.dp)
        )

        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Selamat datang,",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 13.sp
                    )
                    Text(
                        "$userName!",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Box(
                    Modifier.size(46.dp)
                        .background(PitStopOrange, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        userName.trim().take(1).uppercase().ifBlank { "P" },
                        color = Color.White,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "Kelola bengkel Anda dengan mudah dan efisien.",
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 12.sp
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.White.copy(alpha = 0.14f)
            ) {
                Row(
                    Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Rounded.CalendarMonth,
                        contentDescription = null,
                        tint = PitStopOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(today, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
