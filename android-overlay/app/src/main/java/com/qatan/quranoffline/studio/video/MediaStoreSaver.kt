package com.qatan.quranoffline.studio.video

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object MediaStoreSaver {

    suspend fun saveVideoToGallery(context: Context, videoFile: File, displayTitle: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                if (!videoFile.exists()) {
                    return@withContext Result.failure(IllegalStateException("ملف الفيديو غير موجود"))
                }
                val safeName = "Tilawah_${System.currentTimeMillis()}.mp4"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Video.Media.DISPLAY_NAME, safeName)
                        put(MediaStore.Video.Media.TITLE, displayTitle)
                        put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                        put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/AlMoshaf-Montage")
                        put(MediaStore.Video.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                        ?: return@withContext Result.failure(IllegalStateException("تعذر إنشاء سجل الفيديو في المعرض"))

                    resolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(videoFile).use { input ->
                            input.copyTo(out)
                        }
                    } ?: return@withContext Result.failure(IllegalStateException("تعذر الكتابة إلى المعرض"))

                    values.clear()
                    values.put(MediaStore.Video.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    Result.success("تم حفظ الفيديو في المعرض (Movies/AlMoshaf-Montage)")
                } else {
                    @Suppress("DEPRECATION")
                    val moviesDir = File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES),
                        "AlMoshaf-Montage"
                    )
                    if (!moviesDir.exists()) moviesDir.mkdirs()
                    val dest = File(moviesDir, safeName)
                    videoFile.copyTo(dest, overwrite = true)
                    Result.success("تم حفظ الفيديو في ${dest.absolutePath}")
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    suspend fun saveImageToGallery(context: Context, bitmap: Bitmap, displayTitle: String): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val safeName = "TilawahCover_${System.currentTimeMillis()}.png"
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Images.Media.DISPLAY_NAME, safeName)
                        put(MediaStore.Images.Media.TITLE, displayTitle)
                        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AlMoshaf-Montage")
                        put(MediaStore.Images.Media.IS_PENDING, 1)
                    }
                    val resolver = context.contentResolver
                    val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                        ?: return@withContext Result.failure(IllegalStateException("تعذر إنشاء صورة الغلاف"))

                    resolver.openOutputStream(uri)?.use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    } ?: return@withContext Result.failure(IllegalStateException("تعذر حفظ صورة الغلاف"))

                    values.clear()
                    values.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    Result.success("تم حفظ صورة الغلاف في المعرض (Pictures/AlMoshaf-Montage)")
                } else {
                    @Suppress("DEPRECATION")
                    val picDir = File(
                        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                        "AlMoshaf-Montage"
                    )
                    if (!picDir.exists()) picDir.mkdirs()
                    val dest = File(picDir, safeName)
                    FileOutputStream(dest).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    Result.success("تم حفظ الغلاف في ${dest.absolutePath}")
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun shareVideo(context: Context, videoFile: File, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            videoFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(shareIntent, "مشاركة فيديو التلاوة")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
