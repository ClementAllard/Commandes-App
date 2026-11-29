package com.example.appcommandesmarchenoel.utils

import android.content.Context
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import com.example.appcommandesmarchenoel.data.repository.DrinkRepository
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DrinkImageCache {
    private val cache = ConcurrentHashMap<Int, ImageBitmap>()

    fun get(res: Int): ImageBitmap? = cache[res]

    suspend fun preload(context: Context) {
        val resources = context.applicationContext.resources
        val ids = DrinkRepository.drinks.mapNotNull { it.imageRes }.distinct()
        withContext(Dispatchers.Default) {
            ids.forEach { id ->
                if (!cache.containsKey(id)) {
                    runCatching { ImageBitmap.imageResource(resources, id) }
                        .getOrNull()
                        ?.let { cache[id] = it }
                }
            }
        }
    }
}