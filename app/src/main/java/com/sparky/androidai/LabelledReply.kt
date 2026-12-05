package com.sparky.androidai

private const val MAX_SCORE = 10
private val firstNumber = Regex("\\d+") //No I18N

fun readLabelledSections(reply: String, labels: List<String>): Map<String, String> {
    val sections = mutableMapOf<String, StringBuilder>()
    var currentSection: StringBuilder? = null
    reply.lines().forEach { line ->
        val unmarked = line.trim().trimStart('*', '#', '-', ' ')
        val label = labels.firstOrNull { unmarked.startsWith(it, ignoreCase = true) }
        if (label != null) {
            val section = StringBuilder(unmarked.substring(label.length).trimStart('*', ' '))
            sections[label] = section
            currentSection = section
        } else {
            currentSection?.append('\n')?.append(line)
        }
    }
    return sections.mapValues { it.value.toString().trim() }
}

fun readScore(text: String): Int? = firstNumber.find(text)?.value?.toIntOrNull()?.coerceIn(0, MAX_SCORE)
