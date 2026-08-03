package me.ragus.openfing_plus.ui.screens.kanban

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import me.ragus.openfing_plus.domain.Task
import me.ragus.openfing_plus.domain.TaskPriority

/**
 * Representa una columna del tablero Kanban tal y como la ve la UI.
 * La [id] es la clave estable que referencian las tareas ([Task.columnId]).
 */
data class KanbanColumnData(
    val id: String,
    val title: String,
    val tasks: List<Task> = emptyList()
)

/** Estado inmutable del tablero Kanban. Toda mutación pasa por una copia. */
data class KanbanUiState(
    val columns: List<KanbanColumnData> = initialBoard(),
    val isAddDialogVisible: Boolean = false
)

/** Intenciones del usuario que el ViewModel traduce en transiciones de estado. */
sealed interface KanbanIntent {
    data object ShowAddTaskDialog : KanbanIntent
    data object HideAddTaskDialog : KanbanIntent
    data class AddTask(val task: Task) : KanbanIntent
    data class MoveTask(val taskId: String, val targetColumnId: String) : KanbanIntent
    data class DeleteTask(val taskId: String) : KanbanIntent
}

/**
 * ViewModel MVI del tablero Kanban.
 *
 * Expone [uiState] como un [StateFlow] inmutable; el UI solo dispara [KanbanIntent]s
 * a través de [onIntent]. Puesto que la app aún no tiene capa de datos, las tareas
 * iniciales se siembran en memoria; en el futuro un repositorio alimentará el estado.
 */
class KanbanViewModel {
    private val _uiState = MutableStateFlow(KanbanUiState())
    val uiState: StateFlow<KanbanUiState> = _uiState.asStateFlow()

    fun onIntent(intent: KanbanIntent) {
        when (intent) {
            KanbanIntent.ShowAddTaskDialog -> _uiState.update { it.copy(isAddDialogVisible = true) }
            KanbanIntent.HideAddTaskDialog -> _uiState.update { it.copy(isAddDialogVisible = false) }
            is KanbanIntent.AddTask -> addTask(intent.task)
            is KanbanIntent.MoveTask -> moveTask(intent.taskId, intent.targetColumnId)
            is KanbanIntent.DeleteTask -> deleteTask(intent.taskId)
        }
    }

    private fun addTask(task: Task) {
        _uiState.update { state ->
            val columns = state.columns.map { column ->
                if (column.id == task.columnId) column.copy(tasks = column.tasks + task) else column
            }
            // Al añadir la tarea se cierra automáticamente el diálogo.
            state.copy(columns = columns, isAddDialogVisible = false)
        }
    }

    private fun moveTask(taskId: String, targetColumnId: String) {
        _uiState.update { state ->
            val sourceColumn = state.columns.firstOrNull { column ->
                column.tasks.any { it.id == taskId }
            } ?: return@update state // Tarea no encontrada: no-op.

            if (sourceColumn.id == targetColumnId) return@update state // Sin cambio: no-op.

            val moved = sourceColumn.tasks.first { it.id == taskId }

            val columns = state.columns.map { column ->
                when (column.id) {
                    sourceColumn.id -> column.copy(tasks = column.tasks.filterNot { it.id == taskId })
                    targetColumnId -> column.copy(tasks = column.tasks + moved.copy(columnId = targetColumnId))
                    else -> column
                }
            }
            state.copy(columns = columns)
        }
    }

    private fun deleteTask(taskId: String) {
        _uiState.update { state ->
            val columns = state.columns.map { column ->
                column.copy(tasks = column.tasks.filterNot { it.id == taskId })
            }
            state.copy(columns = columns)
        }
    }
}

/** Semilla en memoria del tablero, coherente con las secciones actuales de la app. */
private fun initialBoard(): List<KanbanColumnData> = listOf(
    KanbanColumnData(
        id = "todo",
        title = "Pendientes",
        tasks = listOf(
            Task(
                title = "Repasar Algebra Lineal",
                description = "Estudiar determinantes y matrices inversas.",
                columnId = "todo",
                priority = TaskPriority.LOW,
                tags = listOf("MAT-122")
            ),
            Task(
                title = "Lectura UX",
                description = "Leer el capítulo 3 sobre microinteracciones en aplicaciones.",
                columnId = "todo",
                priority = TaskPriority.MEDIUM,
                tags = listOf("INF-455")
            )
        )
    ),
    KanbanColumnData(
        id = "in_progress",
        title = "En Proceso",
        tasks = listOf(
            Task(
                title = "Crear estructura de UI",
                description = "Configurar Sidebar y navegación base en KMP.",
                columnId = "in_progress",
                priority = TaskPriority.HIGH,
                tags = listOf("INF-455")
            ),
            Task(
                title = "Configurar cliente Moodle",
                description = "Integrar cliente HTTP para endpoints de Moodle.",
                columnId = "in_progress",
                priority = TaskPriority.HIGH,
                tags = listOf("INF-455")
            )
        )
    ),
    KanbanColumnData(
        id = "done",
        title = "Terminado",
        tasks = listOf(
            Task(
                title = "Entregar Guía 1",
                description = "Resolución de sistemas de ecuaciones lineales.",
                columnId = "done",
                priority = TaskPriority.MEDIUM,
                tags = listOf("MAT-122")
            ),
            Task(
                title = "Configurar Entorno KMP",
                description = "Instalación de IntelliJ IDEA y JDK 17.",
                columnId = "done",
                priority = TaskPriority.HIGH,
                tags = listOf("INF-455")
            )
        )
    )
)