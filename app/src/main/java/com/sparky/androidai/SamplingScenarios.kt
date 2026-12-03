package com.sparky.androidai

import androidx.annotation.StringRes

data class SamplingScenario(
    @StringRes val name: Int,
    @StringRes val sentence: Int,
    @StringRes val hint: Int?,
    val scores: Map<String, Double>,
    val correctWord: String? = null
)

private const val EMAIL_DATE = "14 March" //No I18N

val samplingScenarios = listOf(
    SamplingScenario(
        name = R.string.scenario_android,
        sentence = R.string.sentence_android,
        hint = null,
        scores = scores
    ),
    SamplingScenario(
        name = R.string.scenario_date,
        sentence = R.string.sentence_date,
        hint = R.string.hint_date,
        scores = mapOf(
            EMAIL_DATE to 4.0, "15 March" to 2.2, "14 May" to 1.8, //No I18N
            "10 March" to 1.5, "next week" to 0.8, "Monday" to 0.2, //No I18N
        ),
        correctWord = EMAIL_DATE
    ),
    SamplingScenario(
        name = R.string.scenario_birthday,
        sentence = R.string.sentence_birthday,
        hint = R.string.hint_birthday,
        scores = mapOf(
            "wonderful" to 3.0, "amazing" to 2.7, "magical" to 2.2, //No I18N
            "full of cake" to 1.8, "legendary" to 1.2, "sparkling" to 0.6, //No I18N
        )
    ),
)
