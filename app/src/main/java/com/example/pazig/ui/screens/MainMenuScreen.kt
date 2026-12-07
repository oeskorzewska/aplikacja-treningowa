package com.example.pazig.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun MainMenuScreen(
    onNavigateToAddPlan: () -> Unit,
    onNavigateToDoEx: () -> Unit,
    onNavigateToCalcMaxRep: () -> Unit,
    onNavigateToSeeProgress: () -> Unit,
    onNavigateToCalcPlates: () -> Unit,
    onNavigateToGoals: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Aplikacja Treningowa",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp),
            fontWeight = FontWeight.Bold
        )

        Button(
            onClick = onNavigateToAddPlan,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Dodaj plan treningowy")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateToDoEx,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Wykonaj ćwiczenia")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateToCalcMaxRep,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Policz maksymalny ciężar")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateToCalcPlates,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Kalkulator talerzy")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateToSeeProgress,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Zobacz progres")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onNavigateToGoals,
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Text("Cele treningowe")
        }
    }
}