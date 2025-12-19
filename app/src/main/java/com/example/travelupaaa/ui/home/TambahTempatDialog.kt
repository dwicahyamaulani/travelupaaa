package com.example.travelupaaa.ui.home

import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.room.Room
import coil.compose.rememberAsyncImagePainter
import com.example.travelupaaa.model.TempatWisata
import com.example.travelupaaa.ui.camera.CameraScreen
import com.example.travelupaaa.data.local.saveBitmapToFile
import com.example.travelupaaa.ui.common.GambarPicker
import com.example.travelupaaa.data.firestore.TempatWisataRepository
import com.example.travelupaaa.data.local.AppDatabase
import com.example.travelupaaa.data.local.saveImageLocally
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.jvm.java

@Composable
fun TambahTempatWisataDialog(
    onDismiss: () -> Unit,
    onTambah: () -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var gambarUri by remember { mutableStateOf<Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    val context = LocalContext.current
    var showCamera by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        gambarUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Tempat Wisata Baru") },
        text = {
            Column {
                TextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Tempat") }
                )

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi") }
                )

                Spacer(modifier = Modifier.height(12.dp))

                gambarUri?.let {
                    Image(
                        painter = rememberAsyncImagePainter(it),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { launcher.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Galeri")
                    }

                    Button(
                        onClick = { showCamera = true },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Kamera")
                    }
                }

            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (nama.isNotBlank() && deskripsi.isNotBlank() && gambarUri != null) {

                        TempatWisataRepository.simpanTempat(
                            TempatWisata(nama = nama, deskripsi = deskripsi),
                            onSuccess = { tempatId ->
                                TempatWisataRepository.uploadGambar(
                                    context = context,
                                    uri = gambarUri!!,
                                    tempatWisataId = tempatId,
                                    onSuccess = {
                                        onTambah()
                                        onDismiss()
                                    },
                                    onFailure = { Log.e("ROOM", "Gagal upload", it) }
                                )
                            },
                            onFailure = { Log.e("FIRESTORE", "Gagal simpan", it) }
                        )
                    }
                }
            ) {
                Text("Tambah")
            }


        }
    )
    if (showCamera) {
        CameraScreen(
            onImageCaptured = { bitmap ->
                val path = saveBitmapToFile(context, bitmap)
                gambarUri = Uri.fromFile(java.io.File(path))
                showCamera = false
            },
            onBack = {
                showCamera = false
            }
        )
    }

}
