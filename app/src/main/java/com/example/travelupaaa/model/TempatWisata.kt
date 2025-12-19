package com.example.travelupaaa.model

data class TempatWisata(
    val id: String = "",
    val nama: String = "",
    val deskripsi: String = "",
    val gambarUriString: String? = null,   // lokal (Room)
    val imageUrl: String? = null            // cloud (Firebase Storage)
)
