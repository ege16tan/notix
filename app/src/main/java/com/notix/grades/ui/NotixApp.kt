package com.notix.grades.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.notix.grades.domain.model.GradeType
import com.notix.grades.domain.model.BwGradeCalculator
import com.notix.grades.domain.model.PeriodType
import com.notix.grades.domain.model.Subject
import com.notix.grades.domain.model.SubjectColor
import com.notix.grades.domain.model.SubjectArea
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.Month
import java.util.Locale

private fun formatGrade(value: Double): String {
    if (value % 1.0 == 0.0) return value.toInt().toString()
    return "%.2f".format(Locale.GERMANY, value).trimEnd('0').trimEnd(',')
}

private fun currentSchoolYear(): String {
    val now = LocalDate.now()
    val year = if (now.monthValue >= 8) now.year else now.year - 1
    return "$year/${(year + 1) % 100}".padEnd(5, '0')
}

private fun formatDate(iso: String): String = runCatching {
    LocalDate.parse(iso).format(DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.GERMANY))
}.getOrDefault(iso)

private sealed interface Screen {
    data object Dashboard : Screen
    data class SubjectDetail(val id: Long) : Screen
    data class GradeEntry(val subjectId: Long) : Screen
    data object Teachers : Screen
}

@Composable
fun NotixApp(viewModel: NotixViewModel) {
    val state by viewModel.state.collectAsState()
    var screen by remember { mutableStateOf<Screen>(Screen.Dashboard) }
    when (val current = screen) {
        Screen.Dashboard -> DashboardScreen(state, viewModel, { screen = Screen.SubjectDetail(it) }, { screen = Screen.Teachers })
        is Screen.SubjectDetail -> SubjectDetailScreen(current.id, state, viewModel, { screen = Screen.GradeEntry(current.id) }) { screen = Screen.Dashboard }
        is Screen.GradeEntry -> GradeEntryScreen(current.subjectId, state, viewModel) { screen = Screen.SubjectDetail(current.subjectId) }
        Screen.Teachers -> TeachersScreen(state, viewModel) { screen = Screen.Dashboard }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardScreen(state: NotixUiState, vm: NotixViewModel, openSubject: (Long) -> Unit, openTeachers: () -> Unit) {
    val context = LocalContext.current
    var subjectDialog by remember { mutableStateOf(false) }
    var periodDialog by remember { mutableStateOf(false) }
    Scaffold(topBar = { TopAppBar(title = { Text("Notix", fontWeight = FontWeight.Bold) }, actions = { IconButton(onClick = openTeachers) { Icon(Icons.Default.People, "Lehrer") }; IconButton(onClick = { vm.exportJson { json -> context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "application/json"; putExtra(Intent.EXTRA_TEXT, json) }, "Notix-Backup teilen")) } }) { Icon(Icons.Default.Share, "Backup exportieren") } }) }, floatingActionButton = { ExtendedFloatingActionButton(onClick = { subjectDialog = true }, icon = { Icon(Icons.Default.Add, null) }, text = { Text("Fach hinzufügen") }) }) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.periods.forEach { period ->
                        FilterChip(selected = period.id == state.selectedPeriodId, onClick = { vm.selectPeriod(period.id) }, label = { Text(period.name) })
                    }
                    IconButton(onClick = { periodDialog = true }) { Icon(Icons.Default.Add, "Zeitraum hinzufügen") }
                }
            }
            item { AverageHero(state.average, state.subjects.size) }
            item { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { AssistChip(onClick = { vm.exportCsv { csv -> context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/csv"; putExtra(Intent.EXTRA_TEXT, csv) }, "Noten als CSV teilen")) } }, label = { Text("CSV") }) } }
            if (state.subjects.isEmpty()) {
                item { EmptyState("Noch keine Fächer", "Lege dein erstes Fach an, um Noten zu sammeln.") }
            } else {
                state.bestAndWorst.best?.let { best ->
                    state.bestAndWorst.worst?.let { worst ->
                        if (best.id != worst.id) {
                            item { BestWorstCard(best = best, worst = worst) }
                        }
                    }
                }
                val insufficient = state.insufficientGrades
                if (insufficient.isNotEmpty()) {
                    item { InsufficientGradesCard(subjects = insufficient) }
                }
                items(state.subjects, key = { it.id }) { subject -> SubjectCard(subject, openSubject) }
            }
            item { Spacer(Modifier.height(96.dp)) }
        }
    }
    if (subjectDialog) SubjectEditor(null, state.teachers, { name, abbr, color, teachers, learningField, competenceArea, weight, subjectArea -> vm.saveSubject(0, name, abbr, color, teachers, learningField, competenceArea, weight, subjectArea); subjectDialog = false }, { subjectDialog = false })
    if (periodDialog) PeriodEditor({ name, schoolYear, type -> vm.savePeriod(name, schoolYear, type); periodDialog = false }, { periodDialog = false })
}

@Composable
private fun AverageHero(average: Double?, count: Int) {
    Card(shape = RoundedCornerShape(28.dp), modifier = Modifier.fillMaxWidth().padding(top = 12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Box(Modifier.background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.tertiaryContainer))).padding(24.dp)) {
            Column { Text("Gesamtdurchschnitt", style = MaterialTheme.typography.titleMedium); Text(average?.let { "Note ${formatGrade(it)}" } ?: "—", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold); Text(if (count == 0) "Starte mit deinem ersten Fach" else "$count Fächer", style = MaterialTheme.typography.bodyMedium) }
        }
    }
}

@Composable
private fun BestWorstCard(best: Subject, worst: Subject) {
    Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Bestes & schwierigstes Fach", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SubjectExtremeCard(subject = best, label = "Bestes", isBest = true, modifier = Modifier.weight(1f))
                SubjectExtremeCard(subject = worst, label = "Schwierigstes", isBest = false, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SubjectExtremeCard(subject: Subject, label: String, isBest: Boolean, modifier: Modifier = Modifier) {
    Card(modifier.fillMaxHeight(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = if (isBest) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer)) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(subject.color.color))
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (isBest) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer)
            Text(subject.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(subject.average?.let { "Note ${formatGrade(it)}" } ?: "—", style = MaterialTheme.typography.bodyMedium, color = if (isBest) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

@Composable
private fun InsufficientGradesCard(subjects: List<Subject>) {
    Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                Text("Wenig oder keine Noten", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 8.dp))
            }
            Column(Modifier.padding(top = 8.dp)) {
                subjects.forEach { s ->
                    Text("• ${s.name} (${s.gradeCount} Note${if (s.gradeCount != 1) "n" else ""})", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(subject: Subject, open: (Long) -> Unit) {
    Card(Modifier.fillMaxWidth().clickable { open(subject.id) }, shape = RoundedCornerShape(22.dp)) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(subject.color.color))
            Column(Modifier.fillMaxWidth().padding(start = 14.dp)) { Text(subject.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold); Text(subject.teachers.joinToString { it.abbreviation.ifBlank { it.name } }.ifBlank { "Keine Lehrkraft" }, style = MaterialTheme.typography.bodySmall) }
            Text(subject.average?.let(::formatGrade) ?: "—", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubjectDetailScreen(id: Long, state: NotixUiState, vm: NotixViewModel, openGrade: () -> Unit, back: () -> Unit) {
    val subject = state.subjects.firstOrNull { it.id == id }
    var calculationDialog by remember { mutableStateOf(false) }
    var targetDialog by remember { mutableStateOf(false) }
    var targetText by remember { mutableStateOf("10") }
    var confirmSubjectDelete by remember { mutableStateOf(false) }
    var pendingGradeDelete by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(id) { vm.selectSubject(id) }
    Scaffold(topBar = { TopAppBar(title = { Text(subject?.name ?: "Fach") }, navigationIcon = { IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück") } }, actions = { IconButton(onClick = { confirmSubjectDelete = true }) { Icon(Icons.Default.Delete, "Fach löschen") } }) }, floatingActionButton = { FloatingActionButton(onClick = openGrade) { Icon(Icons.Default.Add, "Note hinzufügen") } }) { pad ->
        Column(Modifier.fillMaxSize().padding(pad).padding(horizontal = 16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(subject?.average?.let { "Durchschnitt: Note ${formatGrade(it)}" } ?: "Noch keine Noten", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f).padding(vertical = 18.dp))
                TextButton(onClick = { calculationDialog = true }) { Text("Berechnung") }
            }
            subject?.let { metadata ->
                if (metadata.learningField.isNotBlank() || metadata.competenceArea.isNotBlank()) {
                    Text(listOf(metadata.learningField.takeIf { it.isNotBlank() }?.let { "Lernfeld: $it" }, metadata.competenceArea.takeIf { it.isNotBlank() }?.let { "Kompetenz: $it" }).filterNotNull().joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                OutlinedButton(onClick = { targetDialog = true }) { Text("Ziel berechnen") }
            }
            TrendChart(state.visibleGrades)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { FilterChip(selected = state.selectedType == null, onClick = { vm.selectType(null) }, label = { Text("Alle") }); GradeType.entries.forEach { type -> FilterChip(selected = state.selectedType == type, onClick = { vm.selectType(type) }, label = { Text(type.label) }) } }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) { items(state.visibleGrades, key = { it.id }) { grade -> Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(grade.description.ifBlank { grade.type.label }, fontWeight = FontWeight.SemiBold); Text("${formatDate(grade.date)} · ${grade.type.label}", style = MaterialTheme.typography.bodySmall) }; Text(formatGrade(grade.effectiveGrade), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); IconButton(onClick = { pendingGradeDelete = grade.id }) { Icon(Icons.Default.Delete, "Note löschen") } } } } }
        }
    }
    if (calculationDialog) CalculationDialog(state.visibleGrades, { calculationDialog = false })
    if (targetDialog) TargetDialog(state.visibleGrades, targetText, { targetText = it }, { targetDialog = false })
    if (confirmSubjectDelete) ConfirmDialog("Fach löschen?", "Das Fach und alle seine Noten werden entfernt.", "Löschen", onConfirm = { vm.deleteSubject(id); back() }, close = { confirmSubjectDelete = false })
    pendingGradeDelete?.let { gradeId -> ConfirmDialog("Note löschen?", "Diese Note wird entfernt.", "Löschen", onConfirm = { vm.deleteGrade(gradeId); pendingGradeDelete = null }, close = { pendingGradeDelete = null }) }
}

@Composable
private fun ConfirmDialog(title: String, text: String, confirmLabel: String, onConfirm: () -> Unit, close: () -> Unit) {
    AlertDialog(
        onDismissRequest = close,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(confirmLabel, color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = close) { Text("Abbrechen") } }
    )
}

@Composable
private fun TrendChart(grades: List<com.notix.grades.domain.model.Grade>) {
    val values = grades.asReversed().map { it.effectiveGrade.toFloat() }
    if (values.size < 2) return
    val primary = MaterialTheme.colorScheme.primary
    val tertiary = MaterialTheme.colorScheme.tertiary
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text("Verlauf", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Canvas(Modifier.fillMaxWidth().height(100.dp).padding(8.dp)) {
                val min = 1f
                val max = 6f
                val pad = 6.dp.toPx()
                val step = size.width / (values.size - 1).coerceAtLeast(1)
                val points = values.mapIndexed { index, value -> androidx.compose.ui.geometry.Offset(index * step, pad + (value - min) / (max - min) * (size.height - 2 * pad)) }
                for (index in 0 until points.lastIndex) drawLine(primary, points[index], points[index + 1], strokeWidth = 3.dp.toPx())
                points.forEach { drawCircle(tertiary, 4.dp.toPx(), it) }
            }
        }
    }
}

@Composable
private fun TargetDialog(grades: List<com.notix.grades.domain.model.Grade>, target: String, onTarget: (String) -> Unit, close: () -> Unit) {
    val targetGrade = target.replace(',', '.').toDoubleOrNull()?.takeIf { it in 1.0..6.0 }
    val weight = grades.sumOf { it.weight.toDouble() }
    val current = grades.sumOf { it.effectiveGrade * it.weight.toDouble() }
    val rawNeeded = if (weight > 0 && targetGrade != null) targetGrade * (weight + 1) - current else null
    AlertDialog(onDismissRequest = close, title = { Text("Zielnote") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedTextField(target, { onTarget(it) }, label = { Text("Zielnote (1,0–6,0)") }); Text(rawNeeded?.let { if (it > 6.0) "Mit einer einzelnen Note nicht erreichbar." else "Mit der nächsten Note brauchst du ungefähr ${formatGrade(it.coerceAtLeast(1.0))}." } ?: "Gib eine Note zwischen 1,0 und 6,0 ein.") } }, confirmButton = { TextButton(onClick = close) { Text("Schließen") } })
}

@Composable
private fun CalculationDialog(grades: List<com.notix.grades.domain.model.Grade>, close: () -> Unit) {
    val totalWeight = grades.sumOf { it.weight.toDouble() }
    val weightedGrade = grades.sumOf { it.effectiveGrade * it.weight.toDouble() }
    AlertDialog(
        onDismissRequest = close,
        title = { Text("Berechnung nachvollziehen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                grades.forEach { grade -> Text("Note ${formatGrade(grade.effectiveGrade)} × ${"%.1f".format(grade.weight)} = ${formatGrade(grade.effectiveGrade * grade.weight)}") }
                Text("Gewicht gesamt: ${"%.1f".format(totalWeight)}", fontWeight = FontWeight.SemiBold)
                Text("Gewichtete Noten: ${formatGrade(weightedGrade)}", fontWeight = FontWeight.SemiBold)
                Text(if (totalWeight > 0) "Ergebnis: Note ${formatGrade(weightedGrade / totalWeight)}" else "Noch keine gewichtete Note")
            }
        },
        confirmButton = { TextButton(onClick = close) { Text("Schließen") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TeachersScreen(state: NotixUiState, vm: NotixViewModel, back: () -> Unit) {
    var editor by remember { mutableStateOf(false) }
    Scaffold(topBar = { TopAppBar(title = { Text("Lehrer") }, navigationIcon = { IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück") } }) }, floatingActionButton = { FloatingActionButton(onClick = { editor = true }) { Icon(Icons.Default.Add, "Lehrer hinzufügen") } }) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { items(state.teachers, key = { it.id }) { teacher -> Card(Modifier.fillMaxWidth()) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(teacher.name, fontWeight = FontWeight.SemiBold); Text(teacher.abbreviation + if (teacher.note.isBlank()) "" else " · ${teacher.note}", style = MaterialTheme.typography.bodySmall) }; IconButton(onClick = { vm.deleteTeacher(teacher.id) }) { Icon(Icons.Default.Delete, "Löschen") } } } } }
    }
    if (editor) TeacherEditor({ name, abbr, note -> vm.saveTeacher(0, name, abbr, note); editor = false }, { editor = false })
}

@Composable
private fun EmptyState(title: String, message: String) { Surface(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surfaceVariant) { Column(Modifier.padding(24.dp)) { Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text(message, style = MaterialTheme.typography.bodyMedium) } } }

@Composable
private fun TeacherEditor(save: (String, String, String) -> Unit, close: () -> Unit) {
    var name by remember { mutableStateOf("") }; var abbr by remember { mutableStateOf("") }; var note by remember { mutableStateOf("") }
    AlertDialog(onDismissRequest = close, title = { Text("Lehrer hinzufügen") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedTextField(name, { name = it }, label = { Text("Name") }); OutlinedTextField(abbr, { abbr = it }, label = { Text("Kürzel") }); OutlinedTextField(note, { note = it }, label = { Text("Notiz / Raum") }) } }, confirmButton = { TextButton(enabled = name.isNotBlank(), onClick = { save(name, abbr, note) }) { Text("Speichern") } }, dismissButton = { TextButton(onClick = close) { Text("Abbrechen") } })
}

@Composable
private fun SubjectEditor(current: Subject?, teachers: List<com.notix.grades.domain.model.Teacher>, save: (String, String, SubjectColor, List<Long>, String, String, Float, SubjectArea) -> Unit, close: () -> Unit) {
    var name by remember { mutableStateOf(current?.name ?: "") }; var abbr by remember { mutableStateOf(current?.abbreviation ?: "") }; var color by remember { mutableStateOf(current?.color ?: SubjectColor.BLUE) }; var selected by remember { mutableStateOf(emptySet<Long>()) }
    var learningField by remember { mutableStateOf(current?.learningField ?: "") }; var competenceArea by remember { mutableStateOf(current?.competenceArea ?: "") }; var subjectWeight by remember { mutableStateOf(current?.subjectWeight?.toString() ?: "1.0") }
    var subjectArea by remember { mutableStateOf(current?.subjectArea ?: SubjectArea.NONE) }
    AlertDialog(onDismissRequest = close, title = { Text("Fach hinzufügen") }, text = { Column(verticalArrangement = Arrangement.spacedBy(8.dp)) { OutlinedTextField(name, { name = it }, label = { Text("Fachname") }); OutlinedTextField(abbr, { abbr = it }, label = { Text("Kürzel") }); OutlinedTextField(learningField, { learningField = it }, label = { Text("Lernfeld (optional)") }); OutlinedTextField(competenceArea, { competenceArea = it }, label = { Text("Kompetenzbereich (optional)") }); OutlinedTextField(subjectWeight, { subjectWeight = it }, label = { Text("Fachgewicht") }); Text("Farbe", style = MaterialTheme.typography.labelLarge); SubjectColor.entries.chunked(6).forEach { row -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { row.forEach { c -> FilterChip(selected = color == c, onClick = { color = c }, label = { Box(Modifier.size(24.dp).clip(CircleShape).background(c.color)) }) } } }; Text("Bereich", style = MaterialTheme.typography.labelLarge); Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { SubjectArea.entries.forEach { a -> FilterChip(selected = subjectArea == a, onClick = { subjectArea = a }, label = { Text(a.label) }) } }; if (teachers.isNotEmpty()) { Text("Lehrkräfte", style = MaterialTheme.typography.labelLarge); teachers.forEach { teacher -> FilterChip(selected = teacher.id in selected, onClick = { selected = if (teacher.id in selected) selected - teacher.id else selected + teacher.id }, label = { Text(teacher.abbreviation.ifBlank { teacher.name }) }) } } } }, confirmButton = { TextButton(enabled = name.isNotBlank() && subjectWeight.toFloatOrNull()?.let { it > 0 } == true, onClick = { save(name, abbr, color, selected.toList(), learningField, competenceArea, subjectWeight.toFloatOrNull() ?: 1f, subjectArea) }) { Text("Speichern") } }, dismissButton = { TextButton(onClick = close) { Text("Abbrechen") } })
}

@Composable
private fun PeriodEditor(save: (String, String, PeriodType) -> Unit, close: () -> Unit) {
    var name by remember { mutableStateOf("Halbjahr") }
    var schoolYear by remember { mutableStateOf(currentSchoolYear()) }
    var type by remember { mutableStateOf(PeriodType.SEMESTER) }
    AlertDialog(
        onDismissRequest = close,
        title = { Text("Zeitraum hinzufügen") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Name") })
                OutlinedTextField(schoolYear, { schoolYear = it }, label = { Text("Schuljahr") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PeriodType.entries.forEach { candidate ->
                        FilterChip(selected = type == candidate, onClick = { type = candidate }, label = { Text(candidate.label) })
                    }
                }
            }
        },
        confirmButton = { TextButton(enabled = name.isNotBlank() && schoolYear.isNotBlank(), onClick = { save(name, schoolYear, type) }) { Text("Speichern") } },
        dismissButton = { TextButton(onClick = close) { Text("Abbrechen") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GradeEntryScreen(subjectId: Long, state: NotixUiState, vm: NotixViewModel, back: () -> Unit) {
    val subject = state.subjects.firstOrNull { it.id == subjectId }
    var step by remember { mutableStateOf(0) }
    var gradeText by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<GradeType?>(null) }
    var weight by remember { mutableStateOf("1,0") }
    var description by remember { mutableStateOf("") }
    val grade = gradeText.replace(',', '.').toDoubleOrNull()?.takeIf { it in 1.0..6.0 }
    val parsedWeight = weight.replace(',', '.').toFloatOrNull()?.takeIf { it > 0 }
    val accent = subject?.color?.color ?: MaterialTheme.colorScheme.primary

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Note hinzufügen", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(if (step == 0) "Note eintragen" else "Details", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(if (step == 0) "Schritt 1 von 2" else "Schritt 2 von 2", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)) {
                Column {
                    SelectionRow("Fach", subject?.name ?: "Fach", accent, enabled = false)
                    if (step == 1) {
                        SelectionRow("Note", grade?.let(::formatGrade) ?: "Nicht eingetragen", accent, enabled = false)
                    }
                }
            }

            if (step == 0) {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Deutsche Note", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        OutlinedTextField(value = gradeText, onValueChange = { gradeText = it }, label = { Text("Note (1–6)") }, placeholder = { Text("z. B. 2 oder 2,3") }, singleLine = true, isError = gradeText.isNotBlank() && grade == null, modifier = Modifier.fillMaxWidth())
                        Text("Ganze und Dezimalnoten sind möglich.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Button(onClick = { step = 1 }, enabled = grade != null, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(28.dp)) { Text("Weiter", style = MaterialTheme.typography.titleMedium) }
            } else {
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Prüfungsart", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        GradeType.entries.chunked(2).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                row.forEach { candidate ->
                                    FilterChip(selected = selectedType == candidate, onClick = { selectedType = candidate }, label = { Text(candidate.label) }, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
                Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest)) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Gewichtung") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Beschreibung (optional)") }, placeholder = { Text("z. B. Kapitel 3") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                }
                Button(onClick = { selectedType?.let { vm.saveGrade(0, subjectId, grade!!, it, parsedWeight ?: 1f, LocalDate.now().toString(), description); back() } }, enabled = selectedType != null && parsedWeight != null, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(28.dp)) { Text("Speichern", style = MaterialTheme.typography.titleMedium) }
                TextButton(onClick = { step = 0 }, modifier = Modifier.fillMaxWidth()) { Text("Zurück zur Note") }
            }
        }
    }
}

@Composable
private fun SelectionRow(label: String, value: String, accent: Color, enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
        Box(Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(accent))
        if (enabled) Icon(Icons.Default.ChevronRight, "Auswählen", modifier = Modifier.padding(start = 8.dp))
    }
}
