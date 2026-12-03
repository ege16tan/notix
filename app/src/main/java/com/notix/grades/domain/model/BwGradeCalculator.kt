package com.notix.grades.domain.model

import kotlin.math.floor
import kotlin.math.round
import kotlin.math.roundToInt

/** Small, explicit calculation helpers used by the Baden-Württemberg profile. */
object BwGradeCalculator {
    data class CalculationProfile(
        val name: String = "Berufsschule BW",
        val preliminaryWeight: Double = 1.0,
        val examWeight: Double = 2.0,
        val roundingRule: RoundingRule = RoundingRule.HALF_UP
    )

    data class ExamResult(
        val preliminaryGrade: Double?,
        val examGrade: Double?,
        val finalGrade: Double?
    )

    fun weightedPoints(grades: Iterable<Grade>): Double? = GradeAverages.calculate(grades)

    fun round(value: Double, rule: RoundingRule): Double = when (rule) {
        RoundingRule.HALF_UP -> floor(value * 10.0 + 0.5) / 10.0
        RoundingRule.TRUNCATE -> floor(value * 10.0) / 10.0
        RoundingRule.WHOLE_GRADE -> round(value)
    }

    /** Converts the 0–15 display average to an approximate German 1–6 grade. */
    fun pointsToGermanGrade(points: Double): Double = (6.0 - (points.coerceIn(0.0, 15.0) / 3.0)).coerceIn(1.0, 6.0)

    fun germanGradeToPoints(grade: Double): Int = (((6.0 - grade.coerceIn(1.0, 6.0)) / 5.0) * 15.0).roundToInt()

    /** Combines a school-year preliminary grade and an exam grade. */
    fun combine(preliminaryGrade: Double, examGrade: Double, profile: CalculationProfile = CalculationProfile()): Double {
        val totalWeight = profile.preliminaryWeight + profile.examWeight
        require(totalWeight > 0.0) { "Die Gewichtung muss größer als 0 sein." }
        return round((preliminaryGrade * profile.preliminaryWeight + examGrade * profile.examWeight) / totalWeight, profile.roundingRule)
    }

    fun result(preliminaryGrade: Double?, examGrade: Double?, profile: CalculationProfile = CalculationProfile()): ExamResult = ExamResult(
        preliminaryGrade = preliminaryGrade,
        examGrade = examGrade,
        finalGrade = if (preliminaryGrade != null && examGrade != null) combine(preliminaryGrade, examGrade, profile) else examGrade ?: preliminaryGrade
    )

    /** BW-style display average: calculate to one decimal and stop there. */
    fun finalAverage(grades: Iterable<Double>): Double? {
        val values = grades.toList()
        if (values.isEmpty()) return null
        return floor((values.average()) * 10.0) / 10.0
    }
}
