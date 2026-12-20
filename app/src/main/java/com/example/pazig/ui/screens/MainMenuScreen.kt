package com.example.pazig.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.DonutLarge
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// Jeden kafelek menu: ikona, nazwa i akcja
private data class MenuTile(val icon: ImageVector, val label: String, val onClick: () -> Unit)

@Composable
fun MainMenuScreen(
    onNavigateToAddPlan: () -> Unit,
    onNavigateToDoEx: () -> Unit,
    onNavigateToCalcMaxRep: () -> Unit,
    onNavigateToSeeProgress: () -> Unit,
    onNavigateToCalcPlates: () -> Unit,
    onNavigateToGoals: () -> Unit,
) {
    val tiles = listOf(
        MenuTile(Icons.Outlined.EditNote, "Dodaj plan treningowy", onNavigateToAddPlan),
        MenuTile(Icons.Outlined.FitnessCenter, "Wykonaj ćwiczenia", onNavigateToDoEx),
        MenuTile(Icons.Outlined.Calculate, "Maksymalny ciężar", onNavigateToCalcMaxRep),
        MenuTile(Icons.Outlined.DonutLarge, "Kalkulator talerzy", onNavigateToCalcPlates),
        MenuTile(Icons.Outlined.Timeline, "Zobacz progres", onNavigateToSeeProgress),
        MenuTile(Icons.Outlined.TrackChanges, "Cele treningowe", onNavigateToGoals),
    )

    // verticalScroll: na małych ekranach menu da się przewinąć
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Aplikacja Treningowa",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Co dziś robimy?",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Siatka kafelków 2 w rzędzie
        tiles.chunked(2).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                rowTiles.forEach { tile ->
                    MenuTileCard(tile, modifier = Modifier.weight(1f))
                }
                // jeśli w rzędzie jest tylko jeden kafelek, zostawiamy puste miejsce
                if (rowTiles.size == 1) Box(modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MenuTileCard(tile: MenuTile, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier
            .height(140.dp)
            .clickable(onClick = tile.onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = tile.icon,
                contentDescription = null,
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tile.label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
