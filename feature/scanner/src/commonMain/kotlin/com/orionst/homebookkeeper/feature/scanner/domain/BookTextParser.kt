package com.orionst.homebookkeeper.feature.scanner.domain

data class TextBlockInfo(
    val text: String,
    val top: Int = 0,
    val left: Int = 0,
    val width: Int = 0,
    val height: Int = 0,
    val lines: List<String> = emptyList(),
)

object BookTextParser {

    fun parseBlocks(blocks: List<TextBlockInfo>): RecognizedTextResult {
        val validBlocks = blocks.filter {
            it.text.isNotBlank()
        }

        return if (validBlocks.isNotEmpty()) {
            // Prefer larger blocks and those closer to the top.
            val hasBoundingBoxes = validBlocks.any {
                it.width > 0 && it.height > 0
            }
            val titleBlock = validBlocks.maxByOrNull { block ->
                if (hasBoundingBoxes) {
                    val area = block.width * block.height
                    area * 10 - block.top
                } else {
                    // Fallback scoring: top position and length
                    (1000 - block.top) + (block.text.length * 5)
                }
            } ?: validBlocks.first()

            val candidateTitle: String
            val extraLinesFromTitleBlock = mutableListOf<String>()

            if (titleBlock.lines.isNotEmpty()) {
                candidateTitle = titleBlock.lines.first().trim()
                if (titleBlock.lines.size > 1) {
                    extraLinesFromTitleBlock.addAll(
                        titleBlock.lines.drop(1).map {
                            it.trim()
                        }
                    )
                }
            } else {
                val lines = titleBlock.text
                    .lines()
                    .map {
                        it.trim()
                    }
                    .filter {
                        it.isNotBlank()
                    }
                candidateTitle = lines.firstOrNull() ?: titleBlock.text.trim()
                if (lines.size > 1) {
                    extraLinesFromTitleBlock.addAll(lines.drop(1))
                }
            }

            val descriptionParts = mutableListOf<String>()
            if (extraLinesFromTitleBlock.isNotEmpty()) {
                descriptionParts.add(extraLinesFromTitleBlock.joinToString("\n"))
            }

            validBlocks
                .filter {
                    it != titleBlock
                }
                .forEach { block ->
                    val blockText = block.text.trim()
                    if (blockText.isNotBlank()) {
                        descriptionParts.add(blockText)
                    }
                }

            val candidateDescription = descriptionParts.joinToString("\n\n")
            val rawText = validBlocks.joinToString("\n\n") {
                it.text.trim()
            }

            RecognizedTextResult(
                rawText = rawText,
                candidateTitle = candidateTitle,
                candidateDescription = candidateDescription,
                textBlocks = validBlocks.map {
                    it.text.trim()
                },
            )
        } else {
            RecognizedTextResult()
        }
    }

    fun parseRawText(rawText: String): RecognizedTextResult {
        val lines = rawText
            .lines()
            .map {
                it.trim()
            }
            .filter {
                it.isNotBlank()
            }

        return if (lines.isNotEmpty()) {
            RecognizedTextResult(
                rawText = rawText.trim(),
                candidateTitle = lines.first(),
                candidateDescription = lines.drop(1).joinToString("\n"),
                textBlocks = lines,
            )
        } else {
            RecognizedTextResult()
        }
    }
}
