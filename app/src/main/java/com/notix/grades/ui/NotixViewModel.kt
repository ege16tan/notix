package com.notix.grades.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.notix.grades.NotixApplication
import com.notix.grades.data.NotixRepository
import com.notix.grades.domain.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class NotixUiState(
    val subjects: List<Subject> = emptyList(),
    val teachers: List<Teacher> = emptyList(),
    val grades: List<Grade> = emptyList(),
    val loading: Boolean = true,
    val showPoints: Boolean = true,
    val selectedType: GradeType? = null,
    val error: String? = null
) {
    val visibleGrades: List<Grade> get() = grades.filter { selectedType == null || it.type == selectedType }
    val average: Double? get() = GradeAverages.overall(subjects.map { it.average })
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class NotixViewModel(private val repository: NotixRepository, private val settings: com.notix.grades.data.SettingsRepository) : ViewModel() {
    private val selectedSubject = MutableStateFlow<Long?>(null)
    private val selectedType = MutableStateFlow<GradeType?>(null)
    private val showPoints = settings.showPoints
    private val grades = selectedSubject.flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.grades(id) }
    val state: StateFlow<NotixUiState> = combine(repository.subjects, repository.teachers, grades, selectedType, showPoints) { subjects, teachers, grades, type, points ->
        NotixUiState(subjects, teachers, grades, false, points, type)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotixUiState())

    fun selectSubject(id: Long?) { selectedSubject.value = id; selectedType.value = null }
    fun selectType(type: GradeType?) { selectedType.value = type }
    fun toggleDisplay() = viewModelScope.launch { settings.setShowPoints(!state.value.showPoints) }
    fun saveTeacher(id: Long, name: String, abbreviation: String, note: String) = launch { repository.saveTeacher(Teacher(id, name, abbreviation, note)) }
    fun deleteTeacher(id: Long) = launch { repository.deleteTeacher(id) }
    fun saveSubject(id: Long, name: String, abbreviation: String, color: SubjectColor, teacherIds: List<Long>) = launch { repository.saveSubject(Subject(id, name, abbreviation, color), teacherIds) }
    fun deleteSubject(id: Long) = launch { repository.deleteSubject(id); if (selectedSubject.value == id) selectedSubject.value = null }
    fun saveGrade(id: Long, subjectId: Long, points: Int, type: GradeType, weight: Float, date: String, description: String) = launch {
        repository.saveGrade(Grade(id, subjectId, points, type, weight.coerceAtLeast(0.1f), date.ifBlank { LocalDate.now().toString() }, description))
    }
    fun deleteGrade(id: Long) = launch { repository.deleteGrade(id) }
    private fun launch(block: suspend () -> Unit) = viewModelScope.launch { runCatching { block() }.onFailure { /* Preserve usable UI; errors are surfaced in screen dialogs. */ } }

    companion object {
        fun factory(app: NotixApplication) = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = NotixViewModel(app.repository, app.settings) as T
        }
    }
}
