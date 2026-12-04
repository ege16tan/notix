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
    val periods: List<Period> = emptyList(),
    val selectedPeriodId: Long? = null,
    val loading: Boolean = true,
    val showPoints: Boolean = true,
    val selectedType: GradeType? = null,
    val error: String? = null
) {
    val visibleGrades: List<Grade> get() = grades.filter { selectedType == null || it.type == selectedType }
    val average: Double? get() = GradeAverages.overall(subjects)
    val bestAndWorst: GradeAverages.BestAndWorst get() = GradeAverages.bestAndWorst(subjects)
    val insufficientGrades: List<Subject> get() = GradeAverages.insufficientGrades(subjects)
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class NotixViewModel(private val repository: NotixRepository, private val settings: com.notix.grades.data.SettingsRepository) : ViewModel() {
    private val selectedSubject = MutableStateFlow<Long?>(null)
    private val selectedType = MutableStateFlow<GradeType?>(null)
    private val selectedPeriod = MutableStateFlow<Long?>(null)
    private val _showPoints = MutableStateFlow(true)
    val showPoints: StateFlow<Boolean> = _showPoints
    private val grades = selectedSubject.flatMapLatest { id -> if (id == null) flowOf(emptyList()) else repository.grades(id) }
    
    init {
        viewModelScope.launch { settings.showPoints.collect { _showPoints.value = it } }
        viewModelScope.launch { repository.ensureDefaultPeriod() }
    }
    
    private val content = combine(repository.subjects, repository.teachers, grades, selectedType, showPoints) { subjects, teachers, grades, type, points ->
        NotixUiState(subjects, teachers, grades, showPoints = points, selectedType = type, loading = false)
    }
    val state: StateFlow<NotixUiState> = combine(content, repository.periods, selectedPeriod) { base, periods, selected ->
        val activeId = selected ?: periods.firstOrNull { it.isActive }?.id
        base.copy(subjects = base.subjects.filter { it.periodId == null || it.periodId == activeId }, periods = periods, selectedPeriodId = activeId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotixUiState())

    init { viewModelScope.launch { repository.ensureDefaultPeriod() } }

    fun selectSubject(id: Long?) { selectedSubject.value = id; selectedType.value = null }
    fun selectType(type: GradeType?) { selectedType.value = type }
    fun selectPeriod(id: Long) = viewModelScope.launch { selectedPeriod.value = id; repository.activatePeriod(id) }
    fun savePeriod(name: String, schoolYear: String, type: PeriodType) = launch {
        val period = Period(name = name, schoolYear = schoolYear, type = type, isActive = true)
        val id = repository.savePeriod(period)
        repository.activatePeriod(id)
        selectedPeriod.value = id
    }
    fun toggleDisplay() = viewModelScope.launch { 
        val newValue = !_showPoints.value
        _showPoints.value = newValue
        settings.setShowPoints(newValue)
    }
    fun saveTeacher(id: Long, name: String, abbreviation: String, note: String) = launch { repository.saveTeacher(Teacher(id, name, abbreviation, note)) }
    fun deleteTeacher(id: Long) = launch { repository.deleteTeacher(id) }
    fun saveSubject(id: Long, name: String, abbreviation: String, color: SubjectColor, teacherIds: List<Long>, learningField: String = "", competenceArea: String = "", subjectWeight: Float = 1f, subjectArea: SubjectArea = SubjectArea.NONE) = launch {
        val periodId = state.value.selectedPeriodId ?: repository.ensureDefaultPeriod()
        repository.saveSubject(Subject(id, name, abbreviation, color, periodId = periodId, learningField = learningField, competenceArea = competenceArea, subjectWeight = subjectWeight, subjectArea = subjectArea), teacherIds)
    }
    fun deleteSubject(id: Long) = launch { repository.deleteSubject(id); if (selectedSubject.value == id) selectedSubject.value = null }
    fun saveGrade(id: Long, subjectId: Long, points: Int, type: GradeType, weight: Float, date: String, description: String, gradeValue: Double? = null) = launch {
        repository.saveGrade(Grade(id, subjectId, points, type, weight.coerceAtLeast(0.1f), date.ifBlank { LocalDate.now().toString() }, description, gradeValue))
    }
    fun deleteGrade(id: Long) = launch { repository.deleteGrade(id) }
    fun exportJson(onReady: (String) -> Unit) = viewModelScope.launch { onReady(repository.exportJson()) }
    fun exportCsv(onReady: (String) -> Unit) = viewModelScope.launch { onReady(repository.exportCsv()) }
    private fun launch(block: suspend () -> Unit) = viewModelScope.launch { runCatching { block() }.onFailure { /* Preserve usable UI; errors are surfaced in screen dialogs. */ } }

    companion object {
        fun factory(app: NotixApplication) = object : androidx.lifecycle.ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = NotixViewModel(app.repository, app.settings) as T
        }
    }
}
