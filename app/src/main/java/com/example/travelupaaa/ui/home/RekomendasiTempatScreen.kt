package com.example.travelupaaa.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.travelupaaa.data.firestore.TempatWisataRepository
import com.example.travelupaaa.model.TempatWisata


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RekomendasiTempatScreen(
    onLogout: () -> Unit
) {

    var daftarTempatWisata by remember { mutableStateOf(emptyList<TempatWisata>()) }
    var showTambahDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        TempatWisataRepository.loadTempat { data ->
            daftarTempatWisata = data
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rekomendasi Tempat Wisata") },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showTambahDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah")
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp) // 🔥 biar FAB ga nutup item
            ) {
                items(daftarTempatWisata) { tempat ->
                    TempatItemEditable(
                        tempat = tempat,
                        onDelete = {
                            TempatWisataRepository.deleteTempat(
                                id = tempat.id,
                                onSuccess = {
                                    daftarTempatWisata =
                                        daftarTempatWisata.filter { it.id != tempat.id }
                                }
                            )
                        }
                    )
                }
            }

            if (showTambahDialog) {
                TambahTempatWisataDialog(
                    onDismiss = { showTambahDialog = false },
                    onTambah = {
                        TempatWisataRepository.loadTempat { data ->
                            daftarTempatWisata = data
                        }
                    }
                )
            }
        }
    }

}
