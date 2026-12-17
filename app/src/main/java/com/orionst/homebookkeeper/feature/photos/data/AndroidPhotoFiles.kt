package com.orionst.homebookkeeper.feature.photos.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.graphics.scale
import androidx.core.net.toUri
import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.Path
import okio.Path.Companion.toOkioPath

internal class AndroidPhotoFiles(private val context: Context) : PhotoFiles {
    private val photos = File(context.filesDir, "book_photos").apply {
        mkdirs()
    }
    override val cache = File(context.filesDir, "covers").toOkioPath()

    override fun uri(path: Path) = Uri.fromFile(path.toFile()).toString()

    override suspend fun importPhoto(source: String): String = withContext(Dispatchers.IO) {
        val uri = source.toUri()
        val external = uri.scheme in setOf("file", "content") &&
            !(uri.scheme == "file" && File(uri.path.orEmpty()).parentFile == photos)

        if (external) {
            val target = File(photos, "photo_${UUID.randomUUID()}.jpg")
            checkNotNull(context.contentResolver.openInputStream(uri)).use { input ->
                target.outputStream().use {
                    input.copyTo(it)
                }
            }
            Uri.fromFile(target).toString()
        } else {
            source
        }
    }

    override fun compress(uri: String): ByteArray {
        val bitmap = context.contentResolver.openInputStream(uri.toUri())?.use {
            BitmapFactory.decodeStream(it)
        } ?: throw LibraryFailure(Problem.Storage)

        val ratio = minOf(1.0, MAX_EDGE.toDouble() / maxOf(bitmap.width, bitmap.height))
        val image = bitmap.scale(
            width = (bitmap.width * ratio).toInt().coerceAtLeast(1),
            height = (bitmap.height * ratio).toInt().coerceAtLeast(1),
            filter = true,
        )
        if (bitmap !== image) bitmap.recycle()

        return try {
            (JPEG_QUALITY downTo 10 step 8)
                .asSequence()
                .map { quality ->
                    val output = ByteArrayOutputStream()
                    check(image.compress(Bitmap.CompressFormat.JPEG, quality, output))
                    output.toByteArray()
                }
                .firstOrNull {
                    it.size <= MAX_PHOTO_BYTES
                } ?: throw LibraryFailure(Problem.Storage)
        } finally {
            image.recycle()
        }
    }
}
