package com.example.pazig.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

// Gotowe czasy przerwy w sekundach
private val PRESETS_SEC = listOf(30, 60, 90, 120, 180)

private fun presetLabel(sec: Int): String = when {
    sec < 60 -> "$sec s"
    sec % 60 == 0 -> "${sec / 60} min"
    else -> "${sec / 60}:%02d".format(sec % 60)
}

private fun formatCountdown(ms: Long): String {
    val totalSeconds = (ms + 999) / 1000 // zaokrąglamy w górę, żeby 0:00 było tylko na samym końcu
    return "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

/** Timer przerwy między seriami z gotowymi czasami; na końcu wibracja i sygnał dźwiękowy. */
@Composable
fun RestTimer(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var presetSec by rememberSaveable { mutableStateOf(90) }
    var remainingMs by rememberSaveable { mutableStateOf(90_000L) }
    var running by rememberSaveable { mutableStateOf(false) }
    var finished by rememberSaveable { mutableStateOf(false) }

    // Gdy timer działa, odlicza w dół; po dojściu do zera zatrzymuje się i sygnalizuje koniec.
    LaunchedEffect(running) {
        if (running) {
            var last = SystemClock.elapsedRealtime()
            while (remainingMs > 0) {
                delay(50)
                val now = SystemClock.elapsedRealtime()
                remainingMs = (remainingMs - (now - last)).coerceAtLeast(0L)
                last = now
            }
            running = false
            finished = true
            notifyTimerEnd(context)
        }
    }

    fun reset() {
        running = false
        finished = false
        remainingMs = presetSec * 1000L
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PRESETS_SEC.forEach { sec ->
                    FilterChip(
                        selected = presetSec == sec,
                        onClick = {
                            presetSec = sec
                            reset()
                            remainingMs = sec * 1000L
                        },
                        label = { Text(presetLabel(sec)) }
                    )
                }
            }

            Text(
                text = if (finished) "Koniec przerwy!" else formatCountdown(remainingMs),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = if (finished) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp)
            )

            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(onClick = {
                    if (finished || remainingMs <= 0L) reset()
                    running = !running
                }) {
                    Text(if (running) "Pauza" else "Start")
                }
                OutlinedButton(onClick = { reset() }) {
                    Text("Reset")
                }
            }
        }
    }
}

// Wibracja + krótki dźwięk po zakończeniu przerwy
@SuppressLint("MissingPermission")
@Suppress("DEPRECATION")
private fun notifyTimerEnd(context: Context) {
    try {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= 31) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (Build.VERSION.SDK_INT >= 26) {
            vibrator?.vibrate(VibrationEffect.createOneShot(700, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            vibrator?.vibrate(700)
        }
    } catch (_: Exception) {
        // brak wibracji (np. emulator) nie powinien psuć działania timera
    }
    try {
        val tone = ToneGenerator(AudioManager.STREAM_ALARM, 80)
        tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 600)
        Handler(Looper.getMainLooper()).postDelayed({ tone.release() }, 1000)
    } catch (_: Exception) {
    }
}
