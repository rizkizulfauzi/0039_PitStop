package com.example.pitstop.utils

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** Foto bukti servis disimpan di penyimpanan internal aplikasi (REQ-SRV-04). */
class PhotoStore(private val context: Context) {

    private val photoDir: File
        get() = File(context.filesDir, "photos").apply { if (!exists()) mkdirs() }

    fun newPhotoFile(): File = File(photoDir, "service-${System.currentTimeMillis()}.jpg")

    fun uriFor(file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun uriByName(name: String?): Uri? {
        if (name.isNullOrBlank()) return null
        val file = File(photoDir, name)
        return if (file.exists()) uriFor(file) else null
    }

    fun exists(name: String?): Boolean =
        !name.isNullOrBlank() && File(photoDir, name).exists()
}
