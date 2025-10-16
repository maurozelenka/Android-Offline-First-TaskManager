package esei.uvigo.taskmanager

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import esei.uvigo.taskmanager.databinding.FragmentTaskListBinding
import esei.uvigo.taskmanager.model.Category
import esei.uvigo.taskmanager.model.Task
import java.time.LocalDate

class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // La lógica que movimos desde MainActivity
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

        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewTasks.adapter = TaskAdapter(dummyTasks)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}