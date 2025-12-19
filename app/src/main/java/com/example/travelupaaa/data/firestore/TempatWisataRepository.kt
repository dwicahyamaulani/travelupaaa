package com.example.travelupaaa.data.firestore

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.travelupaaa.data.local.AppDatabase
import com.example.travelupaaa.data.local.ImageEntity
import com.example.travelupaaa.data.local.saveImageLocally
import com.example.travelupaaa.model.TempatWisata
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

object TempatWisataRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // 1️⃣ SIMPAN DATA TEMPAT → KEMBALIKAN ID
    fun simpanTempat(
        tempatWisata: TempatWisata,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        firestore.collection("tempat_wisata")
            .add(
                mapOf(
                    "nama" to tempatWisata.nama,
                    "deskripsi" to tempatWisata.deskripsi
                )
            )
            .addOnSuccessListener { doc ->
                onSuccess(doc.id)
            }
            .addOnFailureListener { onFailure(it) }
    }

    // 2️⃣ SIMPAN GAMBAR: ROOM → STORAGE → FIRESTORE
    fun uploadGambar(
        context: Context,
        uri: Uri,
        tempatWisataId: String,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // 🔹 Simpan lokal (ROOM)
                val localPath = saveImageLocally(context, uri)
                val db = AppDatabase.getInstance(context)
                db.imageDao().insert(
                    ImageEntity(
                        localPath = localPath,
                        tempatWisataId = tempatWisataId
                    )
                )

                // 🔹 Upload ke Firebase Storage
                val filename = "images/${UUID.randomUUID()}.jpg"
                val ref = storage.reference.child(filename)

                ref.putFile(Uri.fromFile(File(localPath)))
                    .addOnSuccessListener {
                        ref.downloadUrl.addOnSuccessListener { url ->
                            firestore.collection("tempat_wisata")
                                .document(tempatWisataId)
                                .update("imageUrl", url.toString())
                                .addOnSuccessListener { onSuccess() }
                                .addOnFailureListener { onFailure(it) }
                        }
                    }
                    .addOnFailureListener { onFailure(it) }

            } catch (e: Exception) {
                onFailure(e)
            }
        }
    }

    // 3️⃣ LOAD DATA
    fun loadTempat(onResult: (List<TempatWisata>) -> Unit) {
        firestore.collection("tempat_wisata")
            .get()
            .addOnSuccessListener { result ->
                val data = result.documents.map { doc ->
                    TempatWisata(
                        id = doc.id,
                        nama = doc.getString("nama") ?: "",
                        deskripsi = doc.getString("deskripsi") ?: "",
                        imageUrl = doc.getString("imageUrl") ?: ""
                    )
                }
                onResult(data)
            }
    }

    // 4️⃣ DELETE
    fun deleteTempat(id: String, onSuccess: () -> Unit) {
        firestore.collection("tempat_wisata")
            .document(id)
            .delete()
            .addOnSuccessListener { onSuccess() }
    }
}
