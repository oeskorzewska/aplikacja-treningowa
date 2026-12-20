package com.example.pazig.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pazig.data.SetLogEntity
import com.example.pazig.viewmodel.WorkoutViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ---------- Obliczenia ----------

// Szacowane 1RM tym samym wzorem co w kalkulatorze (Epley)
private fun estimateOneRm(weight: Double, reps: Int): Double =
    if (reps <= 1) weight else weight * (1.0 + reps / 30.0)

// Jeden trening (wszystkie serie danego ćwiczenia z jednego dnia)
private data class SessionSummary(val timestamp: Long, val sets: List<SetLogEntity>) {
    val maxWeight: Double get() = sets.maxOf { it.weight }
    val bestOneRm: Double get() = sets.maxOf { estimateOneRm(it.weight, it.reps) }
    val volume: Double get() = sets.sumOf { it.weight * it.reps }
}

// Wszystko, co wiemy o jednym ćwiczeniu
private data class ExerciseProgress(
    val name: String,
    val sessions: List<SessionSummary>, // od najstarszego do najnowszego
    val heaviestSet: SetLogEntity,      // rekord: największy ciężar
    val bestOneRmSet: SetLogEntity      // rekord: najlepsze szacowane 1RM
) {
    val bestOneRm: Double get() = estimateOneRm(bestOneRmSet.weight, bestOneRmSet.reps)
}

private fun buildProgress(logs: List<SetLogEntity>): List<ExerciseProgress> =
    logs.filter { it.weight > 0 && it.reps > 0 } // puste serie pomijamy
        .groupBy { it.exerciseName }
        .map { (name, sets) ->
            val sessions = sets.groupBy { it.sessionTimestamp }
                .toSortedMap()
                .map { (ts, s) -> SessionSummary(ts, s.sortedBy { it.setNumber }) }
            ExerciseProgress(
                name = name,
                sessions = sessions,
                heaviestSet = sets.maxWith(compareBy<SetLogEntity>({ it.weight }, { it.reps })),
                bestOneRmSet = sets.maxBy { estimateOneRm(it.weight, it.reps) }
            )
        }
        .sortedBy { it.name.lowercase() }

private fun fmtKg(value: Double): String =
    String.format(Locale.US, "%.1f", value).removeSuffix(".0")

private fun fmtDate(timestamp: Long): String =
    SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date(timestamp))

// ---------- Ekran ----------

@Composable
fun SeeProgress(viewModel: WorkoutViewModel, onBack: () -> Unit) {
    val logs by viewModel.allSetLogs.collectAsState()
    val exercises = remember(logs) { buildProgress(logs) }

    var tab by rememberSaveable { mutableStateOf(0) }
    var selectedName by rememberSaveable { mutableStateOf<String?>(null) }
    val selected = exercises.firstOrNull { it.name == selectedName }

    // "Wstecz" z widoku szczegółów wraca do listy, a dopiero z listy do menu
    BackHandler {
        if (selected != null) selectedName = null else onBack()
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        if (selected != null) {
            ExerciseDetail(selected, onBack = { selectedName = null })
        } else {
            Text("Progres", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Progres") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Rekordy życiowe") })
            }
            Spacer(modifier = Modifier.height(16.dp))

            if (exercises.isEmpty()) {
                Text(
                    "Nie masz jeszcze zapisanych treningów. Wykonaj trening w sekcji " +
                        "„Wykonaj ćwiczenia” i zapisz go, a zobaczysz tu swój progres.",
                    modifier = Modifier.weight(1f)
                )
            } else if (tab == 0) {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(exercises) { ex -> ExerciseCard(ex, onClick = { selectedName = ex.name }) }
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(exercises) { ex -> RecordCard(ex) }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text("Wróć do menu")
            }
        }
    }
}

// Karta ćwiczenia na liście (zakładka "Progres")
@Composable
private fun ExerciseCard(ex: ExerciseProgress, onClick: () -> Unit) {
    val first = ex.sessions.first()
    val last = ex.sessions.last()
    val diff = last.maxWeight - first.maxWeight

    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(ex.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text("Treningi: ${ex.sessions.size} · ostatnio: ${fmtDate(last.timestamp)}")
            Text("Ostatni ciężar: ${fmtKg(last.maxWeight)} kg")
            if (ex.sessions.size > 1) {
                val sign = if (diff > 0) "+" else ""
                Text(
                    "Zmiana od początku: $sign${fmtKg(diff)} kg",
                    color = if (diff >= 0) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

// Karta rekordów (zakładka "Rekordy życiowe")
@Composable
private fun RecordCard(ex: ExerciseProgress) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(ex.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            Text("Największy ciężar", style = MaterialTheme.typography.labelLarge)
            Text(
                "${fmtKg(ex.heaviestSet.weight)} kg × ${ex.heaviestSet.reps}",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(fmtDate(ex.heaviestSet.sessionTimestamp), style = MaterialTheme.typography.bodySmall)

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(8.dp))

            Text("Najlepsze szacowane 1RM", style = MaterialTheme.typography.labelLarge)
            Text(
                "${fmtKg(ex.bestOneRm)} kg",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "z serii ${fmtKg(ex.bestOneRmSet.weight)} kg × ${ex.bestOneRmSet.reps} " +
                    "(${fmtDate(ex.bestOneRmSet.sessionTimestamp)})",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

// Szczegóły jednego ćwiczenia: wykres + historia treningów
@Composable
private fun ColumnScope.ExerciseDetail(ex: ExerciseProgress, onBack: () -> Unit) {
    Text(ex.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Spacer(modifier = Modifier.height(12.dp))

    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Szacowane 1RM w kolejnych treningach", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (ex.sessions.size < 2) {
                        Text(
                            "Wykonaj to ćwiczenie jeszcze raz, żeby zobaczyć wykres.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        val values = ex.sessions.map { it.bestOneRm }
                        LineChart(values = values, modifier = Modifier.fillMaxWidth().height(160.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(fmtDate(ex.sessions.first().timestamp), style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${fmtKg(values.min())}–${fmtKg(values.max())} kg",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(fmtDate(ex.sessions.last().timestamp), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        item {
            Text("Historia treningów", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        items(ex.sessions.reversed()) { session ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(fmtDate(session.timestamp), fontWeight = FontWeight.Bold)
                    session.sets.forEach { set ->
                        Text(
                            "Seria ${set.setNumber}: ${fmtKg(set.weight)} kg × ${set.reps}" +
                                if (set.difficulty > 0) " (trudność ${set.difficulty}/5)" else "",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Objętość: ${fmtKg(session.volume)} kg",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    Button(onClick = onBack, modifier = Modifier.fillMaxWidth().height(56.dp)) {
        Text("Wróć do listy")
    }
}

// Prosty wykres liniowy narysowany na Canvas (bez zewnętrznych bibliotek)
@Composable
private fun LineChart(values: List<Double>, modifier: Modifier = Modifier) {
    val lineColor = MaterialTheme.colorScheme.primary
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier) {
        val minV = values.min()
        val maxV = values.max()
        val range = if (maxV - minV < 0.0001) 1.0 else maxV - minV
        val pad = 12.dp.toPx()
        val w = size.width - 2 * pad
        val h = size.height - 2 * pad

        // linie pomocnicze
        for (i in 0..2) {
            val y = pad + h * i / 2f
            drawLine(gridColor, Offset(pad, y), Offset(size.width - pad, y), strokeWidth = 1.dp.toPx())
        }

        val points = values.mapIndexed { i, v ->
            val x = if (values.size == 1) pad + w / 2f else pad + w * i / (values.size - 1)
            val y = pad + h * (1f - ((v - minV) / range).toFloat())
            Offset(x, y)
        }
        for (i in 0 until points.size - 1) {
            drawLine(lineColor, points[i], points[i + 1], strokeWidth = 3.dp.toPx())
        }
        points.forEach { drawCircle(lineColor, radius = 5.dp.toPx(), center = it) }
    }
}
