package com.orionst.homebookkeeper.feature.scanner.data

import com.orionst.homebookkeeper.feature.scanner.domain.BookTextParser
import com.orionst.homebookkeeper.feature.scanner.domain.BookTextRecognizer
import com.orionst.homebookkeeper.feature.scanner.domain.RecognizedTextResult
import com.orionst.homebookkeeper.feature.scanner.domain.TextBlockInfo
import java.io.File
import java.net.URI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.bytedeco.leptonica.global.leptonica.pixDestroy
import org.bytedeco.leptonica.global.leptonica.pixRead
import org.bytedeco.tesseract.TessBaseAPI

internal class DesktopRecognizer(private val root: File) : BookTextRecognizer {
    override suspend fun recognizeTextFromUriString(uriString: String): RecognizedTextResult =
        withContext(Dispatchers.IO) {
            val models = File(prepareModels(root.absolutePath), "tessdata")
            TessBaseAPI().use { api ->
                check(api.Init(models.absolutePath, "rus+eng") == 0)
                val image = checkNotNull(pixRead(File(URI(uriString)).absolutePath))
                try {
                    api.SetImage(image)
                    val tsv = checkNotNull(api.GetTSVText(0)).use {
                        it.string
                    }
                    BookTextParser.parseBlocks(lines(tsv))
                } finally {
                    api.End()
                    pixDestroy(image)
                }
            }
        }

    // Tesseract TSV levels 4 and 5 describe a line and its words respectively.
    private fun lines(tsv: String): List<TextBlockInfo> = buildList {
        var bounds: List<String>? = null
        val words = mutableListOf<String>()
        fun flush() {
            val box = bounds
            if (box != null) {
                if (words.isNotEmpty()) {
                    add(
                        TextBlockInfo(
                            words.joinToString(" "),
                            box[7].toInt(),
                            box[6].toInt(),
                            box[8].toInt(),
                            box[9].toInt(),
                        )
                    )
                }
                words.clear()
            }
        }
        for (row in tsv.lineSequence()) {
            val fields = row.split('\t', limit = 12)
            when (fields.first()) {
                "4" -> {
                    flush()
                    bounds = fields
                }
                "5" -> words.add(fields.last())
            }
        }
        flush()
    }
}
