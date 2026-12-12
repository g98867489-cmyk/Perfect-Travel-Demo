package com.example.util

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object LocalImageHelper {
  suspend fun copyPickerPhotoToLocal(context: Context, placeId: String, uri: Uri): String? {
    return withContext(Dispatchers.IO) {
      try {
        val dir = File(context.filesDir, "place_photos")
        if (!dir.exists()) dir.mkdirs()
        val destFile = File(dir, "${placeId}_${System.currentTimeMillis()}.jpg")
        // Delete older photo files for the same placeId to keep storage tidy
        dir.listFiles { f -> f.name.startsWith("${placeId}_") }?.forEach { it.delete() }
        context.contentResolver.openInputStream(uri)?.use { input ->
          FileOutputStream(destFile).use { output ->
            input.copyTo(output)
          }
        } ?: return@withContext null
        destFile.absolutePath
      } catch (_: Exception) {
        null
      }
    }
  }

  suspend fun decodeLocalImageBitmap(filePath: String?): ImageBitmap? {
    if (filePath.isNullOrBlank()) return null
    return withContext(Dispatchers.IO) {
      try {
        val file = File(filePath)
        if (!file.exists()) return@withContext null
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOpts)
        var sampleSize = 1
        val maxDim = 1280
        while (boundsOpts.outWidth / sampleSize > maxDim || boundsOpts.outHeight / sampleSize > maxDim) {
          sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        BitmapFactory.decodeFile(file.absolutePath, decodeOpts)?.asImageBitmap()
      } catch (_: Exception) {
        null
      }
    }
  }

  suspend fun deleteLocalPhoto(filePath: String?) {
    if (filePath.isNullOrBlank()) return
    withContext(Dispatchers.IO) {
      try {
        File(filePath).delete()
      } catch (_: Exception) {
      }
    }
  }
}
