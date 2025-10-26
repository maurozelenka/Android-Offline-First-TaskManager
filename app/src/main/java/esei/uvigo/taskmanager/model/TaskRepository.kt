package esei.uvigo.taskmanager.model

import java.time.LocalDate

object TaskRepository {

    private val tasks = mutableListOf<Task>()
    private var currentId = 0

    init {
        tasks.addAll(
            List(20) { i ->
                currentId++
                Task(
                    id = currentId,
                    title = "Tarea $i",
                    description = "Descripción de la tarea $i",
                    dueDate = LocalDate.now().plusDays(i.toLong()),
                    category = if (i % 3 == 0) Category.URGENT else Category.WORK,
                    isDone = i % 2 == 0
                )
            }
        )
    }

    fun getAllTasks(): List<Task> {
        return tasks
    }

    fun getTaskById(id: Int): Task? {
        return tasks.find { it.id == id }
    }

    /**
     * Añade una tarea nueva o actualiza una que existe.
     * Si la tarea tiene id 0, la consideramos nueva.
     */
    fun saveTask(task: Task) {
        if (task.id == 0) {
            currentId++
            tasks.add(
                task.copy(id = currentId)
            )
        } else {
            val index = tasks.indexOfFirst { it.id == task.id }
            if (index != -1) {
                tasks[index] = task
            }
        }
    }
}