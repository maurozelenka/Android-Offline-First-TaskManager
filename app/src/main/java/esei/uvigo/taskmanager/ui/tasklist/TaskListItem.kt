package esei.uvigo.taskmanager.ui.tasklist

import esei.uvigo.taskmanager.model.Category
import esei.uvigo.taskmanager.model.Task

sealed class TaskListItem {
    abstract val id: String

    data class Header(val category: Category) : TaskListItem() {
        override val id: String = "HEADER_${category.name}"
    }

    data class TaskItem(val task: Task) : TaskListItem() {
        override val id: String = task.id?.toString() ?: "UNKNOWN"
    }
}