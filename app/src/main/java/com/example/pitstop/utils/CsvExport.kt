package com.example.pitstop.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/** Menyimpan berkas CSV UTF-8 lalu membagikannya melalui Android Share Sheet (REQ-EXP-01). */
class CsvExport(private val context: Context) {

    private val exportDir: File
        get() = File(context.cacheDir, "exports").apply { if (!exists()) mkdirs() }

    fun save(fileName: String, content: ByteArray): Uri {
        val file = File(exportDir, fileName)
        file.writeBytes(content)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun share(uri: Uri, subject: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan berkas CSV").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }
}
