package com.example.pitstop.ui.screens.vehicle
import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.theme.*
import com.example.pitstop.ui.viewmodel.VehicleViewModel
@Composable fun VehicleListScreen(onBack:()->Unit={},onAdd:()->Unit={}){val app=LocalContext.current.applicationContext as Application;val vm=remember{VehicleViewModel(app)};LaunchedEffect(Unit){vm.load()};Column(Modifier.fillMaxSize().padding(horizontal=20.dp)){Button(onClick=onBack,colors=ButtonDefaults.buttonColors(containerColor=PitStopNavy)){Text("← Kembali",color=Color.White)};PitStopTopBar("Kendaraan");Text("Data kendaraan pelanggan",color=PitStopMuted);if(vm.loading)LinearProgressIndicator(Modifier.fillMaxWidth());vm.error?.let{Text(it,color=MaterialTheme.colorScheme.error)};LazyColumn{items(vm.vehicles){v->Card(Modifier.fillMaxWidth().padding(vertical=5.dp)){Column(Modifier.padding(16.dp)){Text("${v.brand} ${v.model}",color=PitStopNavy);Text(v.plate,color=PitStopOrange);Text("Pemilik: ${v.customerName}",color=PitStopMuted);Text("${v.year?:"-"} · ${v.color?:"-"}",color=PitStopMuted)}}}};Button(onAdd,Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=PitStopOrange)){Text("Tambah Kendaraan")}}}