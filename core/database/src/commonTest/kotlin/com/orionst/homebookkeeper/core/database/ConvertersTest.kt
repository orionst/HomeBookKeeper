package com.orionst.homebookkeeper.core.database

import kotlin.test.Test
import kotlin.test.assertEquals

class ConvertersTest {
    @Test
    fun `test Converters type conversion`() {
        val converters = Converters()
        val list = listOf("url1", "url2", "url3")
        val json = converters.fromListToString(list)
        val restoredList = converters.fromStringToList(json)

        assertEquals(list, restoredList)
    }
}
