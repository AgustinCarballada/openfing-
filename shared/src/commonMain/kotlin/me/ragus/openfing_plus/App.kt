package me.ragus.openfing_plus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.foundation.window.WindowDraggableContainer
import androidx.compose.ui.window.WindowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.HorizontalRule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.ragus.openfing_plus.ui.components.Sidebar
import me.ragus.openfing_plus.ui.screens.calendar.CalendarScreen
import me.ragus.openfing_plus.ui.screens.dashboard.DashboardScreen
import me.ragus.openfing_plus.ui.screens.easyfing.EasyfingScreen
import me.ragus.openfing_plus.ui.screens.kanban.KanbanScreen
import me.ragus.openfing_plus.ui.screens.pomodoro.PomodoroScreen
import me.ragus.openfing_plus.ui.theme.StudentMoodleTheme

enum class Screen {
    Dashboard,
    Calendar,
    Kanban,
    Easyfing,
    Pomodoro
}

@Composable
fun WindowScope.App() {
    var currentScreen by remember { mutableStateOf(Screen.Dashboard) }

    StudentMoodleTheme {
        // 1. Contenedor Maestro "Vidrioso" con esquinas Aero muy curvas (24.dp)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp) // Espacio para que se aprecie la silueta redondeada sobre el fondo
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xE62968FB), // Tu celeste FING vibrante con 90% de opacidad arriba
                            Color(0xFA121214)  // Fondo oscuro con 98% de opacidad abajo para contraste
                        )
                    )
                )
                // Bisel metálico sutil (borde blanco semi-transparente que imita el reflejo del vidrio)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.4f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // 2. Barra de Título Arrastrable integrada
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .background(Color.White.copy(alpha = 0.04f)) // Brillo extra en el header
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Título de la app
                        Text(
                            text = "openFing+",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            style = MaterialTheme.typography.titleSmall
                        )

                        // 3. Botones de Control Personalizados estilo Aero burbuja
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Minimizar
                            CustomWindowButton(
                                onClick = { /* Minimizar ventana: manejado por el S.O. */ },
                                color = Color(0xFFFFBD2E) // Amarillo cálido
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HorizontalRule,
                                    contentDescription = "Minimizar",
                                    tint = Color.Black.copy(alpha = 0.6f),
                                    modifier = Modifier.size(8.dp)
                                )
                            }

                            // Maximizar
                            CustomWindowButton(
                                onClick = { /* Maximizar ventana */ },
                                color = Color(0xFF27C93F) // Verde vibrante
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CropSquare,
                                    contentDescription = "Maximizar",
                                    tint = Color.Black.copy(alpha = 0.6f),
                                    modifier = Modifier.size(8.dp)
                                )
                            }

                            // Cerrar
                            CustomWindowButton(
                                onClick = { System.exit(0) }, // Cierra el proceso directo
                                color = Color(0xFFFF5F56) // Rojo clásico
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar",
                                    tint = Color.Black.copy(alpha = 0.7f),
                                    modifier = Modifier.size(8.dp)
                                )
                            }
                        }
                    }

                // 4. Tu Navegación y Vistas de Pantalla (Estructura original intacta)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    // Sidebar Navigation
                    Sidebar(
                        currentScreen = currentScreen,
                        onScreenSelected = { currentScreen = it }
                    )

                    // Usamos VerticalDivider (el Divider deprecado de antes para evitar warnings)
                    VerticalDivider(
                        modifier = Modifier.fillMaxHeight(),
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f) // Divisor sutil transparente
                    )

                    // Core Screen view container
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    ) {
                        when (currentScreen) {
                            Screen.Dashboard -> DashboardScreen()
                            Screen.Calendar -> CalendarScreen()
                            Screen.Kanban -> KanbanScreen()
                            Screen.Easyfing -> EasyfingScreen()
                            Screen.Pomodoro -> PomodoroScreen()
                        }
                    }
                }
            }
        }
    }
}

// Botones redondeados personalizados con efecto de relieve
@Composable
fun CustomWindowButton(
    onClick: () -> Unit,
    color: Color,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(13.dp)
            .clip(RoundedCornerShape(50))
            .background(color)
            .clickable { onClick() }
            .border(
                width = 0.5.dp,
                color = Color.White.copy(alpha = 0.25f),
                shape = RoundedCornerShape(50)
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}