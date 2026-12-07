package com.example.pazig.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pazig.data.TrainingGoalEntity
import com.example.pazig.viewmodel.WorkoutViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun currentDateString(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalsScreen(
    viewModel: WorkoutViewModel,
    onBack: () -> Unit
) {
    val goals by viewModel.goals.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var goalForLaterCompletion by remember { mutableStateOf<TrainingGoalEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cele treningowe") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Wróć")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Text(
                    text = "+",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { padding ->
        if (goals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Brak celów. Kliknij +, aby dodać np. podciągnięcie.")
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(goals, key = { it.id }) { goal ->
                    GoalCard(
                        goal = goal,
                        onCompleted = { viewModel.markGoalCompleted(goal) },
                        onFailedInTime = { viewModel.markGoalNotCompletedInTime(goal) },
                        onCompletedLaterClick = { goalForLaterCompletion = goal },
                        onDelete = { viewModel.deleteGoal(goal) }
                    )
                }
            }
        }

        if (showAddDialog) {
            AddGoalDialog(
                onDismiss = { showAddDialog = false },
                onSave = { title, weeks, note ->
                    viewModel.addGoal(
                        title = title,
                        targetWeeks = weeks,
                        startDate = currentDateString(),
                        note = note
                    )
                    showAddDialog = false
                }
            )
        }

        goalForLaterCompletion?.let { targetGoal ->
            CompletedLaterDialog(
                goal = targetGoal,
                onDismiss = { goalForLaterCompletion = null },
                onConfirm = { actualWeeks ->
                    viewModel.markGoalCompletedLater(targetGoal, actualWeeks)
                    goalForLaterCompletion = null
                }
            )
        }
    }
}

@Composable
private fun GoalCard(
    goal: TrainingGoalEntity,
    onCompleted: () -> Unit,
    onFailedInTime: () -> Unit,
    onCompletedLaterClick: () -> Unit,
    onDelete: () -> Unit
) {
    val parsedStatus = runCatching { GoalStatus.valueOf(goal.status) }
        .getOrDefault(GoalStatus.IN_PROGRESS)

    val timeLabel = goal.targetWeeks?.let { "Czas: $it tyg." } ?: "Bez ustalonego czasu"
    val statusText = when (parsedStatus) {
        GoalStatus.IN_PROGRESS -> "W trakcie"
        GoalStatus.COMPLETED_ON_TIME -> "Wykonano"
        GoalStatus.FAILED_DEADLINE -> {
            val planned = goal.targetWeeks?.let { "po $it tyg." } ?: "w wyznaczonym czasie"
            "Nie wykonano $planned"
        }
        GoalStatus.COMPLETED_AFTER_EXTENSION -> {
            val planned = goal.targetWeeks?.let { "$it tyg." } ?: "terminie"
            val actual = goal.completedInWeeks?.let { "$it tyg." } ?: "później"
            "Nie w $planned — udało się po $actual"
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = goal.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onDelete) {
                    Text("Usuń")
                }
            }

            Text(
                text = "$timeLabel • Start: ${goal.startDate}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = "Status: $statusText",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = when (parsedStatus) {
                    GoalStatus.COMPLETED_ON_TIME,
                    GoalStatus.COMPLETED_AFTER_EXTENSION -> MaterialTheme.colorScheme.primary
                    GoalStatus.FAILED_DEADLINE -> MaterialTheme.colorScheme.error
                    GoalStatus.IN_PROGRESS -> MaterialTheme.colorScheme.onSurface
                }
            )

            if (goal.note.isNotBlank()) {
                Text(
                    text = goal.note,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCompleted,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Wykonano")
                }
                OutlinedButton(
                    onClick = onFailedInTime,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Nie w czasie")
                }
            }

            if (parsedStatus == GoalStatus.FAILED_DEADLINE || parsedStatus == GoalStatus.IN_PROGRESS) {
                TextButton(
                    onClick = onCompletedLaterClick,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Udało się później (np. po 5 tyg.)")
                }
            }
        }
    }
}

@Composable
private fun AddGoalDialog(
    onDismiss: () -> Unit,
    onSave: (String, Int?, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var hasDeadline by remember { mutableStateOf(true) }
    var weeksText by remember { mutableStateOf("3") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nowy cel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Cel (np. Podciągnięcie)") },
                    singleLine = true
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Checkbox(
                        checked = hasDeadline,
                        onCheckedChange = { hasDeadline = it }
                    )
                    Text("Ustalony czas (w tygodniach)")
                }

                if (hasDeadline) {
                    OutlinedTextField(
                        value = weeksText,
                        onValueChange = { weeksText = it },
                        label = { Text("Liczba tygodni (np. 3)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Notatka (opcjonalnie)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val weeks = if (hasDeadline) weeksText.toIntOrNull() else null
                    val isValidTime = !hasDeadline || (weeks != null && weeks > 0)
                    if (title.isNotBlank() && isValidTime) {
                        onSave(title, weeks, note)
                    }
                }
            ) {
                Text("Zapisz")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        }
    )
}

@Composable
private fun CompletedLaterDialog(
    goal: TrainingGoalEntity,
    onDismiss: () -> Unit,
    onConfirm: (Int?) -> Unit
) {
    val defaultWeeks = ((goal.targetWeeks ?: 3) + 2).toString()
    var actualWeeksText by remember { mutableStateOf(defaultWeeks) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Udało się później") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Cel: ${goal.title}")
                OutlinedTextField(
                    value = actualWeeksText,
                    onValueChange = { actualWeeksText = it },
                    label = { Text("Po ilu tygodniach się udało?") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = actualWeeksText.toIntOrNull()?.takeIf { it > 0 }
                    onConfirm(parsed)
                }
            ) {
                Text("Zapisz sukces")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Anuluj")
            }
        }
    )
}