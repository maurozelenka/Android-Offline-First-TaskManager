package esei.uvigo.taskmanager.ui.taskdetail

import android.os.Bundle
import android.view.*
import androidx.core.view.MenuHost
import androidx.core.view.MenuProvider
import androidx.lifecycle.Lifecycle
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupMenu() // NUEVO: Configuración del menú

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

    // CORRECCIÓN: Implementación moderna del menú
    private fun setupMenu() {
        val menuHost: MenuHost = requireActivity()
        menuHost.addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.task_detail_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_edit_task -> {
                        val taskId = args.selectedTask.id ?: -1
                        val action = TaskDetailFragmentDirections.actionTaskDetailFragmentToTaskFormFragment(taskId)
                        findNavController().navigate(action)
                        true
                    }
                    R.id.action_delete_task -> {
                        viewModel.deleteTask(args.selectedTask)
                        findNavController().popBackStack()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}