package com.example.pitstop.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val rupiahFormat = DecimalFormat("#,###", DecimalFormatSymbols(Locale("in", "ID")))
private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
private val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

fun Double.asRupiah(): String = "Rp ${rupiahFormat.format(this)}"

fun todayIso(): String = isoFormat.format(Date())

fun formatDate(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    return runCatching { displayFormat.format(isoFormat.parse(iso.take(10))!!) }.getOrDefault(iso)
}

fun startOfMonthIso(): String {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    return isoFormat.format(calendar.time)
}

fun stockStatusOf(stock: Int, minStock: Int): String = when {
    stock <= 0 -> "Habis"
    stock <= minStock -> "Menipis"
    else -> "Aman"
}
