package com.orionst.homebookkeeper.feature.photos.data

import com.orionst.homebookkeeper.core.domain.LibraryFailure
import com.orionst.homebookkeeper.core.domain.Problem
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import java.net.URI
import java.util.UUID
import javax.imageio.IIOImage
import javax.imageio.ImageIO
import javax.imageio.ImageWriteParam
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.Path
import okio.Path.Companion.toOkioPath

internal class DesktopPhotoFiles(private val root: File) : PhotoFiles {
    private val photos = File(root, "book_photos").apply {
        mkdirs()
    }
    override val cache = File(root, "covers").toOkioPath()

    override fun uri(path: Path) = path.toFile().toPath().toUri().toString()

    override suspend fun importPhoto(source: String) = withContext(Dispatchers.IO) {
        val file = if (source.startsWith("file:")) File(URI(source)) else null
        if (file != null && file.parentFile != photos) {
            val target = File(photos, "${UUID.randomUUID()}.${file.extension}")
            file.copyTo(target).toPath().toUri().toString()
        } else {
            source
        }
    }

    override fun compress(uri: String): ByteArray {
        val image = ImageIO.read(File(URI(uri))) ?: throw LibraryFailure(Problem.Storage)
        val ratio = minOf(1.0, MAX_EDGE.toDouble() / maxOf(image.width, image.height))
        val scaled = BufferedImage(
            (image.width * ratio).toInt().coerceAtLeast(1),
            (image.height * ratio).toInt().coerceAtLeast(1),
            BufferedImage.TYPE_INT_RGB,
        )
        val graphics = scaled.createGraphics()
        try {
            graphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR,
            )
            graphics.drawImage(image, 0, 0, scaled.width, scaled.height, null)
        } finally {
            graphics.dispose()
        }
        val compressed = (JPEG_QUALITY downTo 10 step 8)
            .asSequence()
            .map { quality ->
                val output = ByteArrayOutputStream()
                val writer = ImageIO.getImageWritersByFormatName("jpeg").next()
                try {
                    ImageIO.createImageOutputStream(output).use {
                        writer.output = it
                        val settings = writer.defaultWriteParam.apply {
                            compressionMode = ImageWriteParam.MODE_EXPLICIT
                            compressionQuality = quality / 100f
                        }
                        writer.write(null, IIOImage(scaled, null, null), settings)
                    }
                } finally {
                    writer.dispose()
                }
                output.toByteArray()
            }
            .firstOrNull {
                it.size <= MAX_PHOTO_BYTES
            }

        return compressed ?: throw LibraryFailure(Problem.Storage)
    }
}
