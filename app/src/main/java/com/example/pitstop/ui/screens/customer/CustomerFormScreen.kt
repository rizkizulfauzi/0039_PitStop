package com.example.pitstop.ui.screens.customer
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.theme.*
@Composable fun CustomerFormScreen(onBack:()->Unit={}){Column(Modifier.fillMaxSize().padding(horizontal=20.dp)){TextButton(onBack,Modifier.align(Alignment.Start)){Text("‹",color=PitStopNavy,style=MaterialTheme.typography.headlineMedium)};PitStopTopBar("Tambah Pelanggan");listOf("Nama Lengkap *","Nomor Telepon *","Email","Alamat").forEach{OutlinedTextField("",{},Modifier.fillMaxWidth().padding(vertical=5.dp),label={Text(it)})};Button({},Modifier.fillMaxWidth().padding(top=12.dp),colors=ButtonDefaults.buttonColors(containerColor=PitStopOrange)){Text("Simpan Pelanggan")}}}