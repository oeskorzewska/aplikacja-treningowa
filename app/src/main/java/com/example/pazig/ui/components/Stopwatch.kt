package com.example.pazig.ui.components

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Zamienia milisekundy na tekst mm:ss.d (np. 01:05.3). */
fun formatStopwatch(ms: Long): String {
    val totalTenths = ms / 100
    val tenths = totalTenths % 10
    val totalSeconds = totalTenths / 10
    val seconds = totalSeconds % 60
    val minutes = totalSeconds / 60
    return "%02d:%02d.%d".format(minutes, seconds, tenths)
}

/** Wbudowany stoper (np. do odmierzania przerw między seriami): Start / Pauza / Reset. */
@Composable
fun Stopwatch(modifier: Modifier = Modifier) {
    var elapsedMs by rememberSaveable { mutableStateOf(0L) }
    var running by rememberSaveable { mutableStateOf(false) }

    // Gdy stoper działa, dolicza upływający czas; po zatrzymaniu pętla się kończy.
    LaunchedEffect(running) {
        if (running) {
            var last = SystemClock.elapsedRealtime()
            while (true) {
                delay(50)
                val now = SystemClock.elapsedRealtime()
                elapsedMs += now - last
                last = now
            }
        }
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = formatStopwatch(elapsedMs),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = { running = !running }) {
                    Text(if (running) "Pauza" else if (elapsedMs > 0) "Wznów" else "Start")
                }
                OutlinedButton(
                    onClick = { running = false; elapsedMs = 0L },
                    enabled = elapsedMs > 0L
                ) {
                    Text("Reset")
                }
            }
        }
    }
}
