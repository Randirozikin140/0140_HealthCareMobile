package com.example.healthcaremobile.data

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import okhttp3.ResponseBody
import java.io.File

data class SavedFile(val uri: Uri, val displayName: String, val mimeType: String, val location: String)

// Menyimpan unduhan ke penyimpanan perangkat.
// Android 10+ memakai MediaStore (folder Download, tanpa izin tambahan).
// Android 8 s.d. 9 memakai folder khusus aplikasi sehingga tidak perlu WRITE_EXTERNAL_STORAGE.
object FileSaver {
    fun save(context: Context, body: ResponseBody, fileName: String, mimeType: String): SavedFile {
        val name = fileName.replace(Regex("[\\\\/:*?\"<>|\\p{Cntrl}]"), "_").take(120).ifBlank { "berkas" }
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveToMediaStore(context, body, name, mimeType)
        } else {
            saveToAppFolder(context, body, name, mimeType)
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun saveToMediaStore(context: Context, body: ResponseBody, name: String, mimeType: String): SavedFile {
        val resolver = context.contentResolver
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, name)
            put(MediaStore.Downloads.MIME_TYPE, mimeType)
            put(MediaStore.Downloads.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Gagal membuat berkas di folder Download")
        try {
            val out = resolver.openOutputStream(uri) ?: throw IllegalStateException("Gagal membuka berkas tujuan")
            out.use { stream -> body.byteStream().use { input -> input.copyTo(stream) } }
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
        values.clear()
        values.put(MediaStore.Downloads.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        return SavedFile(uri, name, mimeType, "folder Download")
    }

    private fun saveToAppFolder(context: Context, body: ResponseBody, name: String, mimeType: String): SavedFile {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: File(context.filesDir, "Download")
        dir.mkdirs()
        val file = File(dir, name)
        file.outputStream().use { out -> body.byteStream().use { input -> input.copyTo(out) } }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return SavedFile(uri, name, mimeType, "penyimpanan aplikasi")
    }

    // Membuka berkas dengan aplikasi lain (misalnya pembaca PDF).
    fun open(context: Context, file: SavedFile) {
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(file.uri, file.mimeType)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(context, "Tidak ada aplikasi untuk membuka berkas ini", Toast.LENGTH_LONG).show()
        }
    }
}
