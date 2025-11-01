package esei.uvigo.taskmanager.ui.taskdetail

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.databinding.FragmentTaskDetailBinding
import androidx.fragment.app.activityViewModels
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

        var selectedTask = args.selectedTask
        binding.task = selectedTask
        requireActivity().title = selectedTask.title

        findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<Boolean>("taskUpdated")
            ?.observe(viewLifecycleOwner) { taskUpdated ->
                if (taskUpdated) {
                    selectedTask = TaskRepository.getTaskById(args.selectedTask.id)!!

                    binding.task = selectedTask
                    requireActivity().title = selectedTask.title

                    findNavController().currentBackStackEntry?.savedStateHandle?.set("taskUpdated", false)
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
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}