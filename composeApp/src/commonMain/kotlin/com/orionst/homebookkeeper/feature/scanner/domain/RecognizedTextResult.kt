package com.orionst.homebookkeeper.feature.scanner.domain

data class RecognizedTextResult(
    val rawText: String = "",
    val candidateTitle: String = "",
    val candidateDescription: String = "",
    val textBlocks: List<String> = emptyList(),
)
