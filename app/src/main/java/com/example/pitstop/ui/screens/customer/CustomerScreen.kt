package com.example.pitstop.ui.screens.customer

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pitstop.core.ui.components.*
import com.example.pitstop.core.ui.theme.*
import com.example.pitstop.data.local.TokenStorage
import com.example.pitstop.data.remote.Customer
import com.example.pitstop.data.remote.CustomerApi
import com.example.pitstop.ui.viewmodel.CustomerViewModel

@Composable
fun CustomerScreen(onNavigate: (String) -> Unit = {}) {
    val app = LocalContext.current.applicationContext as Application
    val vm = remember { CustomerViewModel(app) }
    var query by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Customer?>(null) }
    LaunchedEffect(Unit) { vm.load() }
    Scaffold(bottomBar = { PitStopBottomBar("Pelanggan", onNavigate) }, floatingActionButton = { FloatingActionButton({ onNavigate("CustomerForm") }, containerColor = PitStopOrange) { Text("+") } }) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 20.dp)) {
            PitStopTopBar("Pelanggan")
            Text("Kelola data pelanggan dan kendaraan", color = PitStopMuted)
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = { Text("Cari pelanggan...") }, singleLine = true)
            if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            LazyColumn {
                items(vm.customers.filter { it.name.contains(query, true) || it.phone.contains(query, true) }) { customer ->
                    Card(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Column(Modifier.padding(16.dp)) {
                            Text(customer.name, color = PitStopNavy)
                            Text(customer.phone, color = PitStopMuted)
                            customer.email?.let { Text(it, color = PitStopMuted, fontSize = 12.sp) }
                            Row { TextButton({ onNavigate("VehicleList") }) { Text("Kendaraan") }; TextButton({ editing = customer }) { Text("Edit") }; TextButton({ vm.delete(customer.id) }) { Text("Hapus", color = PitStopDanger) } }
                        }
                    }
                }
            }
        }
    }
    editing?.let { CustomerEditDialog(it, { editing = null; vm.load() }, { vm.error = it }) }
}

@Composable
private fun CustomerEditDialog(customer: Customer, onDone: () -> Unit, onError: (String) -> Unit) {
    val context = LocalContext.current
    var name by remember { mutableStateOf(customer.name) }
    var phone by remember { mutableStateOf(customer.phone) }
    var email by remember { mutableStateOf(customer.email.orEmpty()) }
    var address by remember { mutableStateOf(customer.address.orEmpty()) }
    AlertDialog(onDismissRequest = onDone, title = { Text("Edit Customer") }, text = { Column {
        OutlinedTextField(name, { name = it }, label = { Text("Nama") })
        OutlinedTextField(phone, { phone = it }, label = { Text("Telepon") })
        OutlinedTextField(email, { email = it }, label = { Text("Email") })
        OutlinedTextField(address, { address = it }, label = { Text("Alamat") })
    } }, confirmButton = { TextButton({
        Thread { runCatching { CustomerApi(TokenStorage(context.applicationContext)).update(customer.id, name, phone, email, address) }.onSuccess {
            android.os.Handler(android.os.Looper.getMainLooper()).post { onDone() }
        }.onFailure { e -> android.os.Handler(android.os.Looper.getMainLooper()).post { onError(e.message ?: "Gagal update") } } }.start()
    }) { Text("Simpan") } }, dismissButton = { TextButton(onDone) { Text("Batal") } })
}
