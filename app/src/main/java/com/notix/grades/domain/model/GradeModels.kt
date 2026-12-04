package com.notix.grades.domain.model

import androidx.compose.ui.graphics.Color

/** Categories of school work that can receive a grade. */
enum class GradeType(val label: String) {
    EXAM("Klausur"), CLASSWORK("Klassenarbeit"), ORAL("Mündlich"), PRACTICAL("Praktisch"), PROJECT("Projekt"), TEST("Test"), COMPETENCE("Kompetenzfeststellung"), OTHER("Sonstiges")
}

enum class GradeTendency(val symbol: String) {
    PLUS("+"), NONE(""), MINUS("−")
}

enum class GradeScale(val label: String) {
    GERMAN("Note 1–6"), POINTS("Punkte 0–15")
}

enum class RoundingRule(val label: String) {
    HALF_UP("Bei 0,5 aufrunden"), TRUNCATE("Nach der ersten Dezimalstelle abschneiden"), WHOLE_GRADE("Auf ganze Zeugnisnote runden")
}

enum class PeriodType(val label: String) {
    SCHOOL_YEAR("Schuljahr"), SEMESTER("Halbjahr"), EXAM_PHASE("Abschlusszeitraum")
}

enum class SubjectArea(val label: String) {
    MANDATORY("Pflichtbereich"), ELECTIVE("Wahlpflichtbereich"), ADDITIONAL("Zusatzqualifikation"), RELIGION("Religion"), NONE("—")
}

data class Period(
    val id: Long = 0,
    val name: String,
    val schoolYear: String,
    val type: PeriodType = PeriodType.SCHOOL_YEAR,
    val startDate: String? = null,
    val endDate: String? = null,
    val isActive: Boolean = true,
    val isClosed: Boolean = false
)

/** The German 19-step upper-secondary scale mapped to the 0–15 point system. */
enum class GradeLevel(val points: Int, val displayName: String) {
    P1(15, "1+"), P2(14, "1"), P3(13, "1−"), P4(12, "2+"), P5(11, "2"), P6(10, "2−"),
    P7(9, "3+"), P8(8, "3"), P9(7, "3−"), P10(6, "4+"), P11(5, "4"), P12(4, "4−"),
    P13(3, "5+"), P14(2, "5"), P15(1, "5−"), P16(0, "6"),
    ;

    companion object {
        fun fromPoints(points: Int): GradeLevel = entries.minByOrNull { kotlin.math.abs(it.points - points.coerceIn(0, 15)) }!!
    }
}

/** Palette used to distinguish subjects in the dashboard. */
enum class SubjectColor(val argb: Long, val label: String) {
    BLUE(0xFF5265D8, "Blau"), TEAL(0xFF16877D, "Türkis"), PURPLE(0xFF8757B5, "Violett"),
    ORANGE(0xFFE78338, "Orange"), PINK(0xFFC6537B, "Pink"), GREEN(0xFF518A3B, "Grün"),
    INDIGO(0xFF4F63A7, "Indigo"), CYAN(0xFF1688A0, "Cyan"), RED(0xFFB94747, "Rot"),
    AMBER(0xFF9B7415, "Gold"), LIME(0xFF668332, "Limette"), BROWN(0xFF8A6049, "Braun");

    val color: Color get() = Color(argb)
}

data class Teacher(val id: Long = 0, val name: String, val abbreviation: String = "", val note: String = "")
data class Subject(
    val id: Long = 0,
    val name: String,
    val abbreviation: String = "",
    val color: SubjectColor = SubjectColor.BLUE,
    val teachers: List<Teacher> = emptyList(),
    val average: Double? = null,
    val gradeCount: Int = 0,
    val periodId: Long? = null,
    val learningField: String = "",
    val competenceArea: String = "",
    val subjectWeight: Float = 1f,
    val subjectArea: SubjectArea = SubjectArea.NONE
)
data class Grade(
    val id: Long = 0,
    val subjectId: Long,
    val points: Int,
    val type: GradeType = GradeType.OTHER,
    val weight: Float = 1f,
    val date: String,
    val description: String = "",
    val gradeValue: Double? = null
) {
    val level: GradeLevel get() = GradeLevel.fromPoints(points)
    /** The German grade used by the app. Older entries may only have points. */
    val effectiveGrade: Double get() = gradeValue ?: BwGradeCalculator.pointsToGermanGrade(points.toDouble())
}

data class DashboardData(val subjects: List<Subject>, val teachers: List<Teacher>, val average: Double?)
