package com.sparky.androidai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScorecardParserTest {

    @Test
    fun readsAllFourLabels() {
        val scorecard = parseScorecard(
            "Score: 7/10\nStrongest: Answer 1, clear on state\nWeakest: Answer 4, vague\nStudy next: Side effects" //No I18N
        )
        assertEquals(7, scorecard.score)
        assertEquals("Answer 1, clear on state", scorecard.strongest) //No I18N
        assertEquals("Answer 4, vague", scorecard.weakest) //No I18N
        assertEquals("Side effects", scorecard.studyNext) //No I18N
        assertTrue(scorecard.isComplete)
    }

    @Test
    fun isNotCompleteWhenALabelIsMissing() {
        val scorecard = parseScorecard("Score: 5/10\nStrongest: Answer 2") //No I18N
        assertNull(scorecard.studyNext)
        assertFalse(scorecard.isComplete)
    }

    @Test
    fun plainReplyHasNoParts() {
        val scorecard = parseScorecard("What does remember do in Compose?") //No I18N
        assertNull(scorecard.score)
        assertFalse(scorecard.isComplete)
    }

    @Test
    fun usageCostUsesInputAndOutputPrices() {
        assertEquals(2.8, Usage(input = 1_000_000, output = 1_000_000).usd, 1e-9)
    }
}
