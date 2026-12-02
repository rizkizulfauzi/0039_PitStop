package com.example.pitstop.data.remote

import com.example.pitstop.data.local.TokenStorage
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

data class Vehicle(val id:Int,val customerId:Int,val customerName:String,val plate:String,val brand:String,val model:String,val year:Int?,val color:String?)
class VehicleApi(private val tokens:TokenStorage){
 private val base="http://127.0.0.1:3000/api/v1/vehicles"
 fun list():List<Vehicle>{val c=open("GET");val b=c.inputStream.bufferedReader().use{it.readText()};c.disconnect();return (0 until JSONArray(b).length()).map{val j=JSONArray(b).getJSONObject(it);Vehicle(j.optInt("id"),j.optInt("customer_id"),j.optString("customer_name"),j.optString("plate_number"),j.optString("brand"),j.optString("model"),j.optString("year").toIntOrNull(),j.optString("color"))}}
 private fun open(method:String):HttpURLConnection=(URL(base).openConnection() as HttpURLConnection).apply{requestMethod=method;connectTimeout=8000;readTimeout=8000;setRequestProperty("Authorization","Bearer ${tokens.accessToken}")}
}