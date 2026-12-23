package com.example.service

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Safely decodes and downscales user-selected Photo Picker images so multimodal
 * Gemini Vision payloads remain crisp for handwriting recognition while staying well under 20MB.
 */
object ImageUtils {
    suspend fun decodeScaledBitmaps(
        context: Context,
        uris: List<Uri>,
        maxDimension: Int = 1400
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        uris.mapNotNull { uri ->
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
                val longest = maxOf(bounds.outWidth, bounds.outHeight)
                var sampleSize = 1
                while (longest / sampleSize > maxDimension) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                }
            }.getOrNull()
        }
    }
}
