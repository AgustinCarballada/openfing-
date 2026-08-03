package me.ragus.openfing_plus.ui.screens.kanban

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.ragus.openfing_plus.domain.Task
import me.ragus.openfing_plus.domain.TaskPriority

/** Color asociado a cada prioridad, coherente con el tema de la app. */
private val TaskPriority.color: Color
    @Composable get() = when (this) {
        TaskPriority.LOW -> MaterialTheme.colorScheme.primary
        TaskPriority.MEDIUM -> Color(0xFFF59E0B) // Naranja cálido
        TaskPriority.HIGH -> MaterialTheme.colorScheme.tertiary
        TaskPriority.URGENT -> Color(0xFFB91C1C) // Rojo profundo
    }

/** Etiqueta en español de cada prioridad. */
private val TaskPriority.label: String
    get() = when (this) {
        TaskPriority.LOW -> "Baja"
        TaskPriority.MEDIUM -> "Media"
        TaskPriority.HIGH -> "Alta"
        TaskPriority.URGENT -> "Urgente"
    }

@Composable
fun KanbanScreen(viewModel: KanbanViewModel = remember { KanbanViewModel() }) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp)
    ) {
        // Cabecera del tablero
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Tablero Kanban",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Organiza y gestiona las actividades del semestre",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }

            Button(
                onClick = { viewModel.onIntent(KanbanIntent.ShowAddTaskDialog) },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir tarea", tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Añadir Tarea", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Columnas del tablero
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            state.columns.forEach { column ->
                KanbanColumn(
                    column = column,
                    moveTargets = state.columns.filterNot { it.id == column.id },
                    onMoveTask = { taskId, target -> viewModel.onIntent(KanbanIntent.MoveTask(taskId, target)) },
                    onDeleteTask = { taskId -> viewModel.onIntent(KanbanIntent.DeleteTask(taskId)) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (state.isAddDialogVisible) {
        AddTaskDialog(
            columns = state.columns,
            onDismiss = { viewModel.onIntent(KanbanIntent.HideAddTaskDialog) },
            onConfirm = { task -> viewModel.onIntent(KanbanIntent.AddTask(task)) }
        )
    }
}

@Composable
private fun KanbanColumn(
    column: KanbanColumnData,
    moveTargets: List<KanbanColumnData>,
    onMoveTask: (taskId: String, targetColumnId: String) -> Unit,
    onDeleteTask: (taskId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val headerColor = when (column.id) {
        "in_progress" -> Color(0xFFF59E0B) // Naranja cálido
        "done" -> Color(0xFF10B981)        // Verde esmeralda
        else -> MaterialTheme.colorScheme.primary
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(headerColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = column.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.outline)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = column.tasks.size.toString(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(column.tasks, key = { it.id }) { task ->
                KanbanTaskCard(
                    task = task,
                    moveTargets = moveTargets,
                    onMoveTask = onMoveTask,
                    onDeleteTask = onDeleteTask
                )
            }
        }
    }
}

@Composable
private fun KanbanTaskCard(
    task: Task,
    moveTargets: List<KanbanColumnData>,
    onMoveTask: (taskId: String, targetColumnId: String) -> Unit,
    onDeleteTask: (taskId: String) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Primera etiqueta como "materia"
                if (task.tags.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = task.tags.first(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Badge de prioridad
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(task.priority.color)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = task.priority.label,
                            fontSize = 10.sp,
                            color = task.priority.color,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Menú de acciones: mover a otra columna o eliminar
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreHoriz,
                                contentDescription = "Opciones",
                                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                            if (moveTargets.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("No hay más columnas") },
                                    enabled = false,
                                    onClick = { menuExpanded = false }
                                )
                            } else {
                                moveTargets.forEach { target ->
                                    DropdownMenuItem(
                                        text = { Text("→ ${target.title}") },
                                        onClick = {
                                            onMoveTask(task.id, target.id)
                                            menuExpanded = false
                                        }
                                    )
                                }
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "Eliminar tarea",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                },
                                onClick = {
                                    onDeleteTask(task.id)
                                    menuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = task.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (task.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = task.description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                    lineHeight = 16.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Pie de tarjeta: fecha de vencimiento, progreso del checklist y etiquetas extra.
            val progress = checklistProgress(task)
            if (task.dueDate != null || progress != null || task.tags.size > 1) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    task.dueDate?.let {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = "Fecha de vencimiento",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = it.toString(),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    progress?.let { (done, total) ->
                        Text(
                            text = "✓ $done/$total",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (task.tags.size > 1) {
                        Text(
                            text = "+${task.tags.size - 1}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun checklistProgress(task: Task): Pair<Int, Int>? {
    if (task.checklist.isEmpty()) return null
    return task.checklist.count { it.isCompleted } to task.checklist.size
}