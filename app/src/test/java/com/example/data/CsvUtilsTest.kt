package com.example.data

import org.junit.Assert.assertEquals
import org.junit.Test

class CsvUtilsTest {

    @Test
    fun `plain text is unchanged`() {
        assertEquals("Chicken rice", csvField("Chicken rice"))
    }

    @Test
    fun `comma forces quotes`() {
        assertEquals("\"Rice, chicken\"", csvField("Rice, chicken"))
    }

    @Test
    fun `inner quotes are doubled`() {
        assertEquals("\"5\"\" nail\"", csvField("5\" nail"))
    }

    @Test
    fun `line breaks become spaces`() {
        assertEquals("line one line two", csvField("line one\nline two"))
        assertEquals("a b", csvField("a\r\nb"))
    }

    @Test
    fun `formula starters are neutralised`() {
        assertEquals("'=SUM(A1:A2)", csvField("=SUM(A1:A2)"))
        assertEquals("'+1", csvField("+1"))
        assertEquals("'-1", csvField("-1"))
        assertEquals("'@cmd", csvField("@cmd"))
    }

    @Test
    fun `empty string stays empty`() {
        assertEquals("", csvField(""))
    }
}
