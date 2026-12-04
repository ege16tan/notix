package com.notix.grades.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "teachers", indices = [Index("name")])
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val abbreviation: String,
    val note: String
)

@Entity(tableName = "subjects", indices = [Index("name")])
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val abbreviation: String,
    val colorArgb: Long,
    val periodId: Long? = null,
    val learningField: String = "",
    val competenceArea: String = "",
    val subjectWeight: Float = 1f,
    val subjectArea: String = "NONE"
)

@Entity(tableName = "periods", indices = [Index("schoolYear"), Index("isActive")])
data class PeriodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val schoolYear: String,
    val type: String,
    val startDate: String?,
    val endDate: String?,
    val isActive: Boolean,
    val isClosed: Boolean
)

@Entity(
    tableName = "grades",
    foreignKeys = [ForeignKey(entity = SubjectEntity::class, parentColumns = ["id"], childColumns = ["subjectId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("subjectId"), Index("date")]
)
data class GradeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: Long,
    val points: Int,
    val type: String,
    val weight: Float,
    val date: String,
    val description: String,
    val gradeValue: Double? = null
)

@Entity(
    tableName = "subject_teacher",
    primaryKeys = ["subjectId", "teacherId"],
    foreignKeys = [
        ForeignKey(entity = SubjectEntity::class, parentColumns = ["id"], childColumns = ["subjectId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = TeacherEntity::class, parentColumns = ["id"], childColumns = ["teacherId"], onDelete = ForeignKey.CASCADE)
    ],
    indices = [Index("teacherId")]
)
data class SubjectTeacherCrossRef(val subjectId: Long, val teacherId: Long)
