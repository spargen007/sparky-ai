package com.sparky.androidai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoastParserTest {

    @Test
    fun readsAllThreeLabels() {
        val result = parseRoast(
            "Roast: Three !! in one line.\nFix: val name = user?.name ?: \"Guest\"\nScore: 2/10" //No I18N
        )
        assertEquals("Three !! in one line.", result.roast) //No I18N
        assertEquals("val name = user?.name ?: \"Guest\"", result.fix) //No I18N
        assertEquals(2, result.score)
        assertTrue(result.isComplete)
    }

    @Test
    fun keepsAFixThatHasSeveralLines() {
        val result = parseRoast(
            "Roast: Slow.\nFix:\n```kotlin\nsuspend fun loadUsers() {\n    delay(5000)\n}\n```\nScore: 4/10" //No I18N
        )
        assertEquals("suspend fun loadUsers() {\n    delay(5000)\n}", result.fix) //No I18N
        assertEquals(4, result.score)
    }

    @Test
    fun readsLabelsWrittenInBold() {
        val result = parseRoast("**Roast:** Bold move.\n**Fix:** val x = 1\n**Score:** 7/10") //No I18N
        assertEquals("Bold move.", result.roast) //No I18N
        assertEquals(7, result.score)
        assertTrue(result.isComplete)
    }

    @Test
    fun isNotCompleteWhenALabelIsMissing() {
        val result = parseRoast("Roast: No fix for you.\nScore: 1/10") //No I18N
        assertNull(result.fix)
        assertFalse(result.isComplete)
    }

    @Test
    fun plainReplyHasNoParts() {
        val result = parseRoast("This code blocks the main thread.") //No I18N
        assertNull(result.roast)
        assertNull(result.score)
        assertFalse(result.isComplete)
    }

    @Test
    fun scoreStaysBetweenZeroAndTen() {
        assertEquals(10, parseRoast("Score: 11/10").score) //No I18N
    }
}
