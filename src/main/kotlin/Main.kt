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
                var toret = false
                var title: String
                do{
                print("Title: ")
                title = readLine()?.trim().orEmpty()
                if (title.isEmpty()) {
                    println("Title cannot be empty.")
                }else
                    toret = true
                }
                while (!toret)

                print("Description: ")
                val description = readLine()?.trim().orEmpty()

                lateinit var dueDate: java.time.LocalDate
                toret = false
                do {
                    print("Due date (YYYY-MM-DD): ")
                    val dueDateStr = readLine()?.trim().orEmpty()
                    try {
                        dueDate = java.time.LocalDate.parse(dueDateStr)
                        toret = true
                    } catch (e: Exception) {
                        println("Invalid date format, please try again.")
                    }
                } while (!toret)

                lateinit var category: Category
                toret = false
                do {
                    println("Choose category: " + Category.values().toList())
                    print("Category: ")
                    val categoryInput = readLine()?.trim()?.uppercase()
                    val found = Category.values().find { it.name == categoryInput }
                    if (found == null) {
                        println("Invalid category, please try again.")
                    } else {
                        category = found
                        toret = true
                    }
                } while (!toret)

                val task = controller.addTask(title, description, dueDate, category)
                println("Task added with id=${task.id}")
            }

            2 -> controller.getAllTasks()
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

