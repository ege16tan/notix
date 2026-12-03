package com.notix.grades.data

import com.notix.grades.data.local.*
import com.notix.grades.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** UI-facing repository that maps Room rows into domain objects. */
class NotixRepository(private val dao: NotixDao) {
    val teachers: Flow<List<Teacher>> = dao.observeTeachers().combine(kotlinx.coroutines.flow.flowOf(Unit)) { rows, _ -> rows.map { it.toDomain() } }
    val subjects: Flow<List<Subject>> = dao.observeSubjectRows().combine(dao.observeTeachers()) { rows, teachers ->
        val teacherById = teachers.associate { it.id to it.toDomain() }
        rows.groupBy { it.subjectId }.values.map { group ->
            val row = group.first()
            Subject(row.subjectId, row.name, row.abbreviation, colorFromArgb(row.colorArgb),
                group.mapNotNull { r -> r.teacherId?.let(teacherById::get) }.distinctBy { it.id },
                row.average, row.gradeCount)
        }
    }

    fun grades(subjectId: Long): Flow<List<Grade>> = dao.observeGrades(subjectId).combine(kotlinx.coroutines.flow.flowOf(Unit)) { rows, _ -> rows.map { it.toDomain() } }
    suspend fun saveTeacher(value: Teacher) = dao.upsertTeacher(value.toEntity())
    suspend fun deleteTeacher(id: Long) = dao.deleteTeacher(id)
    suspend fun saveSubject(value: Subject, teacherIds: List<Long>) = dao.saveSubject(value.toEntity(), teacherIds)
    suspend fun deleteSubject(id: Long) = dao.deleteSubject(id)
    suspend fun saveGrade(value: Grade) = dao.upsertGrade(value.toEntity())
    suspend fun deleteGrade(id: Long) = dao.deleteGrade(id)

    private fun TeacherEntity.toDomain() = Teacher(id, name, abbreviation, note)
    private fun Teacher.toEntity() = TeacherEntity(id, name.trim(), abbreviation.trim(), note.trim())
    private fun Subject.toEntity() = SubjectEntity(id, name.trim(), abbreviation.trim(), color.argb)
    private fun GradeEntity.toDomain() = Grade(id, subjectId, points.coerceIn(0, 15), GradeType.entries.find { it.name == type } ?: GradeType.OTHER, weight.coerceAtLeast(0.1f), date, description)
    private fun Grade.toEntity() = GradeEntity(id, subjectId, points.coerceIn(0, 15), type.name, weight.coerceAtLeast(0.1f), date, description.trim())
    private fun colorFromArgb(argb: Long) = SubjectColor.entries.firstOrNull { it.argb == argb } ?: SubjectColor.BLUE
}
