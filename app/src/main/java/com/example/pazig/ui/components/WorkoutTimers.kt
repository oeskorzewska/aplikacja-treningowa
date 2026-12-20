package com.example.pazig.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.dp

// Ukrywa element (zerowy rozmiar), ale NIE usuwa go z kompozycji,
// dzięki czemu stoper/timer liczy dalej po przełączeniu na drugą zakładkę.
private fun Modifier.hidden(hidden: Boolean): Modifier =
    if (hidden) this.layout { _, _ -> layout(0, 0) {} } else this

/** Przełącznik Stoper / Timer przerwy – oba działają niezależnie w tle. */
@Composable
fun WorkoutTimers(modifier: Modifier = Modifier) {
    var mode by rememberSaveable { mutableStateOf(0) }

    Column(modifier = modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = mode == 0, onClick = { mode = 0 }, label = { Text("Stoper") })
            FilterChip(selected = mode == 1, onClick = { mode = 1 }, label = { Text("Timer przerwy") })
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(modifier = Modifier.hidden(mode != 0)) { Stopwatch() }
        Box(modifier = Modifier.hidden(mode != 1)) { RestTimer() }
    }
}
