package esei.uvigo.taskmanager.ui.tasklist

import esei.uvigo.taskmanager.model.Category
import esei.uvigo.taskmanager.model.Task

/**
 * Representa un elemento en la lista del RecyclerView.
 * Puede ser una Cabecera (Header) o una Tarea (TaskItem).
 */
sealed class TaskListItem {
    abstract val id: Long

    data class Header(val category: Category) : TaskListItem() {
        override val id: Long = -category.ordinal.toLong() - 1
    }

    data class TaskItem(val task: Task) : TaskListItem() {
        override val id: Long = task.id.toLong()
    }
}