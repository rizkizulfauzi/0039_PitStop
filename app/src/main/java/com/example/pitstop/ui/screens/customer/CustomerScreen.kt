package com.example.pitstop.ui.screens.customer
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import android.app.Application
import com.example.pitstop.core.ui.components.*
import com.example.pitstop.core.ui.theme.*
import com.example.pitstop.ui.viewmodel.CustomerViewModel
@Composable fun CustomerScreen(onNavigate:(String)->Unit={}) { val app=LocalContext.current.applicationContext as Application; val vm=remember{CustomerViewModel(app)};var q by remember{mutableStateOf("")};LaunchedEffect(Unit){vm.load()};Scaffold(bottomBar={PitStopBottomBar("Pelanggan",onNavigate)},floatingActionButton={FloatingActionButton({onNavigate("CustomerForm")},containerColor=PitStopOrange){Text("+")}}){p->Column(Modifier.padding(p).padding(horizontal=20.dp)){PitStopTopBar("Pelanggan");Text("Kelola data pelanggan dan kendaraan",color=PitStopMuted);Spacer(Modifier.height(10.dp));OutlinedTextField(q,{q=it},Modifier.fillMaxWidth(),placeholder={Text("Cari pelanggan...")},singleLine=true);if(vm.loading)LinearProgressIndicator(Modifier.fillMaxWidth());vm.error?.let{Text(it,color=MaterialTheme.colorScheme.error)};LazyColumn{items(vm.customers.filter{it.name.contains(q,true)||it.phone.contains(q,true)}){c->Card(Modifier.fillMaxWidth().padding(vertical=5.dp)){Column(Modifier.padding(16.dp)){Text(c.name,color=PitStopNavy);Text(c.phone,color=PitStopMuted);c.email?.let{Text(it,color=PitStopMuted,fontSize=12.sp)};TextButton({vm.delete(c.id)}){Text("Hapus",color=PitStopDanger)}}}}}}}}