package esei.uvigo.taskmanager.ui.taskdetail

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.databinding.FragmentTaskDetailBinding
import esei.uvigo.taskmanager.viewmodel.TaskViewModel

class TaskDetailFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private val args: TaskDetailFragmentArgs by navArgs()

    // CONFIGURACIÓN AVANZADA DEL BOTTOM SHEET
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener { dialogInterface ->
            val bottomSheetDialog = dialogInterface as BottomSheetDialog
            val bottomSheet = bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)

            bottomSheet?.let { sheet ->
                // 1. Permitimos que el layout pueda crecer hasta el tope de la pantalla
                val layoutParams = sheet.layoutParams
                layoutParams.height = WindowManager.LayoutParams.MATCH_PARENT
                sheet.layoutParams = layoutParams

                val behavior = BottomSheetBehavior.from(sheet)

                // 2. Configuración clave: NO ajustarse al contenido, sino usar ratios
                behavior.isFitToContents = false

                // 3. Definimos que arranque ocupando el 60% de la pantalla (puedes cambiar 0.6f a 0.5f para la mitad)
                behavior.halfExpandedRatio = 0.6f
                behavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED

                // 4. Permitir cerrar arrastrando hacia abajo y saltar el estado "colapsado" (minúsculo)
                behavior.isHideable = true
                behavior.skipCollapsed = true
            }
        }
        return dialog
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