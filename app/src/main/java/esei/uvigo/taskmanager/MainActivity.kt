package esei.uvigo.taskmanager

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import esei.uvigo.taskmanager.databinding.ActivityMainBinding
import esei.uvigo.taskmanager.model.Task
import esei.uvigo.taskmanager.model.Category
import java.time.LocalDate

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val dummyTasks = List(100) { i ->
            Task(
                id = i,
                title = "Tarea $i",
                description = "Descripción de la tarea $i",
                dueDate = LocalDate.now().plusDays(i.toLong()),
                category = Category.WORK,
                isDone = i % 2 == 0
            )
        }

        val taskAdapter = TaskAdapter(dummyTasks)

        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewTasks.adapter = TaskAdapter(dummyTasks)

    }
}
