package com.notix.grades.domain.model

import org.junit.Test
import org.junit.Assert.*

class BwGradeCalculatorTest {

    private val profile = BwGradeCalculator.CalculationProfile()

    @Test
    fun roundHalfUp() {
        assertEquals(2.3, BwGradeCalculator.round(2.34, RoundingRule.HALF_UP), 0.001)
        assertEquals(2.4, BwGradeCalculator.round(2.35, RoundingRule.HALF_UP), 0.001)
    }

    @Test
    fun roundTruncate() {
        assertEquals(2.3, BwGradeCalculator.round(2.39, RoundingRule.TRUNCATE), 0.001)
        assertEquals(2.3, BwGradeCalculator.round(2.31, RoundingRule.TRUNCATE), 0.001)
    }

    @Test
    fun roundWholeGrade() {
        assertEquals(2.0, BwGradeCalculator.round(2.4, RoundingRule.WHOLE_GRADE), 0.001)
        assertEquals(3.0, BwGradeCalculator.round(2.6, RoundingRule.WHOLE_GRADE), 0.001)
    }

    @Test
    fun pointsToGermanGradeClamps() {
        assertEquals(1.0, BwGradeCalculator.pointsToGermanGrade(15.0), 0.001)
        assertEquals(6.0, BwGradeCalculator.pointsToGermanGrade(0.0), 0.001)
        assertEquals(3.5, BwGradeCalculator.pointsToGermanGrade(7.5), 0.001)
    }

    @Test
    fun germanGradeToPointsClamps() {
        assertEquals(15, BwGradeCalculator.germanGradeToPoints(1.0))
        assertEquals(0, BwGradeCalculator.germanGradeToPoints(6.0))
        assertEquals(9, BwGradeCalculator.germanGradeToPoints(3.0))
    }

    @Test
    fun combineWeightedAverage() {
        val result = BwGradeCalculator.combine(2.0, 4.0, profile)
        // (2*1 + 4*2) / 3 = 10/3 = 3.333... -> HALF_UP auf eine Dezimalstelle = 3.3
        assertEquals(3.3, result, 0.001)
    }

    @Test(expected = IllegalArgumentException::class)
    fun combineThrowsOnZeroTotalWeight() {
        val emptyProfile = BwGradeCalculator.CalculationProfile(preliminaryWeight = 0.0, examWeight = 0.0)
        BwGradeCalculator.combine(2.0, 4.0, emptyProfile)
    }

    @Test
    fun resultWithBothGradesReturnsCombined() {
        val res = BwGradeCalculator.result(2.0, 4.0, profile)
        assertEquals(2.0, res.preliminaryGrade!!, 0.001)
        assertEquals(4.0, res.examGrade!!, 0.001)
        assertNotNull(res.finalGrade)
    }

    @Test
    fun resultWithOnlyExamReturnsExam() {
        val res = BwGradeCalculator.result(null, 4.0, profile)
        assertNull(res.preliminaryGrade)
        assertEquals(4.0, res.examGrade!!, 0.001)
        assertEquals(4.0, res.finalGrade!!, 0.001)
    }

    @Test
    fun resultWithOnlyPreliminaryReturnsPreliminary() {
        val res = BwGradeCalculator.result(2.0, null, profile)
        assertEquals(2.0, res.preliminaryGrade!!, 0.001)
        assertNull(res.examGrade)
        assertEquals(2.0, res.finalGrade!!, 0.001)
    }

    @Test
    fun finalAverageReturnsNullForEmpty() {
        assertNull(BwGradeCalculator.finalAverage(emptyList()))
    }

    @Test
    fun finalAverageTruncatesToOneDecimal() {
        // (2.0 + 3.0 + 4.0) / 3 = 3.0
        val result1 = BwGradeCalculator.finalAverage(listOf(2.0, 3.0, 4.0))
        val result2 = BwGradeCalculator.finalAverage(listOf(2.0, 3.0))
        assertNotNull(result1)
        assertNotNull(result2)
        assertEquals(3.0, result1!!, 0.001)
        assertEquals(2.5, result2!!, 0.001)
    }
}
