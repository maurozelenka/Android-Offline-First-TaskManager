package org.example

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
                print("Title: ")
                val title = readLine()?.trim().orEmpty()
                if (title.isEmpty()) {
                    println("Title cannot be empty.")
                    continue
                }

                print("Description: ")
                val description = readLine()?.trim().orEmpty()

                print("Due date (YYYY-MM-DD): ")
                val dueDateStr = readLine()?.trim().orEmpty()
                val dueDate = try {
                    java.time.LocalDate.parse(dueDateStr)
                } catch (e: Exception) {
                    println("Invalid date format.")
                    continue
                }

                println("Choose category: " + Category.values().toList())
                print("Category: ")
                val categoryInput = readLine()?.trim()?.uppercase()
                val category = Category.values().find { it.name == categoryInput }
                if (category == null) {
                    println("Invalid category.")
                    continue
                }

                val task = controller.addTask(title, description, dueDate, category)
                println("Task added with id=${task.id}")
            }

            2 -> controller.getAllTasks()
            3 -> {
                print("Enter task id: ")
                val id = readLine()?.toIntOrNull()
                if (id != null) {
                    controller.markTaskDone(id)
                } else {
                    println("Invalid id.")
                }
            }

            4 -> {
                println("1) Completed tasks")
                println("2) Pending tasks")
                print("Choose filter: ")
                when (readLine()?.toIntOrNull()) {
                    1 -> controller.filterTasks(true)
                    2 -> controller.filterTasks(false)
                    else -> println("Invalid option.")
                }
            }
            0 -> { println("Bye!"); return }
            else -> println("Option not valid.")
        }
        println()
    }
}

