package esei.uvigo.taskmanager.ui.taskdetail

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.navArgs
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.datepicker.MaterialDatePicker
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.databinding.FragmentTaskDetailBinding
import esei.uvigo.taskmanager.model.Category
import esei.uvigo.taskmanager.model.Task
import esei.uvigo.taskmanager.viewmodel.TaskViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class TaskDetailFragment : BottomSheetDialogFragment() {

    private var _binding: FragmentTaskDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private val args: TaskDetailFragmentArgs by navArgs()

    private var currentTask: Task? = null
    private var isEditing = false

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.setOnShowListener { dialogInterface ->
            val bottomSheetDialog = dialogInterface as BottomSheetDialog
            val bottomSheet = bottomSheetDialog.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)

            bottomSheet?.let { sheet ->
                val layoutParams = sheet.layoutParams
                layoutParams.height = WindowManager.LayoutParams.MATCH_PARENT
                sheet.layoutParams = layoutParams

                val behavior = BottomSheetBehavior.from(sheet)
                behavior.isFitToContents = false
                behavior.halfExpandedRatio = 0.6f
                behavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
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
            val foundTask = taskList.find { it.id == args.selectedTask.id }
            if (foundTask == null) {
                dismiss()
            } else {
                currentTask = foundTask
                if (!isEditing) {
                    binding.task = foundTask
                }
            }
        }

        setupToolbar()
        setupCategoryDropdown()
        setupDatePicker()
    }

    private fun setupToolbar() {
        binding.toolbarDetail.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.action_edit_task -> {
                    enterEditMode()
                    true
                }
                R.id.action_save_task -> {
                    saveTask()
                    true
                }
                R.id.action_delete_task -> {
                    currentTask?.let { viewModel.deleteTask(it) }
                    dismiss()
                    true
                }
                else -> false
            }
        }
    }

    private fun enterEditMode() {
        val task = currentTask ?: return
        isEditing = true

        binding.viewModeGroup.visibility = View.GONE
        binding.headerContainer.visibility = View.GONE // CORREGIDO: header_container -> headerContainer
        binding.editModeGroup.visibility = View.VISIBLE

        val menu = binding.toolbarDetail.menu
        menu.findItem(R.id.action_edit_task).isVisible = false
        menu.findItem(R.id.action_save_task).isVisible = true

        binding.editTextTitle.setText(task.title)
        binding.editTextDescription.setText(task.description)
        binding.editTextDate.setText(task.dueDate.toString())
        binding.checkBoxDone.isChecked = task.isDone
        (binding.spinnerCategory as? AutoCompleteTextView)?.setText(task.category?.name ?: "", false)
    }

    private fun saveTask() {
        val task = currentTask ?: return

        val newTitle = binding.editTextTitle.text.toString()
        if (newTitle.isBlank()) {
            binding.layoutTitle.error = getString(R.string.error_required)
            return
        }

        val newDescription = binding.editTextDescription.text.toString()
        val isDone = binding.checkBoxDone.isChecked
        val dateString = binding.editTextDate.text.toString()
        val dueDate = try { LocalDate.parse(dateString) } catch (e: Exception) { LocalDate.now() }

        val categoryName = binding.spinnerCategory.text.toString()
        val category = try { Category.valueOf(categoryName) } catch (e: Exception) { Category.PERSONAL }

        val updatedTask = task.copy(
            title = newTitle,
            description = newDescription,
            dueDate = dueDate,
            category = category,
            isDone = isDone
        )

        viewModel.updateTask(updatedTask)
        isEditing = false

        com.google.android.material.snackbar.Snackbar.make(
            requireActivity().findViewById(android.R.id.content),
            getString(R.string.msg_task_saved),
            com.google.android.material.snackbar.Snackbar.LENGTH_SHORT
        ).show()

        dismiss()
    }

    private fun setupCategoryDropdown() {
        val categories = Category.values().map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        (binding.spinnerCategory as? AutoCompleteTextView)?.setAdapter(adapter)
    }

    private fun setupDatePicker() {
        binding.editTextDate.setOnClickListener {
            val datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText(getString(R.string.label_due_date))
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build()

            datePicker.addOnPositiveButtonClickListener { selection ->
                val date = Instant.ofEpochMilli(selection)
                    .atZone(ZoneId.of("UTC"))
                    .toLocalDate()
                binding.editTextDate.setText(date.toString())
            }

            datePicker.show(parentFragmentManager, "DATE_PICKER")
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}