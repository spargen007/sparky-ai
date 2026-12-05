package com.sparky.androidai

private const val ROAST_LABEL = "Roast:" //No I18N
private const val FIX_LABEL = "Fix:" //No I18N
private const val SCORE_LABEL = "Score:" //No I18N
private const val CODE_FENCE = "```" //No I18N
private val labels = listOf(ROAST_LABEL, FIX_LABEL, SCORE_LABEL)

data class RoastResult(val roast: String?, val fix: String?, val score: Int?) {
    val isComplete: Boolean
        get() = roast != null && fix != null && score != null
}

fun parseRoast(reply: String): RoastResult {
    val sections = readLabelledSections(reply, labels)
    return RoastResult(
        roast = sections[ROAST_LABEL]?.ifEmpty { null },
        fix = sections[FIX_LABEL]?.lines()
            ?.filterNot { it.trim().startsWith(CODE_FENCE) }
            ?.joinToString("\n")
            ?.trim()
            ?.ifEmpty { null },
        score = sections[SCORE_LABEL]?.let(::readScore)
    )
}
