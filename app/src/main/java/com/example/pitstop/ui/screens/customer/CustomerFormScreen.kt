package com.example.pitstop.ui.screens.customer
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import android.app.Application
import androidx.compose.ui.platform.LocalContext
import com.example.pitstop.core.ui.components.PitStopTopBar
import com.example.pitstop.core.ui.theme.*
import com.example.pitstop.data.local.TokenStorage
import com.example.pitstop.data.remote.CustomerApi
@Composable fun CustomerFormScreen(onBack:()->Unit={}){val context=LocalContext.current;val api=remember{CustomerApi(TokenStorage(context.applicationContext))};var name by remember{mutableStateOf("")};var phone by remember{mutableStateOf("")};var email by remember{mutableStateOf("")};var address by remember{mutableStateOf("")};var error by remember{mutableStateOf("")};var busy by remember{mutableStateOf(false)};Column(Modifier.fillMaxSize().padding(horizontal=20.dp)){Button(onClick=onBack,modifier=Modifier.align(Alignment.Start),colors=ButtonDefaults.buttonColors(containerColor=PitStopNavy)){Text("← Kembali",color=Color.White)};PitStopTopBar("Tambah Pelanggan");listOf("Nama Lengkap *" to name,"Nomor Telepon *" to phone,"Email" to email,"Alamat" to address).forEach{(label,value)->OutlinedTextField(value,{v->when(label){"Nama Lengkap *"->name=v;"Nomor Telepon *"->phone=v;"Email"->email=v;else->address=v}},Modifier.fillMaxWidth().padding(vertical=5.dp),label={Text(label)},singleLine=true)};if(error.isNotEmpty())Text(error,color=MaterialTheme.colorScheme.error);Button({if(name.isBlank()||phone.isBlank())error="Nama dan nomor telepon wajib diisi"else{busy=true;Thread{val ok=runCatching{api.create(name,phone,email,address)}.isSuccess;android.os.Handler(android.os.Looper.getMainLooper()).post{busy=false;if(ok)onBack()else error="Gagal menyimpan customer"}}.start()}},Modifier.fillMaxWidth().padding(top=12.dp),enabled=!busy,colors=ButtonDefaults.buttonColors(containerColor=PitStopOrange)){Text(if(busy)"Menyimpan..." else "Simpan Pelanggan")}}}