package me.ragus.openfing_plus.ui.screens.pomodoro

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI

enum class PomodoroMode {
    Work,
    ShortBreak,
    LongBreak
}

@Composable
fun PomodoroScreen() {
    var mode by remember { mutableStateOf(PomodoroMode.Work) }
    
    // Timer values based on mode
    val defaultSeconds = when (mode) {
        PomodoroMode.Work -> 25 * 60
        PomodoroMode.ShortBreak -> 5 * 60
        PomodoroMode.LongBreak -> 15 * 60
    }
    
    var timeRemaining by remember(mode) { mutableStateOf(defaultSeconds) }
    var isRunning by remember { mutableStateOf(false) }

    // Timer Effect
    LaunchedEffect(isRunning, timeRemaining) {
        if (isRunning && timeRemaining > 0) {
            delay(1000L)
            timeRemaining -= 1
        } else if (timeRemaining == 0) {
            isRunning = false
        }
    }

    // Color theme configuration
    val activeColor = if (mode == PomodoroMode.Work) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary
    val displayMinutes = timeRemaining / 60
    val displaySeconds = timeRemaining % 60
    val progress = timeRemaining.toFloat() / defaultSeconds.toFloat()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Pomodoro Screen Title Header
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Temporizador Pomodoro",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Enfócate en tus tareas con la técnica de intervalos",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
            )
        }

        // Mode selectors
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.secondary)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val modes = listOf(
                Triple(PomodoroMode.Work, "Trabajo", MaterialTheme.colorScheme.tertiary),
                Triple(PomodoroMode.ShortBreak, "Descanso Corto", MaterialTheme.colorScheme.primary),
                Triple(PomodoroMode.LongBreak, "Descanso Largo", MaterialTheme.colorScheme.primary)
            )

            modes.forEach { (pMode, label, color) ->
                val isSelected = mode == pMode
                Button(
                    onClick = {
                        mode = pMode
                        isRunning = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) color else Color.Transparent,
                        contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    ),
                    elevation = null,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = label,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Large circular timer representation
        Box(
            modifier = Modifier
                .size(280.dp),
            contentAlignment = Alignment.Center
        ) {
            // Draw progress circle
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 10.dp.toPx()
                // Track outline
                drawCircle(
                    color = Color(0xFFF1F5F9),
                    radius = size.minDimension / 2 - strokeWidth,
                    style = Stroke(width = strokeWidth)
                )
                // Active progress arc
                drawArc(
                    color = activeColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth)
                )
            }

            // Inside circular text timer display
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = String.format("%02d:%02d", displayMinutes, displaySeconds),
                    fontSize = 52.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = if (isRunning) "Tiempo de concentración" else "Pausado",
                    fontSize = 12.sp,
                    color = if (isRunning) activeColor else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Control Buttons (Play/Pause, Reset)
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 24.dp)
        ) {
            // Reset Button
            IconButton(
                onClick = {
                    timeRemaining = defaultSeconds
                    isRunning = false
                },
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary)
                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reiniciar",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }

            // Play/Pause Action Button
            Button(
                onClick = { isRunning = !isRunning },
                colors = ButtonDefaults.buttonColors(containerColor = activeColor),
                shape = CircleShape,
                modifier = Modifier
                    .size(72.dp),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = if (isRunning) "Pausar" else "Comenzar",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
    }
}
