package com.example.pazig.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pazig.data.WorkoutPlanEntity
import com.example.pazig.viewmodel.WorkoutViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreviousPlansScreen(
    viewModel: WorkoutViewModel,
    onBack: () -> Unit,
    onNavigateToPlanDetail: (Long) -> Unit // <--- Dodany parametr nawigacyjny przyjmujący ID planu
) {
    val plans by viewModel.allPlans.collectAsState()
    // Plan, który użytkownik chce usunąć (czeka na potwierdzenie)
    var planToDelete by remember { mutableStateOf<WorkoutPlanEntity?>(null) }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(text = "Poprzednie Plany Treningowe", style = MaterialTheme.typography.headlineMedium)
        if (plans.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Przesuń plan w lewo, aby go usunąć.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(plans, key = { it.id }) { plan ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { value ->
                        if (value == SwipeToDismissBoxValue.EndToStart) {
                            planToDelete = plan // pytamy o potwierdzenie
                        }
                        false // kafelek zawsze wraca na miejsce, usuwa dopiero potwierdzenie
                    }
                )

                SwipeToDismissBox(
                    state = dismissState,
                    enableDismissFromStartToEnd = false, // tylko przesunięcie w lewo
                    backgroundContent = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.error)
                                .padding(horizontal = 20.dp),
                            contentAlignment = Alignment.CenterEnd
                        ) {
                            Text(
                                "Usuń",
                                color = MaterialTheme.colorScheme.onError,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToPlanDetail(plan.id) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = plan.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Czas trwania: ${plan.duration}")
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

    planToDelete?.let { plan ->
        AlertDialog(
            onDismissRequest = { planToDelete = null },
            title = { Text("Usunąć plan?") },
            text = {
                Text("Plan „${plan.name}” zostanie usunięty razem z dniami i ćwiczeniami. Tej operacji nie można cofnąć.")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePlan(plan.id)
                    planToDelete = null
                }) {
                    Text("Usuń", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { planToDelete = null }) { Text("Anuluj") }
            }
        )
    }
}
