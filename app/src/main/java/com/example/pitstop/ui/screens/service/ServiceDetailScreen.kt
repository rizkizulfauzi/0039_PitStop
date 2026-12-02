package com.example.pitstop.ui.screens.service
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.theme.*
@Composable fun ServiceDetailScreen(onBack:()->Unit={}){Column(Modifier.fillMaxSize().padding(horizontal=20.dp)){Button(onClick=onBack,modifier=Modifier.align(Alignment.Start),colors=ButtonDefaults.buttonColors(containerColor=PitStopNavy)){Text("← Kembali",color=Color.White)};PitStopTopBar("Detail Servis");Card(Modifier.fillMaxWidth()){Column(Modifier.padding(18.dp)){Text("Ganti Oli",color=PitStopNavy,style=MaterialTheme.typography.titleLarge);Text("Honda Beat · AB 1234 CD",color=PitStopMuted);Text("Selesai",color=PitStopOrange)}};Text("Pelanggan",color=PitStopMuted,modifier=Modifier.padding(top=18.dp));Text("Budi Santoso",color=PitStopNavy);Text("Sparepart",color=PitStopMuted,modifier=Modifier.padding(top=18.dp));Text("Oli Mesin 10W-40 · Qty 1",color=PitStopNavy);Button({},Modifier.fillMaxWidth().padding(top=24.dp)){Text("Ubah Status")}}}