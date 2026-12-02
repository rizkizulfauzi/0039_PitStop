package com.example.pitstop.ui.viewmodel
import android.app.Application
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.AndroidViewModel
import com.example.pitstop.data.local.TokenStorage
import com.example.pitstop.data.remote.*
import kotlin.concurrent.thread
class VehicleViewModel(app:Application):AndroidViewModel(app){private val api=VehicleApi(TokenStorage(app));val vehicles=mutableStateListOf<Vehicle>();var loading=false;var error:String?=null;fun load(){loading=true;thread{runCatching{api.list()}.onSuccess{vehicles.clear();vehicles.addAll(it)}.onFailure{error=it.message};loading=false}}}