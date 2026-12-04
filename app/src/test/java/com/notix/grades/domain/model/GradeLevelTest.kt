package com.notix.grades.domain.model

import org.junit.Test
import org.junit.Assert.*

class GradeLevelTest {

    @Test
    fun fromPointsMapsKnownValues() {
        assertEquals(GradeLevel.P1, GradeLevel.fromPoints(15))
        assertEquals(GradeLevel.P2, GradeLevel.fromPoints(14))
        assertEquals(GradeLevel.P8, GradeLevel.fromPoints(8))
        assertEquals(GradeLevel.P11, GradeLevel.fromPoints(5))
        assertEquals(GradeLevel.P16, GradeLevel.fromPoints(0))
    }

    @Test
    fun fromPointsClampsOutOfRange() {
        assertEquals(GradeLevel.P1, GradeLevel.fromPoints(100))
        assertEquals(GradeLevel.P16, GradeLevel.fromPoints(-5))
    }

    @Test
    fun pointsAndDisplayNameMatch() {
        assertEquals(15, GradeLevel.P1.points)
        assertEquals("1+", GradeLevel.P1.displayName)
        assertEquals(8, GradeLevel.P8.points)
        assertEquals("3", GradeLevel.P8.displayName)
        assertEquals(0, GradeLevel.P16.points)
        assertEquals("6", GradeLevel.P16.displayName)
    }

    @Test
    fun allEntriesHaveUniquePoints() {
        val points = GradeLevel.entries.map { it.points }.toSet()
        assertEquals(GradeLevel.entries.size, points.size)
    }
}
