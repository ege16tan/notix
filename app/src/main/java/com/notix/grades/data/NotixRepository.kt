package com.notix.grades.data

import com.notix.grades.data.local.*
import com.notix.grades.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import org.json.JSONArray
import org.json.JSONObject

/** UI-facing repository that maps Room rows into domain objects. */
class NotixRepository(private val dao: NotixDao) {
    val periods: Flow<List<Period>> = dao.observePeriods().combine(kotlinx.coroutines.flow.flowOf(Unit)) { rows, _ -> rows.map { it.toDomain() } }
    val teachers: Flow<List<Teacher>> = dao.observeTeachers().combine(kotlinx.coroutines.flow.flowOf(Unit)) { rows, _ -> rows.map { it.toDomain() } }
    val subjects: Flow<List<Subject>> = dao.observeSubjectRows().combine(dao.observeTeachers()) { rows, teachers ->
        val teacherById = teachers.associate { it.id to it.toDomain() }
        rows.groupBy { it.subjectId }.values.map { group ->
            val row = group.first()
            Subject(row.subjectId, row.name, row.abbreviation, colorFromArgb(row.colorArgb),
                group.mapNotNull { r -> r.teacherId?.let(teacherById::get) }.distinctBy { it.id },
                row.average, row.gradeCount, row.periodId, row.learningField, row.competenceArea, row.subjectWeight,
                SubjectArea.entries.find { it.name == row.subjectArea } ?: SubjectArea.NONE)
        }
    }

    fun grades(subjectId: Long): Flow<List<Grade>> = dao.observeGrades(subjectId).combine(kotlinx.coroutines.flow.flowOf(Unit)) { rows, _ -> rows.map { it.toDomain() } }
    suspend fun saveTeacher(value: Teacher) = dao.upsertTeacher(value.toEntity())
    suspend fun deleteTeacher(id: Long) = dao.deleteTeacher(id)
    suspend fun saveSubject(value: Subject, teacherIds: List<Long>) = dao.saveSubject(value.toEntity(), teacherIds)
    suspend fun ensureDefaultPeriod(): Long {
        dao.getActivePeriodId()?.let { return it }
        if (dao.countPeriods() == 0) {
            dao.upsertPeriod(PeriodEntity(name = "Schuljahr 2026/27", schoolYear = "2026/27", type = PeriodType.SCHOOL_YEAR.name, startDate = null, endDate = null, isActive = true, isClosed = false))
        }
        return dao.getActivePeriodId() ?: error("Kein aktiver Zeitraum verfügbar")
    }
    suspend fun savePeriod(value: Period): Long = if (value.id == 0L) dao.insertPeriod(value.toEntity()) else { dao.upsertPeriod(value.toEntity()); value.id }
    suspend fun activatePeriod(id: Long) { dao.deactivateOtherPeriods(id); dao.activatePeriod(id) }
    suspend fun deleteSubject(id: Long) = dao.deleteSubject(id)
    suspend fun saveGrade(value: Grade) = dao.upsertGrade(value.toEntity())
    suspend fun deleteGrade(id: Long) = dao.deleteGrade(id)

    suspend fun exportJson(): String {
        val root = JSONObject()
        root.put("format", "notix-backup-v1")
        root.put("periods", JSONArray(dao.getAllPeriods().map { period -> JSONObject().apply { put("id", period.id); put("name", period.name); put("schoolYear", period.schoolYear); put("type", period.type); put("startDate", period.startDate); put("endDate", period.endDate); put("isActive", period.isActive); put("isClosed", period.isClosed) } }))
        root.put("teachers", JSONArray(dao.getAllTeachers().map { teacher -> JSONObject().apply { put("id", teacher.id); put("name", teacher.name); put("abbreviation", teacher.abbreviation); put("note", teacher.note) } }))
        root.put("subjects", JSONArray(dao.getAllSubjects().map { subject -> JSONObject().apply { put("id", subject.id); put("name", subject.name); put("abbreviation", subject.abbreviation); put("colorArgb", subject.colorArgb); put("periodId", subject.periodId); put("learningField", subject.learningField); put("competenceArea", subject.competenceArea); put("subjectWeight", subject.subjectWeight); put("subjectArea", subject.subjectArea) } }))
        root.put("grades", JSONArray(dao.getAllGrades().map { grade -> JSONObject().apply { put("id", grade.id); put("subjectId", grade.subjectId); put("points", grade.points); put("gradeValue", grade.gradeValue); put("type", grade.type); put("weight", grade.weight); put("date", grade.date); put("description", grade.description) } }))
        root.put("subjectTeachers", JSONArray(dao.getAllSubjectTeacherLinks().map { link -> JSONObject().apply { put("subjectId", link.subjectId); put("teacherId", link.teacherId) } }))
        return root.toString(2)
    }

    suspend fun exportCsv(): String {
        val subjects = dao.getAllSubjects().associateBy { it.id }
        val header = "Fach;Datum;Kategorie;Punkte;Deutschnote;Gewicht;Beschreibung"
        val rows = dao.getAllGrades().map { grade ->
            val subject = subjects[grade.subjectId]?.name.orEmpty()
            listOf(subject, grade.date, grade.type, grade.points.toString(), grade.gradeValue?.toString().orEmpty(), grade.weight.toString(), grade.description)
                .joinToString(";") { it.replace(";", ",").replace("\n", " ") }
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    private fun TeacherEntity.toDomain() = Teacher(id, name, abbreviation, note)
    private fun Teacher.toEntity() = TeacherEntity(id, name.trim(), abbreviation.trim(), note.trim())
    private fun Subject.toEntity() = SubjectEntity(id, name.trim(), abbreviation.trim(), color.argb, periodId, learningField.trim(), competenceArea.trim(), subjectWeight.coerceAtLeast(0.1f), subjectArea.name)
    private fun PeriodEntity.toDomain() = Period(id, name, schoolYear, PeriodType.entries.find { it.name == type } ?: PeriodType.SCHOOL_YEAR, startDate, endDate, isActive, isClosed)
    private fun Period.toEntity() = PeriodEntity(id, name.trim(), schoolYear.trim(), type.name, startDate, endDate, isActive, isClosed)
    private fun GradeEntity.toDomain() = Grade(id, subjectId, points.coerceIn(0, 15), GradeType.entries.find { it.name == type } ?: GradeType.OTHER, weight.coerceAtLeast(0.1f), date, description, gradeValue)
    private fun Grade.toEntity() = GradeEntity(id, subjectId, points.coerceIn(0, 15), type.name, weight.coerceAtLeast(0.1f), date, description.trim(), gradeValue)
    private fun colorFromArgb(argb: Long) = SubjectColor.entries.firstOrNull { it.argb == argb } ?: SubjectColor.BLUE
}
