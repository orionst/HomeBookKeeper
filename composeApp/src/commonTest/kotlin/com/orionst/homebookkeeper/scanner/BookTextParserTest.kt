package com.orionst.homebookkeeper.scanner

import com.orionst.homebookkeeper.feature.scanner.domain.BookTextParser
import com.orionst.homebookkeeper.feature.scanner.domain.TextBlockInfo
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BookTextParserTest {

    @Test
    fun `test parseBlocks selects largest area block as candidate title`() {
        val titleBlock = TextBlockInfo(
            text = "WAR AND PEACE",
            top = 100,
            left = 50,
            width = 400,
            height = 200,
            lines = listOf("WAR AND PEACE"),
        )
        val authorBlock = TextBlockInfo(
            text = "Leo Tolstoy",
            top = 350,
            left = 50,
            width = 200,
            height = 50,
            lines = listOf("Leo Tolstoy"),
        )

        val result = BookTextParser.parseBlocks(listOf(authorBlock, titleBlock))

        assertEquals("WAR AND PEACE", result.candidateTitle)
        assertEquals("Leo Tolstoy", result.candidateDescription)
        assertTrue(result.rawText.contains("WAR AND PEACE"))
        assertTrue(result.rawText.contains("Leo Tolstoy"))
    }

    @Test
    fun `test parseBlocks handles multi-line title block correctly`() {
        val multiLineTitleBlock = TextBlockInfo(
            text = "The Lord of the Rings\nVolume 1: The Fellowship of the Ring",
            top = 50,
            left = 20,
            width = 300,
            height = 150,
            lines = listOf(
                "The Lord of the Rings",
                "Volume 1: The Fellowship of the Ring",
            ),
        )
        val subtitleBlock = TextBlockInfo(
            text = "J.R.R. Tolkien",
            top = 220,
            left = 20,
            width = 150,
            height = 40,
            lines = listOf("J.R.R. Tolkien"),
        )

        val result = BookTextParser.parseBlocks(listOf(multiLineTitleBlock, subtitleBlock))

        assertEquals("The Lord of the Rings", result.candidateTitle)
        assertTrue(result.candidateDescription.contains("Volume 1: The Fellowship of the Ring"))
        assertTrue(result.candidateDescription.contains("J.R.R. Tolkien"))
    }

    @Test
    fun `test parseBlocks with empty blocks list returns empty result`() {
        val result = BookTextParser.parseBlocks(emptyList())

        assertEquals("", result.candidateTitle)
        assertEquals("", result.candidateDescription)
        assertEquals("", result.rawText)
        assertTrue(result.textBlocks.isEmpty())
    }

    @Test
    fun `test parseRawText fallback`() {
        val raw = "1984\nGeorge Orwell\nA dystopian social science fiction novel"
        val result = BookTextParser.parseRawText(raw)

        assertEquals("1984", result.candidateTitle)
        assertEquals(
            "George Orwell\nA dystopian social science fiction novel",
            result.candidateDescription,
        )
        assertEquals(raw, result.rawText)
    }
}
