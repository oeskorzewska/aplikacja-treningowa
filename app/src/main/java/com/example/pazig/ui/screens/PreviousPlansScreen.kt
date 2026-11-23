package com.example.pazig.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pazig.viewmodel.WorkoutViewModel

@Composable
fun PreviousPlansScreen(
    viewModel: WorkoutViewModel,
    onBack: () -> Unit,
    onNavigateToPlanDetail: (Long) -> Unit // <--- Dodany parametr nawigacyjny przyjmujący ID planu
) {
    val plans by viewModel.allPlans.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text(text = "Poprzednie Plany Treningowe", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(plans) { plan ->
                // Dodaliśmy .clickable{}, które uruchamia przekazaną funkcję nawigacji z ID planu
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onNavigateToPlanDetail(plan.id) // Zakładamy, że encja planu ma pole 'id' typu Long
                        }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = plan.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Czas trwania: ${plan.duration}")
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