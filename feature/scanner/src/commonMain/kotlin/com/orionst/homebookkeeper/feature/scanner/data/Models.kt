package com.orionst.homebookkeeper.feature.scanner.data

import com.orionst.homebookkeeper.feature.scanner.resources.Res
import kotlin.uuid.Uuid
import okio.FileSystem
import okio.Path.Companion.toPath
import org.jetbrains.compose.resources.ExperimentalResourceApi

// Both native engines require real files. Copy the packaged models once per version.
@OptIn(ExperimentalResourceApi::class)
suspend fun prepareModels(root: String): String {
    val base = root.toPath() / "ocr-4.1.0"
    val directory = base / "tessdata"
    val files = FileSystem.SYSTEM
    files.createDirectories(directory)
    for (model in listOf("eng.traineddata", "rus.traineddata")) {
        val target = directory / model
        if (files.exists(target)) continue
        val temp = directory / Uuid.random().toString()
        try {
            val data = Res.readBytes("files/tessdata/$model")
            files.write(temp) {
                write(data)
            }
            files.atomicMove(temp, target)
        } finally {
            files.delete(temp)
        }
    }
    return base.toString()
}
