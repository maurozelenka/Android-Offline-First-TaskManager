package esei.uvigo.taskmanager.ui.tasklist

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.databinding.FragmentTaskListBinding
import androidx.fragment.app.activityViewModels
import esei.uvigo.taskmanager.viewmodel.TaskViewModel

class TaskListFragment : Fragment() {

    private var _binding: FragmentTaskListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private lateinit var taskAdapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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

        setupRecyclerView()
        setupResultListener()
    }

    private fun setupRecyclerView() {
        val tasksFromRepo = TaskRepository.getAllTasks()

        taskAdapter = TaskAdapter(tasksFromRepo) { task ->
            val action = TaskListFragmentDirections.actionTaskListFragmentToTaskDetailFragment(task)
            findNavController().navigate(action)
        }

        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewTasks.adapter = taskAdapter
    }

    private fun setupResultListener() {
        findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<Boolean>("taskUpdated")
            ?.observe(viewLifecycleOwner) { taskUpdated ->
                if (taskUpdated) {
                    taskAdapter.tasks = TaskRepository.getAllTasks()
                    taskAdapter.notifyDataSetChanged()
                    findNavController().currentBackStackEntry?.savedStateHandle?.set("taskUpdated", false)
                }
            }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.task_list_menu, menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_add_task -> {
                val action = TaskListFragmentDirections.actionTaskListFragmentToTaskFormFragment()
                findNavController().navigate(action)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    override fun onResume() {
        super.onResume()
        requireActivity().title = getString(R.string.title_task_list)
    }
}