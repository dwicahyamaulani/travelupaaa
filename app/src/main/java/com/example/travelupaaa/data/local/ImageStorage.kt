package com.example.travelupaaa.data.local

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import java.io.File

// 🔹 DARI CAMERA (Bitmap)
fun saveBitmapToFile(context: Context, bitmap: Bitmap): String {
    val file = File(
        context.filesDir,
        "image_${System.currentTimeMillis()}.jpg"
    )
    file.outputStream().use {
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
    }
    return file.absolutePath
}

// 🔹 DARI GALLERY (Uri)
fun saveImageLocally(context: Context, uri: Uri): String {
    val inputStream = context.contentResolver.openInputStream(uri)
    val file = File(
        context.filesDir,
        "image_${System.currentTimeMillis()}.jpg"
    )

    inputStream.use { input ->
        file.outputStream().use { output ->
            input?.copyTo(output)
        }
    }

    return file.absolutePath
}
