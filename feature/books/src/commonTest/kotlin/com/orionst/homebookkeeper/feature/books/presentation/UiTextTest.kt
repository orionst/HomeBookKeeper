package com.orionst.homebookkeeper.feature.books.presentation

import com.orionst.homebookkeeper.feature.books.resources.Res
import com.orionst.homebookkeeper.feature.books.resources.delete
import com.orionst.homebookkeeper.feature.books.resources.save
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class UiTextTest {

    @Test
    fun `DynamicString equals hashCode toString copy work correctly`() {
        val str1 = UiText.DynamicString("Hello")
        val str2 = UiText.DynamicString("Hello")
        val str3 = UiText.DynamicString("World")

        assertEquals(str1, str2)
        assertEquals(str1.hashCode(), str2.hashCode())
        assertNotEquals(str1, str3)

        val copied = str1.copy(value = "World")
        assertEquals(str3, copied)
        assertEquals("DynamicString(value=Hello)", str1.toString())
    }

    @Test
    fun `StringResource equals hashCode toString copy work with structural equality`() {
        val res1 = UiText.StringResource(Res.string.save, listOf("Arg1", 42))
        val res2 = UiText.StringResource(Res.string.save, listOf("Arg1", 42))
        val res3 = UiText.StringResource(Res.string.save, listOf("Arg1", 43))
        val res4 = UiText.StringResource(Res.string.delete, listOf("Arg1", 42))

        assertEquals(res1, res2)
        assertEquals(res1.hashCode(), res2.hashCode())
        assertNotEquals(res1, res3)
        assertNotEquals(res1, res4)

        val copied = res1.copy(resId = Res.string.delete)
        assertEquals(res4, copied)
        assertEquals("StringResource(resId=${Res.string.save}, args=[Arg1, 42])", res1.toString())
    }

    @Test
    fun `StringResource secondary constructor supports vararg`() {
        val resFromList = UiText.StringResource(Res.string.save, listOf("test", 1))
        val resFromVararg = UiText.StringResource(Res.string.save, "test", 1)
        val resFromArray = UiText.StringResource(Res.string.save, *arrayOf<Any>("test", 1))

        assertEquals(resFromList, resFromVararg)
        assertEquals(resFromList, resFromArray)
        assertEquals(resFromList.hashCode(), resFromVararg.hashCode())
        assertEquals(resFromList.hashCode(), resFromArray.hashCode())
    }
}
