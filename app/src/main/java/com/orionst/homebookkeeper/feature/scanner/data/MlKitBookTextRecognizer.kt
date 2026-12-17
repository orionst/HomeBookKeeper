package com.orionst.homebookkeeper.feature.scanner.data

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.googlecode.tesseract.android.TessBaseAPI
import com.orionst.homebookkeeper.feature.scanner.domain.BookTextParser
import com.orionst.homebookkeeper.feature.scanner.domain.BookTextRecognizer
import com.orionst.homebookkeeper.feature.scanner.domain.RecognizedTextResult
import com.orionst.homebookkeeper.feature.scanner.domain.TextBlockInfo
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

class MlKitBookTextRecognizer(private val context: Context) : BookTextRecognizer {

    private val recognizer by lazy {
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    }

    override suspend fun recognizeTextFromUriString(uriString: String): RecognizedTextResult =
        withContext(Dispatchers.IO) {
            val uri = Uri.parse(uriString)
            val bilingual = try {
                recognizeBilingual(uri)
            } catch (_: java.io.IOException) {
                ""
            }

            val hasCyrillic = bilingual.any {
                it in 'А'..'я' || it == 'ё' || it == 'Ё'
            }

            if (!hasCyrillic) {
                try {
                    val image = InputImage.fromFilePath(context, uri)
                    val result = processMlKitText(recognizer.process(image).awaitTask())
                    if (result.rawText.isBlank()) BookTextParser.parseRawText(bilingual) else result
                } catch (error: Exception) {
                    if (bilingual.isBlank() || error is kotlinx.coroutines.CancellationException) {
                        throw error
                    }
                    BookTextParser.parseRawText(bilingual)
                }
            } else {
                BookTextParser.parseRawText(bilingual)
            }
        }

    private suspend fun recognizeBilingual(uri: Uri): String {
        val root = prepareModels(context.cacheDir.absolutePath)
        val engine = TessBaseAPI()
        return try {
            val bitmap = if (engine.init(root, "rus+eng")) {
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)
                }
            } else {
                null
            }

            if (bitmap != null) {
                try {
                    engine.setImage(bitmap)
                    engine.getUTF8Text().orEmpty()
                } finally {
                    bitmap.recycle()
                }
            } else {
                ""
            }
        } finally {
            engine.recycle()
        }
    }

    private fun processMlKitText(text: Text): RecognizedTextResult {
        val blockInfos = text.textBlocks.map { block ->
            val box = block.boundingBox
            TextBlockInfo(
                text = block.text,
                top = box?.top ?: 0,
                left = box?.left ?: 0,
                width = box?.width() ?: 0,
                height = box?.height() ?: 0,
                lines = block.lines.map {
                    it.text
                },
            )
        }
        return BookTextParser.parseBlocks(blockInfos)
    }
}

private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        cont.resume(result)
    }
    addOnFailureListener { exception ->
        cont.resumeWithException(exception)
    }
}
