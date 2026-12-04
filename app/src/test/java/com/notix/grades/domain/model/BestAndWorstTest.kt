package com.notix.grades.domain.model

import org.junit.Test
import org.junit.Assert.*

class BestAndWorstTest {

    private fun subject(id: Long, name: String, average: Double?): Subject =
        Subject(id = id, name = name, average = average)

    @Test
    fun bestAndWorstReturnsNullsWhenNoSubjects() {
        val result = GradeAverages.bestAndWorst(emptyList())
        assertNull(result.best)
        assertNull(result.worst)
    }

    @Test
    fun bestAndWorstReturnsNullsWhenAllAveragesNull() {
        val result = GradeAverages.bestAndWorst(listOf(
            subject(1, "Mathe", null),
            subject(2, "Deutsch", null)
        ))
        assertNull(result.best)
        assertNull(result.worst)
    }

    @Test
    fun bestAndWorstIdentifiesExtremes() {
        val result = GradeAverages.bestAndWorst(listOf(
            subject(1, "Mathe", 8.0),
            subject(2, "Deutsch", 12.0),
            subject(3, "Englisch", 5.0)
        ))
        assertEquals("Deutsch", result.best?.name)
        assertNotNull(result.best?.average)
        assertEquals(12.0, result.best!!.average!!, 0.001)
        assertEquals("Englisch", result.worst?.name)
        assertNotNull(result.worst?.average)
        assertEquals(5.0, result.worst!!.average!!, 0.001)
    }

    @Test
    fun bestAndWorstSingleSubjectIsBoth() {
        val result = GradeAverages.bestAndWorst(listOf(subject(1, "Mathe", 10.0)))
        assertSame(result.best, result.worst)
        assertEquals("Mathe", result.best?.name)
    }

    @Test
    fun bestAndWorstIgnoresNullAverages() {
        val result = GradeAverages.bestAndWorst(listOf(
            subject(1, "Mathe", null),
            subject(2, "Deutsch", 10.0)
        ))
        assertEquals("Deutsch", result.best?.name)
        assertEquals("Deutsch", result.worst?.name)
    }
}
