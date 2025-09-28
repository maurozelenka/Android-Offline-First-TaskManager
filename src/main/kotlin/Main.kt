package org.example

//Función auxiliar para imprimir listas de tareas
fun printTasks(list: List<Task>) {
    if (list.isEmpty()) {
        println("No tasks.")
    } else {
        list.forEach { t ->
            println("[${t.id}] ${t.title} - ${if (t.isDone) "Done" else "Pending"} - ${t.category} - ${t.dueDate.formatShort()}")
        }
    }
}

//3. Implement a menu-based CLI:
fun main() {
    val controller = TaskController()

    while (true) {
        println(
            """
            === TASK MANAGER ===
            1) Add task
            2) List tasks
            3) Mark task as done
            4) Show only completed / pending
            0) Exit
            """.trimIndent()
        )

        print("Choose an option: ")
        val option = readLine()?.toIntOrNull()

        when (option) {
            1 -> {
                var toret = false
                var title: String
                do {
                    print("Title: ")
                    title = readLine()?.trim().orEmpty()
                    if (title.isEmpty()) {
                        println("Title cannot be empty.")
                    } else {
                        toret = true
                    }
                } while (!toret)

                print("Description: ")
                val description = readLine()?.trim().orEmpty()

                var dueDate: java.time.LocalDate? = null
                do {
                    print("Due date (YYYY-MM-DD): ")
                    val dueDateStr = readLine()?.trim().orEmpty()
                    try {
                        dueDate = java.time.LocalDate.parse(dueDateStr)
                    } catch (e: Exception) {
                        println("Invalid date format, please try again.")
                    }
                } while (dueDate == null)

                var category: Category? = null
                do {
                    println("Choose category: " + Category.values().toList())
                    print("Category: ")
                    val categoryInput = readLine()?.trim()?.uppercase()
                    category = Category.values().find { it.name == categoryInput }
                    if (category == null) {
                        println("Invalid category, please try again.")
                    }
                } while (category == null)

                val task = controller.addTask(title, description, dueDate, category)
                println("Task added with id=${task.id}")
            }
            2 -> {
                // ANTES: controller.getAllTasks() imprimía
                // AHORA: obtenemos la lista y la imprimimos aquí
                val all = controller.getAllTasks()
                printTasks(all)
            }
            3 -> {
                print("Enter task id: ")
                val id = readLine()?.toIntOrNull()
                if (id == null || id <= 0) {
                    println("Invalid id.")
                } else {
                    val done = controller.markTaskDone(id)
                    if (done) {
                        println("Task $id marked as done.")
                    } else {
                        println("Task with id=$id not found.")
                    }
                }
            }
            4 -> {
                println("1) Completed tasks")
                println("2) Pending tasks")
                print("Choose filter: ")
                when (readLine()?.toIntOrNull()) {
                    1 -> printTasks(controller.filterTasks(true))
                    2 -> printTasks(controller.filterTasks(false))
                    else -> println("Invalid option.")
                }
            }
            0 -> { println("Bye!"); return }
            else -> println("Option not valid.")
        }
        println()
    }
}
