package me.ragus.openfing_plus.domain

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import java.time.LocalDate

@OptIn(ExperimentalUuidApi::class)
private fun newId(): String = Uuid.random().toString()

/** Prioridad de una tarea. Ordenada de menor a mayor severidad. */
enum class TaskPriority { LOW, MEDIUM, HIGH, URGENT }

/** Elemento de una lista de verificación dentro de una tarea. */
data class ChecklistItem(
    val id: String = newId(),
    val text: String,
    val isCompleted: Boolean = false
)

/**
 * Modelo de dominio de una tarea del tablero Kanban.
 *
 * [id] se genera automáticamente (UUID), pero puede inyectarse para
 * poder restablecer el estado desde una fuente externa (p. ej. API de Moodle).
 */
data class Task(
    val id: String = newId(),
    val title: String,
    val description: String = "",
    val columnId: String,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: LocalDate? = null,
    val assignees: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val checklist: List<ChecklistItem> = emptyList()
)
