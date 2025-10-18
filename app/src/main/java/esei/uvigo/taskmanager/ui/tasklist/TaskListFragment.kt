package esei.uvigo.taskmanager.ui.tasklist

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.databinding.FragmentTaskListBinding
import esei.uvigo.taskmanager.model.Category
import esei.uvigo.taskmanager.model.Task
import java.time.LocalDate

class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Le decimos al sistema que este fragmento quiere añadir items al menú
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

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

        val taskAdapter = TaskAdapter(dummyTasks) { task ->
            val action = TaskListFragmentDirections.actionTaskListFragmentToTaskDetailFragment(task)
            findNavController().navigate(action)
        }

        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewTasks.adapter = taskAdapter
    }

    // Este método infla (dibuja) nuestro menú en la barra superior
    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.task_list_menu, menu)
    }

    // Este método se llama cuando el usuario pulsa un botón del menú
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_add_task -> {
                // Navegamos al formulario usando la nueva acción
                val action = TaskListFragmentDirections.actionTaskListFragmentToTaskFormFragment()
                findNavController().navigate(action)
                true // Indicamos que hemos gestionado el evento
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}