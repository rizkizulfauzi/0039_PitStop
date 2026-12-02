package com.example.pitstop.ui.screens.auth

import androidx.compose.foundation.layout.*
import androidx.compose.ui.platform.LocalContext
import com.example.pitstop.data.local.TokenStorage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.pitstop.core.ui.components.PitStopLogo
import com.example.pitstop.core.ui.theme.*

@Composable
fun LoginScreen(onLogin:()->Unit,onRegister:()->Unit){
 val storage=TokenStorage(LocalContext.current); var email by remember{mutableStateOf("")}; var password by remember{mutableStateOf("")}; var error by remember{mutableStateOf("")}
 Column(Modifier.fillMaxSize().padding(horizontal=22.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center){
  PitStopLogo(); Spacer(Modifier.height(16.dp)); Text("Masuk ke Akun Anda",color=PitStopNavy,style=MaterialTheme.typography.headlineSmall); Text("Kelola bengkel Anda dengan mudah",color=PitStopNavy); Spacer(Modifier.height(22.dp))
  OutlinedTextField(email,{email=it;error=""},Modifier.fillMaxWidth(),placeholder={Text("Email")},singleLine=true); Spacer(Modifier.height(10.dp))
  OutlinedTextField(password,{password=it;error=""},Modifier.fillMaxWidth(),placeholder={Text("Password")},visualTransformation=PasswordVisualTransformation(),singleLine=true)
  if(error.isNotEmpty()) Text(error,color=MaterialTheme.colorScheme.error); Spacer(Modifier.height(14.dp))
  AuthButton("Masuk",onClick={if(email.isBlank()||password.isBlank()) error="Email dan password wajib diisi" else { Thread { val result=runCatching { com.example.pitstop.data.remote.AuthApi.login(email.trim(),password) }.getOrElse { com.example.pitstop.data.remote.AuthResult(0,error=it.javaClass.simpleName+": "+(it.message ?: "network error")) }; val code=result.code; if(code in 200..299 && result?.accessToken != null && result.refreshToken != null) storage.save(result.accessToken,result.refreshToken,result.name ?: "",result.email ?: email.trim(),result.role ?: ""); android.os.Handler(android.os.Looper.getMainLooper()).post { if(code in 200..299) onLogin() else error=result.error ?: "Login gagal (HTTP $code). Periksa server atau data akun." } }.start() }})
  TextButton(onRegister,Modifier.padding(top=12.dp)){Text("Belum punya akun? ");Text("Daftar",color=PitStopOrange)}
 }
}
