package com.notix.grades.domain.model

/** Calculates weighted grade averages, optionally restricted to one category. */
object GradeAverages {
    fun calculate(grades: Iterable<Grade>, type: GradeType? = null): Double? {
        val selected = grades.filter { type == null || it.type == type }
        val weight = selected.sumOf { it.weight.toDouble() }
        if (weight <= 0.0) return null
        return (selected.sumOf { it.points.toDouble() * it.weight.toDouble() } / weight).roundTwo()
    }

    /** Averages subject averages weighted by subjectWeight so subjects contribute proportionally. */
    fun overall(subjects: Iterable<Subject>): Double? {
        val withAverage = subjects.filter { it.average != null }
        if (withAverage.isEmpty()) return null
        val totalWeight = withAverage.sumOf { it.subjectWeight.toDouble() }
        if (totalWeight <= 0.0) return null
        return (withAverage.sumOf { it.average!! * it.subjectWeight.toDouble() } / totalWeight).roundTwo()
    }

    /** Returns the subject with the highest and the one with the lowest average (higher points = better). */
    fun bestAndWorst(subjects: Iterable<Subject>): BestAndWorst {
        val withAverage = subjects.filter { it.average != null }
        if (withAverage.isEmpty()) return BestAndWorst(null, null)
        return BestAndWorst(
            best = withAverage.maxByOrNull { it.average!! },
            worst = withAverage.minByOrNull { it.average!! }
        )
    }

    /** Checks for subjects with no grades or too few grades (less than minCount). */
    fun insufficientGrades(subjects: Iterable<Subject>, minCount: Int = 2): List<Subject> {
        return subjects.filter { it.gradeCount < minCount }.toList()
    }

    data class BestAndWorst(val best: Subject?, val worst: Subject?)

    private fun Double.roundTwo(): Double = kotlin.math.round(this * 100.0) / 100.0
}
