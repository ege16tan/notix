package com.notix.grades.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

data class SubjectTeachersRow(
    val subjectId: Long,
    val name: String,
    val abbreviation: String,
    val colorArgb: Long,
    val periodId: Long?,
    val learningField: String,
    val competenceArea: String,
    val subjectWeight: Float,
    val subjectArea: String,
    val teacherId: Long?,
    val teacherName: String?,
    val teacherAbbreviation: String?,
    val teacherNote: String?,
    val average: Double?,
    val gradeCount: Int
)

@Dao
interface NotixDao {
    @Query("SELECT * FROM periods ORDER BY id") suspend fun getAllPeriods(): List<PeriodEntity>
    @Query("SELECT * FROM subjects ORDER BY id") suspend fun getAllSubjects(): List<SubjectEntity>
    @Query("SELECT * FROM grades ORDER BY id") suspend fun getAllGrades(): List<GradeEntity>
    @Query("SELECT * FROM subject_teacher ORDER BY subjectId, teacherId") suspend fun getAllSubjectTeacherLinks(): List<SubjectTeacherCrossRef>
    @Query("SELECT * FROM teachers ORDER BY id") suspend fun getAllTeachers(): List<TeacherEntity>

    @Query("SELECT * FROM periods ORDER BY isActive DESC, schoolYear DESC, id DESC")
    fun observePeriods(): Flow<List<PeriodEntity>>

    @Query("SELECT id FROM periods WHERE isActive = 1 ORDER BY id LIMIT 1")
    suspend fun getActivePeriodId(): Long?

    @Query("SELECT COUNT(*) FROM periods")
    suspend fun countPeriods(): Int

    @Upsert suspend fun upsertPeriod(period: PeriodEntity)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPeriod(period: PeriodEntity): Long
    @Query("UPDATE periods SET isActive = 0 WHERE id != :id") suspend fun deactivateOtherPeriods(id: Long)
    @Query("UPDATE periods SET isActive = 1 WHERE id = :id") suspend fun activatePeriod(id: Long)

    @Query("SELECT t.id, t.name, t.abbreviation, t.note FROM teachers t ORDER BY t.name COLLATE NOCASE")
    fun observeTeachers(): Flow<List<TeacherEntity>>

    @Query("SELECT * FROM teachers ORDER BY name COLLATE NOCASE")
    suspend fun getTeachers(): List<TeacherEntity>

    @Upsert suspend fun upsertTeacher(teacher: TeacherEntity)
    @Query("DELETE FROM teachers WHERE id = :id") suspend fun deleteTeacher(id: Long)

    @Query("SELECT s.id AS subjectId, s.name, s.abbreviation, s.colorArgb, s.periodId, s.learningField, s.competenceArea, s.subjectWeight, s.subjectArea, t.id AS teacherId, t.name AS teacherName, t.abbreviation AS teacherAbbreviation, t.note AS teacherNote, CASE WHEN SUM(g.weight) > 0 THEN SUM(COALESCE(g.gradeValue, 6.0 - g.points / 3.0) * g.weight) / SUM(g.weight) ELSE NULL END AS average, COUNT(g.id) AS gradeCount FROM subjects s LEFT JOIN subject_teacher st ON st.subjectId = s.id LEFT JOIN teachers t ON t.id = st.teacherId LEFT JOIN grades g ON g.subjectId = s.id GROUP BY s.id, t.id ORDER BY s.name COLLATE NOCASE")
    fun observeSubjectRows(): Flow<List<SubjectTeachersRow>>

    @Query("SELECT * FROM subjects WHERE id = :id") suspend fun getSubject(id: Long): SubjectEntity?
    @Upsert suspend fun upsertSubject(subject: SubjectEntity)
    @Query("DELETE FROM subjects WHERE id = :id") suspend fun deleteSubject(id: Long)
    @Query("DELETE FROM subject_teacher WHERE subjectId = :subjectId") suspend fun clearSubjectTeachers(subjectId: Long)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun addSubjectTeachers(links: List<SubjectTeacherCrossRef>)
    @Query("SELECT * FROM grades WHERE subjectId = :subjectId ORDER BY date DESC, id DESC") fun observeGrades(subjectId: Long): Flow<List<GradeEntity>>
    @Upsert suspend fun upsertGrade(grade: GradeEntity)
    @Query("DELETE FROM grades WHERE id = :id") suspend fun deleteGrade(id: Long)
    @Query("SELECT * FROM grades WHERE id = :id") suspend fun getGrade(id: Long): GradeEntity?

    @Transaction
    suspend fun saveSubject(subject: SubjectEntity, teacherIds: List<Long>) {
        upsertSubject(subject)
        clearSubjectTeachers(subject.id)
        addSubjectTeachers(teacherIds.distinct().map { SubjectTeacherCrossRef(subject.id, it) })
    }
}

@Database(entities = [TeacherEntity::class, SubjectEntity::class, GradeEntity::class, SubjectTeacherCrossRef::class, PeriodEntity::class], version = 5, exportSchema = true)
abstract class NotixDatabase : RoomDatabase() {
    abstract fun dao(): NotixDao

    companion object {
        fun create(context: Context): NotixDatabase = Room.databaseBuilder(context, NotixDatabase::class.java, "notix.db")
            .addMigrations(MIGRATION_1_2)
            .addMigrations(MIGRATION_2_3)
            .addMigrations(MIGRATION_3_4)
            .addMigrations(MIGRATION_4_5)
            .build()

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("CREATE TABLE IF NOT EXISTS periods (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL, schoolYear TEXT NOT NULL, type TEXT NOT NULL, startDate TEXT, endDate TEXT, isActive INTEGER NOT NULL, isClosed INTEGER NOT NULL)")
                db.execSQL("INSERT INTO periods (name, schoolYear, type, startDate, endDate, isActive, isClosed) VALUES ('Schuljahr', '2026/27', 'SCHOOL_YEAR', NULL, NULL, 1, 0)")
                db.execSQL("ALTER TABLE subjects ADD COLUMN periodId INTEGER")
                db.execSQL("UPDATE subjects SET periodId = (SELECT id FROM periods ORDER BY id LIMIT 1)")
                db.execSQL("CREATE INDEX IF NOT EXISTS index_subjects_periodId ON subjects(periodId)")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE grades ADD COLUMN gradeValue REAL")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE subjects ADD COLUMN learningField TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE subjects ADD COLUMN competenceArea TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE subjects ADD COLUMN subjectWeight REAL NOT NULL DEFAULT 1.0")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE subjects ADD COLUMN subjectArea TEXT NOT NULL DEFAULT 'NONE'")
            }
        }
    }
}
