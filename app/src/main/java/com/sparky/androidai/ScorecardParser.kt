package com.sparky.androidai

private const val SCORE_LABEL = "Score:" //No I18N
private const val STRONGEST_LABEL = "Strongest:" //No I18N
private const val WEAKEST_LABEL = "Weakest:" //No I18N
private const val STUDY_NEXT_LABEL = "Study next:" //No I18N
private val labels = listOf(SCORE_LABEL, STRONGEST_LABEL, WEAKEST_LABEL, STUDY_NEXT_LABEL)

data class Scorecard(val score: Int?, val strongest: String?, val weakest: String?, val studyNext: String?) {
    val isComplete: Boolean
        get() = score != null && strongest != null && weakest != null && studyNext != null
}

fun parseScorecard(reply: String): Scorecard {
    val sections = readLabelledSections(reply, labels)
    return Scorecard(
        score = sections[SCORE_LABEL]?.let(::readScore),
        strongest = sections[STRONGEST_LABEL]?.ifEmpty { null },
        weakest = sections[WEAKEST_LABEL]?.ifEmpty { null },
        studyNext = sections[STUDY_NEXT_LABEL]?.ifEmpty { null }
    )
}
