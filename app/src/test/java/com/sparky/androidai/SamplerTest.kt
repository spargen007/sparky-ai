package com.sparky.androidai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SamplerTest {

    @Test
    fun probabilitiesAddUpToOneAtEveryTemperature() {
        listOf(0.1, 0.5, 1.0, 2.0).forEach { temperature ->
            assertEquals(1.0, probabilities(scores, temperature).sumOf { it.second }, 1e-9)
        }
    }

    @Test
    fun shortlistProbabilitiesAddUpToOne() {
        val kept = shortlist(probabilities(scores, 1.0), topK = 3, topP = 0.9)
        assertEquals(1.0, kept.sumOf { it.second }, 1e-9)
    }

    @Test
    fun topKOneAlwaysPicksFlexible() {
        listOf(0.1, 1.0, 2.0).forEach { temperature ->
            val kept = shortlist(probabilities(scores, temperature), topK = 1, topP = 1.0)
            repeat(100) {
                assertEquals("flexible", pick(kept)) //No I18N
            }
        }
    }

    @Test
    fun lowTemperatureFavoursTheTopWordMoreThanHighTemperature() {
        val topChanceWhenCold = probabilities(scores, 0.2).first().second
        val topChanceWhenHot = probabilities(scores, 2.0).first().second
        assertTrue(topChanceWhenCold > topChanceWhenHot)
    }
}
