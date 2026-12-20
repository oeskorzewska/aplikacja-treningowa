package com.example.pazig.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pazig.data.DayWithExercises
import com.example.pazig.data.SetLogEntity
import com.example.pazig.ui.components.WorkoutTimers
import com.example.pazig.viewmodel.WorkoutViewModel

// Wpisane przez użytkownika dane jednej serii
private data class SetInput(
    val weight: String = "",
    val reps: String = "",
    val difficulty: Int = 0 // 0 = nie wybrano, 1-5
)

private fun formatWeight(w: Double): String =
    if (w % 1.0 == 0.0) w.toInt().toString() else w.toString()

/**
 * Ekran wykonywania treningu: wybór planu -> wybór dnia -> seria po serii
 * wpisujemy ciężar, powtórzenia i trudność. Na górze działa stoper.
 */
@Composable
fun DoExercisesScreen(viewModel: WorkoutViewModel, onBack: () -> Unit) {
    var selectedPlanId by remember { mutableStateOf<Long?>(null) }
    var selectedDayId by remember { mutableStateOf<Long?>(null) }

    // Przycisk "wstecz" cofa o jeden krok wewnątrz ekranu, a dopiero potem do menu
    BackHandler {
        when {
            selectedDayId != null -> selectedDayId = null
            selectedPlanId != null -> selectedPlanId = null
            else -> onBack()
        }
    }

    val planId = selectedPlanId
    val dayId = selectedDayId
    when {
        planId == null -> PlanPicker(viewModel, onPlanSelected = { selectedPlanId = it }, onBack = onBack)
        dayId == null -> DayPicker(
            planId = planId,
            viewModel = viewModel,
            onDaySelected = { selectedDayId = it },
            onBack = { selectedPlanId = null }
        )
        else -> WorkoutSession(
            planId = planId,
            dayId = dayId,
            viewModel = viewModel,
            onFinished = { selectedDayId = null },
            onBack = { selectedDayId = null }
        )
    }
}

@Composable
private fun PlanPicker(
    viewModel: WorkoutViewModel,
    onPlanSelected: (Long) -> Unit,
    onBack: () -> Unit
) {
    val plans by viewModel.allPlans.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Wybierz plan treningowy", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        if (plans.isEmpty()) {
            Text(
                "Nie masz jeszcze żadnych planów. Dodaj plan w menu głównym.",
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(plans) { plan ->
                    Card(modifier = Modifier.fillMaxWidth().clickable { onPlanSelected(plan.id) }) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(plan.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                            Text("Czas trwania: ${plan.duration}")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Wróć do menu")
        }
    }
}

@Composable
private fun DayPicker(
    planId: Long,
    viewModel: WorkoutViewModel,
    onDaySelected: (Long) -> Unit,
    onBack: () -> Unit
) {
    val planWithDetails by viewModel.getPlanDetails(planId).collectAsState(initial = null)

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(
            planWithDetails?.plan?.name ?: "Plan",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text("Wybierz dzień treningowy", style = MaterialTheme.typography.bodyLarge)
        Spacer(modifier = Modifier.height(16.dp))

        val days = planWithDetails?.trainingDays.orEmpty()
        if (planWithDetails != null && days.isEmpty()) {
            Text("Ten plan nie ma dni treningowych.", modifier = Modifier.weight(1f))
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(days) { day ->
                    Card(modifier = Modifier.fillMaxWidth().clickable { onDaySelected(day.day.id) }) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(day.day.dayName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                            Text("Liczba ćwiczeń: ${day.exercises.size}")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text("Wróć do wyboru planu")
        }
    }
}

@Composable
private fun WorkoutSession(
    planId: Long,
    dayId: Long,
    viewModel: WorkoutViewModel,
    onFinished: () -> Unit,
    onBack: () -> Unit
) {
    val planWithDetails by viewModel.getPlanDetails(planId).collectAsState(initial = null)
    val day: DayWithExercises? = planWithDetails?.trainingDays?.firstOrNull { it.day.id == dayId }
    val context = LocalContext.current

    // Dane wpisane w formularzu: klucz = (indeks ćwiczenia, indeks serii)
    val inputs = remember { mutableStateMapOf<Pair<Int, Int>, SetInput>() }
    // Wyniki z poprzedniego treningu: nazwa ćwiczenia -> serie
    val lastLogs = remember { mutableStateMapOf<String, List<SetLogEntity>>() }

    LaunchedEffect(day?.day?.id) {
        day?.exercises?.forEach { ex ->
            val name = ex.exercise.exerciseName
            lastLogs[name] = viewModel.getLastSessionLogs(planId, name)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 16.dp)) {
        Text(
            day?.day?.dayName ?: "Trening",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        WorkoutTimers()
        Spacer(modifier = Modifier.height(8.dp))

        if (day == null) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                itemsIndexed(day.exercises) { exIndex, exerciseWithSets ->
                    val name = exerciseWithSets.exercise.exerciseName
                    val previous = lastLogs[name].orEmpty()

                    Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(4.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))

                            exerciseWithSets.sets.forEachIndexed { setIndex, plannedSet ->
                                val key = exIndex to setIndex
                                val input = inputs[key] ?: SetInput()
                                val prev = previous.firstOrNull { it.setNumber == setIndex + 1 }

                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    "Seria ${setIndex + 1} (plan: ${plannedSet.reps} powt.)",
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (prev != null) {
                                    Text(
                                        "Poprzednio: ${formatWeight(prev.weight)} kg × ${prev.reps}, trudność ${prev.difficulty}/5",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = input.weight,
                                        onValueChange = { inputs[key] = input.copy(weight = it) },
                                        label = { Text("Ciężar (kg)") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = input.reps,
                                        onValueChange = { inputs[key] = input.copy(reps = it.filter(Char::isDigit)) },
                                        label = { Text("Powtórzenia") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Trudność (1 – łatwo, 5 – maksymalnie)",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (level in 1..5) {
                                        FilterChip(
                                            selected = input.difficulty == level,
                                            onClick = {
                                                inputs[key] = input.copy(
                                                    difficulty = if (input.difficulty == level) 0 else level
                                                )
                                            },
                                            label = { Text(level.toString()) }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val hasData = inputs.values.any { it.weight.isNotBlank() || it.reps.isNotBlank() }
        Button(
            onClick = {
                val timestamp = System.currentTimeMillis()
                val logs = mutableListOf<SetLogEntity>()
                day?.exercises?.forEachIndexed { exIndex, ex ->
                    ex.sets.forEachIndexed { setIndex, _ ->
                        val input = inputs[exIndex to setIndex] ?: return@forEachIndexed
                        if (input.weight.isBlank() && input.reps.isBlank()) return@forEachIndexed
                        logs += SetLogEntity(
                            planId = planId,
                            exerciseName = ex.exercise.exerciseName,
                            sessionTimestamp = timestamp,
                            setNumber = setIndex + 1,
                            weight = input.weight.replace(',', '.').toDoubleOrNull() ?: 0.0,
                            reps = input.reps.toIntOrNull() ?: 0,
                            difficulty = input.difficulty
                        )
                    }
                }
                viewModel.saveSessionLogs(logs) {
                    Toast.makeText(context, "Trening zapisany", Toast.LENGTH_SHORT).show()
                    onFinished()
                }
            },
            enabled = day != null && hasData,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Zakończ i zapisz trening")
        }
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Wróć bez zapisywania")
        }
    }
}
