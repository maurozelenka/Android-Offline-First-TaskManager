package esei.uvigo.taskmanager.ui.taskdetail

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.databinding.FragmentTaskDetailBinding
import esei.uvigo.taskmanager.viewmodel.TaskViewModel

class TaskDetailFragment : Fragment() {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()

    private val args: TaskDetailFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.tasks.observe(viewLifecycleOwner) { taskList ->
            val currentTask = taskList.find { it.id == args.selectedTask.id }

            if (currentTask == null) {
                findNavController().popBackStack()
            } else {
                binding.task = currentTask
                requireActivity().title = currentTask.title
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.task_detail_menu, menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_edit_task -> {
                val action = TaskDetailFragmentDirections.actionTaskDetailFragmentToTaskFormFragment(args.selectedTask.id)
                findNavController().navigate(action)
                true
            }
            R.id.action_delete_task -> {
                args.selectedTask.id?.let {
                    viewModel.deleteTask(it)
                }
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}