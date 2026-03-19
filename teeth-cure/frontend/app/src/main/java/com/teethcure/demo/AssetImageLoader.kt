package com.teethcure.demo

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private suspend fun loadBitmap(
    context: Context,
    path: String,
): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val inputStream = if (path.startsWith("http://") || path.startsWith("https://")) {
            URL(path).openStream()
        } else {
            context.assets.open(path)
        }
        inputStream.use { input ->
            BitmapFactory.decodeStream(input)?.asImageBitmap()
        }
    }.getOrNull()
}

@Composable
fun rememberImageBitmap(path: String): ImageBitmap? {
    val context = LocalContext.current
    var bitmap by remember(path) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(path, context) {
        bitmap = loadBitmap(context, path)
    }
    return bitmap
}
