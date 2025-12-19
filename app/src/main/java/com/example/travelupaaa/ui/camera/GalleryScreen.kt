package com.example.travelupaaa.ui.camera

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.travelupaaa.data.local.ImageDao
import java.io.File
import android.net.Uri

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GalleryScreen(
    imageDao: ImageDao,
    onImageSelected: (Uri) -> Unit,
    onBack: () -> Unit
) {
    val images by imageDao.getAllImages()
        .collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gallery") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { padding ->

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(8.dp)
        ) {
            items(images) { image ->
                Image(
                    painter = rememberAsyncImagePainter(
                        File(image.localPath)
                    ),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(4.dp)
                        .size(120.dp)
                        .clickable {
                            onImageSelected(
                                Uri.fromFile(File(image.localPath))
                            )
                        }
                )
            }
        }
    }
}
