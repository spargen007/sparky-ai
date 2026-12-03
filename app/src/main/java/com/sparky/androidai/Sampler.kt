package com.sparky.androidai

import kotlin.math.exp
import kotlin.random.Random

val scores = mapOf(
    "flexible" to 3.0, "open" to 2.6, "fun" to 2.0, //No I18N
    "everywhere" to 1.4, "chaotic" to 0.6, "purple" to -1.0, //No I18N
)

fun probabilities(
    scores: Map<String, Double>,
    temperature: Double,
): List<Pair<String, Double>> {
    val weights = scores.mapValues { exp(it.value / temperature) }
    val total = weights.values.sum()
    return weights.map { (word, weight) -> word to weight / total }
        .sortedByDescending { it.second }
}

fun shortlist(
    words: List<Pair<String, Double>>,
    topK: Int,
    topP: Double,
): List<Pair<String, Double>> {
    var sum = 0.0
    val kept = words.take(topK).takeWhile { (_, probability) ->
        (sum < topP).also { sum += probability }
    }
    val total = kept.sumOf { it.second }
    return kept.map { (word, probability) -> word to probability / total }
}

fun pick(words: List<Pair<String, Double>>): String {
    var remaining = Random.nextDouble()
    for ((word, probability) in words) {
        remaining -= probability
        if (remaining < 0) return word
    }
    return words.last().first
}
