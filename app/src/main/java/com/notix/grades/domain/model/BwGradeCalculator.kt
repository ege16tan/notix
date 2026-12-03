package com.notix.grades.domain.model

import kotlin.math.floor
import kotlin.math.round
import kotlin.math.roundToInt

/** Small, explicit calculation helpers used by the Baden-Württemberg profile. */
object BwGradeCalculator {
    fun weightedPoints(grades: Iterable<Grade>): Double? = GradeAverages.calculate(grades)

    fun round(value: Double, rule: RoundingRule): Double = when (rule) {
        RoundingRule.HALF_UP -> floor(value * 10.0 + 0.5) / 10.0
        RoundingRule.TRUNCATE -> floor(value * 10.0) / 10.0
        RoundingRule.WHOLE_GRADE -> round(value)
    }

    /** Converts the 0–15 display average to an approximate German 1–6 grade. */
    fun pointsToGermanGrade(points: Double): Double = (6.0 - (points.coerceIn(0.0, 15.0) / 3.0)).coerceIn(1.0, 6.0)

    fun germanGradeToPoints(grade: Double): Int = (((6.0 - grade.coerceIn(1.0, 6.0)) / 5.0) * 15.0).roundToInt()
}
