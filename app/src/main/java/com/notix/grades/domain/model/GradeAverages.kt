package com.notix.grades.domain.model

/** Calculates weighted grade averages, optionally restricted to one category. */
object GradeAverages {
    fun calculate(grades: Iterable<Grade>, type: GradeType? = null): Double? {
        val selected = grades.filter { type == null || it.type == type }
        val weight = selected.sumOf { it.weight.toDouble() }
        if (weight <= 0.0) return null
        return (selected.sumOf { it.points.toDouble() * it.weight.toDouble() } / weight).roundTwo()
    }

    /** Averages subject averages equally so subjects contribute evenly to the dashboard. */
    fun overall(subjects: Iterable<Double?>): Double? {
        val values = subjects.filterNotNull()
        if (values.isEmpty()) return null
        return (values.sum() / values.size).roundTwo()
    }

    private fun Double.roundTwo(): Double = kotlin.math.round(this * 100.0) / 100.0
}
