package com.example.pitstop

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pitstop.data.local.TokenStorage
import com.example.pitstop.data.remote.ApiClient
import com.example.pitstop.data.repository.PitStopRepository
import com.example.pitstop.utils.CsvExport
import com.example.pitstop.utils.PhotoStore

/** Container dependency sederhana (tanpa library DI tambahan). */
class AppContainer(context: Context) {
    val tokenStorage = TokenStorage(context)
    val repository = PitStopRepository(ApiClient.create(tokenStorage), tokenStorage)
    val photoStore = PhotoStore(context)
    val csvExport = CsvExport(context)
}

class PitStopApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}

@Composable
fun appContainer(): AppContainer =
    (LocalContext.current.applicationContext as PitStopApplication).container

@Composable
inline fun <reified VM : ViewModel> containerViewModel(crossinline builder: (AppContainer) -> VM): VM {
    val container = appContainer()
    return viewModel(factory = viewModelFactory { initializer { builder(container) } })
}
