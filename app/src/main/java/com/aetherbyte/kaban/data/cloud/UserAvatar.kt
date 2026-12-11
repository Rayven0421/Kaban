package com.aetherbyte.kaban.data.cloud

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.core.designsystem.components.AvatarInitial
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.URL

private object ProfileImageCache {
    private val memoryCache = LruCache<String, Bitmap>(10)

    fun get(key: String): Bitmap? = memoryCache.get(key)
    fun put(key: String, bitmap: Bitmap) {
        memoryCache.put(key, bitmap)
    }
}

@Composable
fun UserAvatar(
    photoUrl: String?,
    name: String?,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
) {
    val context = LocalContext.current
    var bitmap by remember(photoUrl) {
        mutableStateOf<Bitmap?>(photoUrl?.let { ProfileImageCache.get(it) })
    }

    LaunchedEffect(photoUrl) {
        if (photoUrl.isNullOrBlank() || bitmap != null) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            val cacheKey = photoUrl.hashCode().toString()
            val cachedFile = File(context.cacheDir, "avatar_$cacheKey.png")

            if (cachedFile.exists()) {
                val loaded = BitmapFactory.decodeFile(cachedFile.absolutePath)
                if (loaded != null) {
                    ProfileImageCache.put(photoUrl, loaded)
                    bitmap = loaded
                    return@withContext
                } else {
                    cachedFile.delete()
                }
            }

            try {
                val url = URL(photoUrl)
                val conn = url.openConnection()
                conn.setRequestProperty("Accept", "image/jpeg, image/png")
                conn.connectTimeout = 8_000
                conn.readTimeout = 8_000
                conn.getInputStream().use { inputStream ->
                    val downloaded = BitmapFactory.decodeStream(inputStream)
                    if (downloaded != null) {
                        try {
                            FileOutputStream(cachedFile).use { out ->
                                downloaded.compress(Bitmap.CompressFormat.PNG, 100, out)
                            }
                        } catch (e: Exception) {
                            android.util.Log.d("PROFILE_IMAGE", "Failed to cache avatar bitmap for URL: $photoUrl", e)
                        }
                        ProfileImageCache.put(photoUrl, downloaded)
                        bitmap = downloaded
                    } else {
                        android.util.Log.d("PROFILE_IMAGE", "BitmapFactory decoded null for URL: $photoUrl")
                    }
                }
            } catch (e: Exception) {
                android.util.Log.d("PROFILE_IMAGE", "Failed to download user avatar from URL: $photoUrl", e)
            }
        }
    }

    val currentBitmap = bitmap
    if (currentBitmap != null) {
        Image(
            bitmap = currentBitmap.asImageBitmap(),
            contentDescription = name,
            modifier = modifier
                .size(size)
                .clip(CircleShape),
            contentScale = ContentScale.Crop,
        )
    } else {
        AvatarInitial(
            name = name,
            modifier = modifier,
            size = size,
        )
    }
}
