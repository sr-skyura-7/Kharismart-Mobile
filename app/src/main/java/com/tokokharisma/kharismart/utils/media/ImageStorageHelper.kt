package com.tokokharisma.kharismart.utils.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ImageStorageHelper {

    private const val FOLDER_NAME = "product_photos"
    private const val MAX_DIMENSION = 1200
    private const val JPEG_QUALITY = 80
    private const val MAX_FILE_SIZE_BYTES = 1024 * 1024 // 1 MB

    fun getPhotosDirectory(context: Context): File {
        val dir = File(context.filesDir, FOLDER_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun getPhotoFile(context: Context, fileName: String?): File? {
        if (fileName.isNullOrBlank()) return null
        val file = File(getPhotosDirectory(context), fileName)
        return if (file.exists()) file else null
    }

    /**
     * Reads image from content Uri, scales down to max 1200px, compresses to JPEG 80% (<1MB),
     * and saves to internal storage. Returns the generated filename "{UUID}.jpg".
     */
    fun saveImageFromUri(context: Context, uri: Uri): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val boundsOptions = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(inputStream, null, boundsOptions)
            inputStream.close()

            // Calculate inSampleSize
            var sampleSize = 1
            var origWidth = boundsOptions.outWidth
            var origHeight = boundsOptions.outHeight
            while (origWidth > MAX_DIMENSION || origHeight > MAX_DIMENSION) {
                origWidth /= 2
                origHeight /= 2
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            val decodeStream = context.contentResolver.openInputStream(uri) ?: return null
            val bitmap = BitmapFactory.decodeStream(decodeStream, null, decodeOptions) ?: return null
            decodeStream.close()

            // Scale precisely if still larger than MAX_DIMENSION
            val scaledBitmap = scaleBitmap(bitmap, MAX_DIMENSION)

            val fileName = "${UUID.randomUUID()}.jpg"
            val targetFile = File(getPhotosDirectory(context), fileName)

            var quality = JPEG_QUALITY
            var byteArray: ByteArray
            do {
                val byteStream = ByteArrayOutputStream()
                scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, byteStream)
                byteArray = byteStream.toByteArray()
                quality -= 5
            } while (byteArray.size > MAX_FILE_SIZE_BYTES && quality > 20)

            FileOutputStream(targetFile).use { fos ->
                fos.write(byteArray)
                fos.flush()
            }

            fileName
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun scaleBitmap(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) {
            return bitmap
        }

        val ratio = width.toFloat() / height.toFloat()
        val newWidth: Int
        val newHeight: Int
        if (width > height) {
            newWidth = maxDimension
            newHeight = (maxDimension / ratio).toInt()
        } else {
            newHeight = maxDimension
            newWidth = (maxDimension * ratio).toInt()
        }

        return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
    }

    fun deletePhoto(context: Context, fileName: String?): Boolean {
        if (fileName.isNullOrBlank()) return false
        val file = File(getPhotosDirectory(context), fileName)
        return if (file.exists()) file.delete() else false
    }
}
