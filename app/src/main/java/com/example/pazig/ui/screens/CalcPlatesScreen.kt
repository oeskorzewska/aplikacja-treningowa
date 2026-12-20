package com.example.pazig.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.util.Locale
import kotlin.math.roundToInt

private data class PlatesResult(
    val perSide: List<Pair<Double, Int>>,
    val totalAchieved: Double,
    val remainder: Double
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalcPlates(
    onBack: () -> Unit,
    initialWeight: Double? = null
) {
    var targetInput by rememberSaveable {
        mutableStateOf(initialWeight?.let { formatPlate(it) } ?: "")
    }
    var barWeight by rememberSaveable { mutableStateOf(20.0) }

    val availablePlates = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
    val barOptions = listOf(20.0, 15.0, 10.0)

    val targetWeight = targetInput.replace(',', '.').toDoubleOrNull()
    val result = if (targetWeight != null && targetWeight >= barWeight) {
        calculatePlatesPerSide(targetWeight, barWeight, availablePlates)
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Kalkulator Talerzy",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        OutlinedTextField(
            value = targetInput,
            onValueChange = { targetInput = it },
            label = { Text("Docelowy ciężar (kg)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Waga gryfu",
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            barOptions.forEach { option ->
                FilterChip(
                    selected = barWeight == option,
                    onClick = { barWeight = option },
                    label = { Text("${formatPlate(option)} kg") },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (targetWeight != null && targetWeight < barWeight) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Ciężar musi być większy lub równy wadze gryfu (${formatPlate(barWeight)} kg).",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (result != null) {
            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Na każdą stronę sztangi:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    if (result.perSide.isEmpty()) {
                        Text("Sam gryf — bez talerzy")
                    } else {
                        result.perSide.forEach { (plate, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${formatPlate(plate)} kg")
                                Text(
                                    text = "$count szt.",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "Łącznie na sztandze: ${formatPlate(result.totalAchieved)} kg",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    if (result.remainder > 0.01) {
                        Text(
                            text = "Brakuje: ${formatPlate(result.remainder)} kg (za małe talerze)",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Wróć do menu")
        }
    }
}

private fun calculatePlatesPerSide(
    targetTotal: Double,
    barWeight: Double,
    platesDesc: List<Double>
): PlatesResult {
    val quarterUnitsPerSide = (((targetTotal - barWeight) / 2.0) * 4.0)
        .roundToInt()
        .coerceAtLeast(0)

    var remaining = quarterUnitsPerSide
    val list = mutableListOf<Pair<Double, Int>>()

    for (plate in platesDesc) {
        val units = (plate * 4.0).roundToInt()
        if (units > 0 && remaining >= units) {
            val count = remaining / units
            remaining %= units
            list.add(plate to count)
        }
    }

    val used = quarterUnitsPerSide - remaining
    return PlatesResult(
        perSide = list,
        totalAchieved = barWeight + (used / 4.0) * 2.0,
        remainder = (remaining / 4.0) * 2.0
    )
}

private fun formatPlate(value: Double): String {
    return String.format(Locale.US, "%.2f", value)
        .removeSuffix("0")
        .removeSuffix(".0")
}