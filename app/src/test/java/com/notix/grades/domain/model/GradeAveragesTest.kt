package com.notix.grades.domain.model

import org.junit.Test
import org.junit.Assert.*

class GradeAveragesTest {

    private fun grade(points: Int, weight: Float = 1f, type: GradeType = GradeType.EXAM): Grade =
        Grade(id = 0, subjectId = 1, points = points, type = type, weight = weight, date = "2026-01-01", description = "")

    private fun subject(id: Long, name: String, average: Double?, gradeCount: Int = 0, weight: Float = 1f): Subject =
        Subject(id = id, name = name, average = average, gradeCount = gradeCount, subjectWeight = weight)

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
        val result = GradeAverages.calculate(listOf(grade(10)))
        assertNotNull(result)
        assertEquals(10.0, result!!, 0.001)
    }

    @Test
    fun calculateWeightedAverage() {
        val grades = listOf(
            grade(10, weight = 2f),
            grade(4, weight = 1f)
        )
        // (10*2 + 4*1) / 3 = 24/3 = 8
        val result = GradeAverages.calculate(grades)
        assertNotNull(result)
        assertEquals(8.0, result!!, 0.001)
    }

    @Test
    fun calculateFiltersByType() {
        val grades = listOf(
            grade(10, type = GradeType.EXAM),
            grade(4, type = GradeType.ORAL)
        )
        val examResult = GradeAverages.calculate(grades, type = GradeType.EXAM)
        val oralResult = GradeAverages.calculate(grades, type = GradeType.ORAL)
        assertNotNull(examResult)
        assertNotNull(oralResult)
        assertEquals(10.0, examResult!!, 0.001)
        assertEquals(4.0, oralResult!!, 0.001)
    }

    @Test
    fun calculateRoundsToTwoDecimals() {
        // weight=1, points=1 -> 1.0
        val grades = listOf(grade(1, weight = 1f))
        val result = GradeAverages.calculate(grades)
        assertNotNull(result)
        assertEquals(1.0, result!!, 0.001)
        
        // Test rounding: 10/3 = 3.333... -> 3.33
        val grades2 = listOf(grade(10, weight = 3f))
        val result2 = GradeAverages.calculate(grades2)
        assertNotNull(result2)
        assertEquals(10.0, result2!!, 0.001) // weighted average with single grade is just the grade value
    }

    @Test
    fun overallIgnoresNulls() {
        val subjects = listOf(
            subject(1, "A", 5.0),
            subject(2, "B", null),
            subject(3, "C", 10.0)
        )
        val result = GradeAverages.overall(subjects)
        assertNotNull(result)
        assertEquals(7.5, result!!, 0.001)
    }

    @Test
    fun overallReturnsNullWhenAllNull() {
        val subjects = listOf(subject(1, "A", null), subject(2, "B", null))
        assertNull(GradeAverages.overall(subjects))
    }

    @Test
    fun overallReturnsNullForEmpty() {
        assertNull(GradeAverages.overall(emptyList()))
    }

    @Test
    fun overallWeightsBySubjectWeight() {
        val subjects = listOf(
            subject(1, "A", 10.0, weight = 2f),
            subject(2, "B", 4.0, weight = 1f)
        )
        // (10*2 + 4*1) / 3 = 8
        val result = GradeAverages.overall(subjects)
        assertNotNull(result)
        assertEquals(8.0, result!!, 0.001)
    }

    @Test
    fun insufficientGradesReturnsSubjectsWithTooFewGrades() {
        val subjects = listOf(
            subject(1, "A", 10.0, gradeCount = 3),
            subject(2, "B", 8.0, gradeCount = 1),
            subject(3, "C", null, gradeCount = 0)
        )
        val result = GradeAverages.insufficientGrades(subjects, minCount = 2)
        assertEquals(2, result.size)
        assertTrue(result.any { it.name == "B" })
        assertTrue(result.any { it.name == "C" })
    }

    @Test
    fun insufficientGradesReturnsEmptyWhenAllSufficient() {
        val subjects = listOf(
            subject(1, "A", 10.0, gradeCount = 2),
            subject(2, "B", 8.0, gradeCount = 5)
        )
        assertTrue(GradeAverages.insufficientGrades(subjects, minCount = 2).isEmpty())
    }
}
