package com.example.pitstop.ui.screens.sparepart
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.theme.*
@Composable fun SparepartEditScreen(onBack:()->Unit={}){MasterForm("Edit Sparepart",listOf("Nama Sparepart *","Kategori *","Harga *","Stok *"),onBack)}
@Composable fun CategoryFormScreen(onBack:()->Unit={}){MasterForm("Tambah Kategori",listOf("Nama Kategori *","Deskripsi"),onBack)}
@Composable private fun MasterForm(title:String,fields:List<String>,onBack:()->Unit){Column(Modifier.fillMaxSize().padding(horizontal=20.dp)){TextButton(onBack){Text("← Kembali",color=PitStopNavy)};PitStopTopBar(title);fields.forEach{OutlinedTextField("",{},Modifier.fillMaxWidth().padding(vertical=5.dp),label={Text(it)})};Button({},Modifier.fillMaxWidth().padding(top=12.dp),colors=ButtonDefaults.buttonColors(containerColor=PitStopOrange)){Text("Simpan")}}}