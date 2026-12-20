package com.example.pazig.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pazig.ui.components.ExercisePickerDialog
import com.example.pazig.viewmodel.WorkoutViewModel

@Composable
fun AddWorkoutPlanScreen(
    viewModel: WorkoutViewModel,
    planId: Long? = null, // <--- Jeśli podane, ekran działa w trybie edycji!
    onBack: () -> Unit,
    onNavigateToPreviousPlans: () -> Unit
) {
    var planName by remember { mutableStateOf("") }
    var durationWeeks by remember { mutableStateOf("") }
    var numberOfDaysText by remember { mutableStateOf("") }
    var trainingDays by remember { mutableStateOf(listOf<TrainingDay>()) }
    var isDataLoaded by remember { mutableStateOf(false) }
    // (indeks dnia, indeks ćwiczenia), dla którego otwarte jest okno wyboru z biblioteki
    var pickerTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    // Jeśli przekazano planId, wczytujemy istniejące dane z bazy do formularza
    if (planId != null && !isDataLoaded) {
        val planDetails by viewModel.getPlanDetails(planId).collectAsState(initial = null)
        LaunchedEffect(planDetails) {
            planDetails?.let { details ->
                planName = details.plan.name
                durationWeeks = details.plan.duration
                numberOfDaysText = details.trainingDays.size.toString()

                trainingDays = details.trainingDays.map { dayWithEx ->
                    TrainingDay(
                        dayName = dayWithEx.day.dayName,
                        exercises = dayWithEx.exercises.map { exWithSets ->
                            Exercise(
                                name = exWithSets.exercise.exerciseName,
                                sets = exWithSets.sets.map { set ->
                                    WorkoutSet(reps = set.reps)
                                }.toMutableStateList()
                            )
                        }.toMutableStateList()
                    )
                }
                isDataLoaded = true
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Text(
                text = if (planId == null) "Kreator Planu Treningowego" else "Edytuj Plan Treningowy",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // 1. Nazwa planu
        item {
            OutlinedTextField(
                value = planName,
                onValueChange = { planName = it },
                label = { Text("Nazwa planu (np. FBW 1)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 3. Czas trwania
        item {
            OutlinedTextField(
                value = durationWeeks,
                onValueChange = { durationWeeks = it },
                label = { Text("Czas trwania (np. 6 tygodni)") },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 2. Liczba dni i generowanie
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = numberOfDaysText,
                    onValueChange = { numberOfDaysText = it },
                    label = { Text("Liczba dni w tygodniu") },
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val count = numberOfDaysText.toIntOrNull() ?: 0
                        trainingDays = List(count) { index -> TrainingDay(dayName = "Dzień ${index + 1}") }
                    },
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Ustaw dni")
                }
            }
        }

        // 4. Edycja konkretnych dni, ćwiczeń i serii
        itemsIndexed(trainingDays) { dayIndex, day ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    OutlinedTextField(
                        value = day.dayName,
                        onValueChange = { newName ->
                            val updated = trainingDays.toMutableList()
                            updated[dayIndex] = day.copy(dayName = newName)
                            trainingDays = updated
                        },
                        label = { Text("Nazwa dnia") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Ćwiczenia:", fontWeight = FontWeight.Bold)

                    day.exercises.forEachIndexed { exIndex, exercise ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            OutlinedTextField(
                                value = exercise.name,
                                onValueChange = { newExName ->
                                    val updatedDays = trainingDays.toMutableList()
                                    val updatedExs = day.exercises.toMutableList()
                                    updatedExs[exIndex] = exercise.copy(name = newExName)
                                    updatedDays[dayIndex] = day.copy(exercises = updatedExs)
                                    trainingDays = updatedDays
                                },
                                label = { Text("Nazwa ćwiczenia") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            TextButton(onClick = { pickerTarget = dayIndex to exIndex }) {
                                Text("Wybierz z biblioteki ćwiczeń")
                            }

                            exercise.sets.forEachIndexed { setIndex, workoutSet ->
                                OutlinedTextField(
                                    value = workoutSet.reps,
                                    onValueChange = { r ->
                                        val updatedDays = trainingDays.toMutableList()
                                        val updatedExs = day.exercises.toMutableList()
                                        val updatedSets = exercise.sets.toMutableList()
                                        updatedSets[setIndex] = workoutSet.copy(reps = r)
                                        updatedExs[exIndex] = exercise.copy(sets = updatedSets)
                                        updatedDays[dayIndex] = day.copy(exercises = updatedExs)
                                        trainingDays = updatedDays
                                    },
                                    label = { Text("Powtórzenia (np. 8-10)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            TextButton(onClick = {
                                val updatedDays = trainingDays.toMutableList()
                                val updatedExs = day.exercises.toMutableList()
                                val updatedSets = exercise.sets.toMutableList()
                                updatedSets.add(WorkoutSet())
                                updatedExs[exIndex] = exercise.copy(sets = updatedSets)
                                updatedDays[dayIndex] = day.copy(exercises = updatedExs)
                                trainingDays = updatedDays
                            }) {
                                Text("+ Dodaj serię")
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            val updatedDays = trainingDays.toMutableList()
                            val updatedExs = day.exercises.toMutableList()
                            updatedExs.add(Exercise())
                            updatedDays[dayIndex] = day.copy(exercises = updatedExs)
                            trainingDays = updatedDays
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("+ Dodaj ćwiczenie")
                    }
                }
            }
        }

        // 6. Przycisk zapisu (tworzenie nowego lub zapis zmian)
        item {
            Button(
                onClick = {
                    if (planId == null) {
                        viewModel.saveWorkoutPlan(planName, durationWeeks, trainingDays) {
                            onNavigateToPreviousPlans()
                        }
                    } else {
                        viewModel.updateFullWorkoutPlan(planId, planName, durationWeeks, trainingDays) {
                            onBack() // Powrót do ekranu szczegółów po edycji
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(if (planId == null) "Zapisz plan do bazy" else "Zapisz zmiany")
            }
        }

        if (planId == null) {
            item {
                TextButton(
                    onClick = onNavigateToPreviousPlans,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Przeglądaj poprzednie plany")
                }
            }
        }

        item {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(if (planId == null) "Wróć do menu" else "Anuluj")
            }
        }
    }

    pickerTarget?.let { (dIdx, eIdx) ->
        ExercisePickerDialog(
            onDismiss = { pickerTarget = null },
            onSelect = { chosen ->
                val day = trainingDays.getOrNull(dIdx)
                if (day != null && eIdx in day.exercises.indices) {
                    val updatedExs = day.exercises.toMutableList()
                    updatedExs[eIdx] = updatedExs[eIdx].copy(name = chosen)
                    val updatedDays = trainingDays.toMutableList()
                    updatedDays[dIdx] = day.copy(exercises = updatedExs)
                    trainingDays = updatedDays
                }
                pickerTarget = null
            }
        )
    }
}
