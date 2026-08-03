@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package me.ragus.openfing_plus.ui.screens.kanban

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.ragus.openfing_plus.domain.ChecklistItem
import me.ragus.openfing_plus.domain.Task
import me.ragus.openfing_plus.domain.TaskPriority
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private val priorityLabels: Map<TaskPriority, String> = mapOf(
    TaskPriority.LOW to "Baja",
    TaskPriority.MEDIUM to "Media",
    TaskPriority.HIGH to "Alta",
    TaskPriority.URGENT to "Urgente"
)

/**
 * Diálogo Material 3 para crear una nueva tarea.
 *
 * El estado del formulario es local a la composición (se recuerda por apertura).
 * Al confirmar, construye un [Task] validado y lo entrega por [onConfirm]; la
 * responsabilidad de persistirlo recae en el ViewModel (patrón MVI).
 */
@Composable
fun AddTaskDialog(
    columns: List<KanbanColumnData>,
    onDismiss: () -> Unit,
    onConfirm: (Task) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedColumnId by remember { mutableStateOf(columns.first().id) }
    var selectedPriority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var dueDate by remember { mutableStateOf<LocalDate?>(null) }
    var tags by remember { mutableStateOf<List<String>>(emptyList()) }
    var assignees by remember { mutableStateOf<List<String>>(emptyList()) }
    var checklist by remember { mutableStateOf<List<ChecklistItem>>(emptyList()) }
    var showTitleError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    if (title.isBlank()) {
                        showTitleError = true
                    } else {
                        onConfirm(
                            Task(
                                title = title.trim(),
                                description = description.trim(),
                                columnId = selectedColumnId,
                                priority = selectedPriority,
                                dueDate = dueDate,
                                tags = tags,
                                assignees = assignees,
                                checklist = checklist
                            )
                        )
                    }
                }
            ) {
                Text("Añadir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        },
        title = { Text("Añadir Tarea", style = MaterialTheme.typography.titleLarge) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (it.isNotBlank()) showTitleError = false
                        },
                        label = { Text("Título *") },
                        isError = showTitleError,
                        supportingText = if (showTitleError) {
                            { Text("El título es obligatorio") }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Descripción") },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item { SectionLabel("Columna destino") }
                item {
                    FilterChipsRow(
                        options = columns.map { it.id to it.title },
                        selectedId = selectedColumnId,
                        onSelect = { selectedColumnId = it }
                    )
                }

                item { SectionLabel("Prioridad") }
                item {
                    FilterChipsRow(
                        options = TaskPriority.entries.map { it.name to priorityLabels.getValue(it) },
                        selectedId = selectedPriority.name,
                        onSelect = { selectedPriority = TaskPriority.valueOf(it) }
                    )
                }

                item { DueDateField(dueDate = dueDate, onChange = { dueDate = it }) }

                item {
                    AddableChipList(
                        label = "Etiquetas",
                        placeholder = "Ej. MAT-122",
                        items = tags,
                        onAdd = { tags = tags + it },
                        onRemove = { tags = tags - it }
                    )
                }

                item {
                    AddableChipList(
                        label = "Asignados",
                        placeholder = "Nombre",
                        items = assignees,
                        onAdd = { assignees = assignees + it },
                        onRemove = { assignees = assignees - it }
                    )
                }

                item {
                    ChecklistEditor(
                        items = checklist,
                        onAdd = { checklist = checklist + ChecklistItem(text = it) },
                        onRemove = { id -> checklist = checklist.filterNot { it.id == id } },
                        onToggle = { id, completed ->
                            checklist = checklist.map {
                                if (it.id == id) it.copy(isCompleted = completed) else it
                            }
                        },
                        onEditText = { id, text ->
                            checklist = checklist.map {
                                if (it.id == id) it.copy(text = text) else it
                            }
                        }
                    )
                }
            }
        }
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

/** Fila de chips de selección única para columna y prioridad. */
@Composable
private fun FilterChipsRow(
    options: List<Pair<String, String>>,
    selectedId: String,
    onSelect: (String) -> Unit
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { (id, label) ->
            FilterChip(
                selected = selectedId == id,
                onClick = { onSelect(id) },
                label = { Text(label) }
            )
        }
    }
}

/** Campo de fecha de vencimiento opcional, con selector DatePicker de M3. */
@Composable
private fun DueDateField(
    dueDate: LocalDate?,
    onChange: (LocalDate?) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = dueDate?.toString() ?: "",
        onValueChange = {},
        readOnly = true,
        label = { Text("Fecha de vencimiento") },
        placeholder = { Text("Opcional") },
        leadingIcon = {
            IconButton(onClick = { showDatePicker = true }) {
                Icon(Icons.Default.DateRange, contentDescription = "Elegir fecha")
            }
        },
        trailingIcon = if (dueDate != null) {
            {
                IconButton(onClick = { onChange(null) }) {
                    Icon(Icons.Default.Close, contentDescription = "Quitar fecha")
                }
            }
        } else null,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = dueDate
                ?.atStartOfDay(ZoneId.systemDefault())
                ?.toInstant()
                ?.toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onChange(
                                Instant.ofEpochMilli(millis)
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDate()
                            )
                        }
                        showDatePicker = false
                    }
                ) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/**
 * Lista de chips añadibles (etiquetas / asignados).
 * Escribe un texto y pulsa Enter o el botón + para añadirlo.
 */
@Composable
private fun AddableChipList(
    label: String,
    placeholder: String,
    items: List<String>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text(label) },
                placeholder = { Text(placeholder) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (input.isNotBlank()) {
                        onAdd(input.trim())
                        input = ""
                    }
                }),
                modifier = Modifier.weight(1f)
            )
            FilledTonalIconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        onAdd(input.trim())
                        input = ""
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir")
            }
        }

        if (items.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items.forEach { item ->
                    InputChip(
                        selected = false,
                        onClick = {},
                        label = { Text(item) },
                        trailingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { onRemove(item) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Quitar $item",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

/** Editor de lista de verificación: añade, edita, marca y elimina elementos. */
@Composable
private fun ChecklistEditor(
    items: List<ChecklistItem>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onEditText: (String, String) -> Unit
) {
    var newItem by remember { mutableStateOf("") }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionLabel("Lista de verificación")

        items.forEach { item ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Checkbox(
                    checked = item.isCompleted,
                    onCheckedChange = { onToggle(item.id, it) }
                )
                OutlinedTextField(
                    value = item.text,
                    onValueChange = { onEditText(item.id, it) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { onRemove(item.id) }) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Eliminar elemento",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = newItem,
                onValueChange = { newItem = it },
                placeholder = { Text("Añadir elemento…") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = {
                    if (newItem.isNotBlank()) {
                        onAdd(newItem.trim())
                        newItem = ""
                    }
                }),
                modifier = Modifier.weight(1f)
            )
            FilledTonalIconButton(
                onClick = {
                    if (newItem.isNotBlank()) {
                        onAdd(newItem.trim())
                        newItem = ""
                    }
                }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Añadir elemento")
            }
        }
    }
}
