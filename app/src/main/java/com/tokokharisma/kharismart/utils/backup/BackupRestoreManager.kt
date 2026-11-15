package com.tokokharisma.kharismart.utils.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.tokokharisma.kharismart.data.local.KharismartDatabase
import com.tokokharisma.kharismart.utils.media.ImageStorageHelper
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

object BackupRestoreManager {

    private fun getBackupDir(context: Context): File {
        val dir = File(context.cacheDir, "backup")
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * Creates a complete standalone ZIP backup:
     * 1. Forces SQLite WAL checkpoint (PRAGMA wal_checkpoint(TRUNCATE)) to ensure
     *    all in-flight transactions are committed to the main db file.
     * 2. Zips 'kharismart.db' and the 'product_photos/' directory.
     * 3. Returns the resulting ZIP File in cacheDir.
     */
    fun createBackupZip(context: Context, database: KharismartDatabase): Result<File> {
        return try {
            // 1. Truncate WAL to write all transactions into kharismart.db
            database.openHelper.writableDatabase.query("PRAGMA wal_checkpoint(TRUNCATE)").use { cursor ->
                cursor.moveToFirst()
            }

            val dbFile = context.getDatabasePath(KharismartDatabase.DATABASE_NAME)
            if (!dbFile.exists()) {
                return Result.failure(IllegalStateException("File database '${dbFile.name}' tidak ditemukan"))
            }

            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val zipFile = File(getBackupDir(context), "kharismart_backup_$timeStamp.zip")

            ZipOutputStream(BufferedOutputStream(FileOutputStream(zipFile))).use { zos ->
                // Add kharismart.db
                val dbEntry = ZipEntry(KharismartDatabase.DATABASE_NAME)
                zos.putNextEntry(dbEntry)
                FileInputStream(dbFile).use { fis ->
                    fis.copyTo(zos)
                }
                zos.closeEntry()

                // Add product_photos directory contents
                val photosDir = ImageStorageHelper.getPhotosDirectory(context)
                if (photosDir.exists() && photosDir.isDirectory) {
                    val photoFiles = photosDir.listFiles() ?: emptyArray()
                    for (photo in photoFiles) {
                        if (photo.isFile) {
                            val photoEntry = ZipEntry("product_photos/${photo.name}")
                            zos.putNextEntry(photoEntry)
                            FileInputStream(photo).use { fis ->
                                fis.copyTo(zos)
                            }
                            zos.closeEntry()
                        }
                    }
                }
            }

            Result.success(zipFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Shares backup ZIP using Android Share Intent via FileProvider.
     */
    fun shareBackupZip(context: Context, zipFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            zipFile
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/zip"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Backup Database Kharismart - ${zipFile.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        context.startActivity(Intent.createChooser(intent, "Simpan / Bagikan Backup ZIP"))
    }

    /**
     * Writes backup file to a user-selected SAF Uri.
     */
    fun writeBackupToUri(context: Context, zipFile: File, targetUri: Uri): Result<Unit> {
        return try {
            context.contentResolver.openOutputStream(targetUri)?.use { outputStream ->
                FileInputStream(zipFile).use { inputStream ->
                    inputStream.copyTo(outputStream)
                }
            } ?: return Result.failure(IllegalStateException("Gagal membuka output stream penyimpanan"))

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Restores database and product photos from a selected ZIP backup Uri.
     */
    fun restoreFromZipUri(
        context: Context,
        database: KharismartDatabase,
        sourceUri: Uri
    ): Result<Unit> {
        return try {
            val inputStream = context.contentResolver.openInputStream(sourceUri)
                ?: return Result.failure(IllegalStateException("Gagal membuka file backup yang dipilih"))

            restoreFromInputStream(context, database, inputStream)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Extracts and validates an incoming backup ZIP stream:
     * - Validates presence of required SQLite database file.
     * - Guarantees Zip Slip protection against directory traversal attacks.
     * Returns Result containing the extracted database File.
     */
    fun extractAndValidateZip(
        inputStream: InputStream,
        targetDir: File,
        requiredDbName: String = KharismartDatabase.DATABASE_NAME
    ): Result<File> {
        return try {
            if (!targetDir.exists()) targetDir.mkdirs()

            var foundDb = false
            ZipInputStream(BufferedInputStream(inputStream)).use { zis ->
                var entry: ZipEntry? = zis.nextEntry
                while (entry != null) {
                    val entryName = entry.name
                    if (entryName == requiredDbName) {
                        foundDb = true
                    }

                    val targetFile = File(targetDir, entryName)
                    // Security guard against Zip Slip vulnerability
                    val canonicalDest = targetFile.canonicalPath
                    val canonicalBase = targetDir.canonicalPath
                    if (!canonicalDest.startsWith(canonicalBase)) {
                        throw SecurityException("Zip entry ilegal: $entryName")
                    }

                    if (entry.isDirectory) {
                        targetFile.mkdirs()
                    } else {
                        targetFile.parentFile?.mkdirs()
                        FileOutputStream(targetFile).use { fos ->
                            zis.copyTo(fos)
                        }
                    }
                    zis.closeEntry()
                    entry = zis.nextEntry
                }
            }

            if (!foundDb) {
                targetDir.deleteRecursively()
                return Result.failure(IllegalArgumentException("File ZIP tidak valid: '$requiredDbName' tidak ditemukan"))
            }

            Result.success(File(targetDir, requiredDbName))
        } catch (e: Exception) {
            targetDir.deleteRecursively()
            Result.failure(e)
        }
    }

    /**
     * Restores database and product photos from a Zip InputStream.
     */
    fun restoreFromInputStream(
        context: Context,
        database: KharismartDatabase,
        inputStream: InputStream
    ): Result<Unit> {
        return try {
            val tempDir = File(context.cacheDir, "restore_temp_${System.currentTimeMillis()}")
            val extractResult = extractAndValidateZip(inputStream, tempDir)
            if (extractResult.isFailure) {
                return Result.failure(extractResult.exceptionOrNull() ?: Exception("Gagal mengekstrak backup"))
            }

            // Close existing database connections to release locks
            try {
                if (database.isOpen) {
                    database.close()
                }
            } catch (_: Exception) {}

            // Replace SQLite database files
            val dbFile = context.getDatabasePath(KharismartDatabase.DATABASE_NAME)
            val extractedDb = extractResult.getOrThrow()

            // Remove existing database, WAL, and SHM files
            val walFile = File(dbFile.parentFile, "${KharismartDatabase.DATABASE_NAME}-wal")
            val shmFile = File(dbFile.parentFile, "${KharismartDatabase.DATABASE_NAME}-shm")
            if (walFile.exists()) walFile.delete()
            if (shmFile.exists()) shmFile.delete()
            if (dbFile.exists()) dbFile.delete()

            extractedDb.copyTo(dbFile, overwrite = true)

            // Restore photos
            val extractedPhotosDir = File(tempDir, "product_photos")
            if (extractedPhotosDir.exists() && extractedPhotosDir.isDirectory) {
                val targetPhotosDir = ImageStorageHelper.getPhotosDirectory(context)
                extractedPhotosDir.listFiles()?.forEach { photo ->
                    if (photo.isFile) {
                        photo.copyTo(File(targetPhotosDir, photo.name), overwrite = true)
                    }
                }
            }

            // Clean up temp
            tempDir.deleteRecursively()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
