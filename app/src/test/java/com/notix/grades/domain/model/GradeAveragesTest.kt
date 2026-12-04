package com.notix.grades.domain.model

import org.junit.Test
import org.junit.Assert.*

class GradeAveragesTest {

    private fun grade(points: Int, weight: Float = 1f, type: GradeType = GradeType.EXAM): Grade =
        Grade(id = 0, subjectId = 1, points = points, type = type, weight = weight, date = "2026-01-01", description = "")

    @Test
    fun calculateReturnsNullForEmptyList() {
        assertNull(GradeAverages.calculate(emptyList()))
    }

    @Test
    fun calculateReturnsNullWhenAllWeightsAreZero() {
        assertNull(GradeAverages.calculate(listOf(grade(10, weight = 0f))))
    }

    @Test
    fun calculateSingleGrade() {
        assertEquals(10.0, GradeAverages.calculate(listOf(grade(10))) ?: -1, 0.001)
    }

    @Test
    fun calculateWeightedAverage() {
        val grades = listOf(
            grade(10, weight = 2f),
            grade(4, weight = 1f)
        )
        // (10*2 + 4*1) / 3 = 24/3 = 8
        assertEquals(8.0, GradeAverages.calculate(grades) ?: -1, 0.001)
    }

    @Test
    fun calculateFiltersByType() {
        val grades = listOf(
            grade(10, type = GradeType.EXAM),
            grade(4, type = GradeType.ORAL)
        )
        assertEquals(10.0, GradeAverages.calculate(grades, type = GradeType.EXAM) ?: -1, 0.001)
        assertEquals(4.0, GradeAverages.calculate(grades, type = GradeType.ORAL) ?: -1, 0.001)
    }

    @Test
    fun calculateRoundsToTwoDecimals() {
        val grades = listOf(grade(1, weight = 3f)) // 1/3 = 0.333... -> 0.33
        assertEquals(0.33, GradeAverages.calculate(grades) ?: -1, 0.001)
    }

    @Test
    fun overallIgnoresNulls() {
        assertEquals(7.5, GradeAverages.overall(listOf(5.0, null, 10.0)) ?: -1, 0.001)
    }

    @Test
    fun overallReturnsNullWhenAllNull() {
        assertNull(GradeAverages.overall(listOf(null, null)))
    }

    @Test
    fun overallReturnsNullForEmpty() {
        assertNull(GradeAverages.overall(emptyList()))
    }
}
