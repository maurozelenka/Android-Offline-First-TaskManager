package esei.uvigo.taskmanager

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import esei.uvigo.taskmanager.model.Task
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private val tasks = mutableListOf<Task>()
    private var nextId = 1

    private lateinit var tvTaskList: TextView
    private lateinit var etTaskTitle: EditText
    private lateinit var etTaskId: EditText
    private lateinit var btnAddTask: Button
    private lateinit var btnMarkDone: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tvTaskList = findViewById(R.id.textViewTaskList)
        etTaskTitle = findViewById(R.id.editTextNewTask)
        etTaskId = findViewById(R.id.editTextTaskId)
        btnAddTask = findViewById(R.id.buttonAddTask)
        btnMarkDone = findViewById(R.id.buttonMarkDone)

        updateTaskList()

        btnAddTask.setOnClickListener {
            val title = etTaskTitle.text.toString().trim()
            if (title.isEmpty()) {
                etTaskTitle.error = "Title cannot be empty"
                return@setOnClickListener
            }

            addTask(title)
            etTaskTitle.text.clear()
            updateTaskList()
        }

        btnMarkDone.setOnClickListener {
            val idText = etTaskId.text.toString().trim()
            val id = idText.toIntOrNull()

            if (id == null) {
                etTaskId.error = "Invalid ID"
                return@setOnClickListener
            }

            val task = tasks.find { it.id == id }
            if (task == null) {
                etTaskId.error = "Task not found"
            } else {
                task.isDone = true
                updateTaskList()
                etTaskId.text.clear()
            }
        }


    }

    private fun addTask(title: String) {
        val task = Task(
            id = nextId++,
            title = title,
            description = "",
            dueDate = LocalDate.now(),
            category = esei.uvigo.taskmanager.model.Category.WORK, // valor por defecto
            isDone = false
        )
        tasks.add(task)
    }

    private fun updateTaskList() {
        tvTaskList.text = if (tasks.isEmpty()) {
            "No tasks yet."
        } else {
            tasks.joinToString("\n") { task ->
                "[${task.id}] ${task.title} - ${if (task.isDone) "Done" else "Pending"}"
            }
        }
    }
}
