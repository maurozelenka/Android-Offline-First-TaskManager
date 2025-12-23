package esei.uvigo.taskmanager.ui.taskdetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.databinding.FragmentTaskDetailBinding
import esei.uvigo.taskmanager.viewmodel.TaskViewModel

class TaskDetailFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private val args: TaskDetailFragmentArgs by navArgs()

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
                dismiss()
            } else {
                binding.task = currentTask
            }
        }
        setupToolbar()
    }

    private fun setupToolbar() {
        binding.toolbarDetail.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit_task -> {
                    val taskId = args.selectedTask.id ?: -1
                    val action = TaskDetailFragmentDirections.actionTaskDetailFragmentToTaskFormFragment(taskId)
                    findNavController().navigate(action)
                    dismiss()
                    true
                }
                R.id.action_delete_task -> {
                    viewModel.deleteTask(args.selectedTask)
                    dismiss()
                    true
                }
                else -> false
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}