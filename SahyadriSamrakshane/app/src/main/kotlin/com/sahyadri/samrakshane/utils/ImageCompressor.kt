package com.sahyadri.samrakshane.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.exifinterface.media.ExifInterface
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Compresses captured images before upload to reduce storage costs
 * and improve upload speed, especially on low-bandwidth connections.
 */
@Singleton
class ImageCompressor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private const val MAX_WIDTH = 1280
        private const val MAX_HEIGHT = 960
        private const val JPEG_QUALITY = 80      // 0-100; 80 = good quality/size balance
        private const val MAX_FILE_SIZE_BYTES = 800_000L // 800 KB target
    }

    /**
     * Compresses the image at [inputPath] and saves to [outputPath].
     * Preserves EXIF orientation, downsizes if too large.
     *
     * @return the output file path on success, or the original path on failure.
     */
    fun compress(inputPath: String): String {
        return try {
            val inputFile = File(inputPath)
            if (!inputFile.exists()) return inputPath

            // Skip compression if file already small enough
            if (inputFile.length() <= MAX_FILE_SIZE_BYTES) {
                Timber.d("Image already small (${inputFile.length()} bytes), skipping compression")
                return inputPath
            }

            // Read EXIF rotation
            val exif = ExifInterface(inputPath)
            val rotation = when (exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL
            )) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }

            // Decode with inSampleSize to avoid OOM
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(inputPath, options)
            options.inSampleSize = calculateInSampleSize(options, MAX_WIDTH, MAX_HEIGHT)
            options.inJustDecodeBounds = false

            val bitmap = BitmapFactory.decodeFile(inputPath, options) ?: return inputPath

            // Rotate if needed
            val rotatedBitmap = if (rotation != 0f) {
                val matrix = Matrix().apply { postRotate(rotation) }
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
                    .also { if (it != bitmap) bitmap.recycle() }
            } else bitmap

            // Scale down
            val scaledBitmap = scaleBitmap(rotatedBitmap)
            if (scaledBitmap != rotatedBitmap) rotatedBitmap.recycle()

            // Write compressed output
            val outputFile = File(
                context.cacheDir,
                "compressed_${System.currentTimeMillis()}.jpg"
            )
            FileOutputStream(outputFile).use { out ->
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            }
            scaledBitmap.recycle()

            Timber.d("Compressed: ${inputFile.length()} → ${outputFile.length()} bytes")
            outputFile.absolutePath
        } catch (e: Exception) {
            Timber.e(e, "Image compression failed, using original")
            inputPath
        }
    }

    private fun scaleBitmap(bitmap: Bitmap): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= MAX_WIDTH && height <= MAX_HEIGHT) return bitmap

        val scaleX = MAX_WIDTH.toFloat() / width
        val scaleY = MAX_HEIGHT.toFloat() / height
        val scale = minOf(scaleX, scaleY)

        return Bitmap.createScaledBitmap(
            bitmap,
            (width * scale).toInt(),
            (height * scale).toInt(),
            true
        )
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight &&
                   (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }
}
