package esei.uvigo.taskmanager.ui.taskform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.databinding.FragmentTaskFormBinding
import esei.uvigo.taskmanager.model.Category
import esei.uvigo.taskmanager.model.Task
import esei.uvigo.taskmanager.viewmodel.TaskViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeParseException

class TaskFormFragment : Fragment() {
    private var _binding: FragmentTaskFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()

    private var task: Task? = null

    private val args: TaskFormFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            val taskId = args.taskId

            if (taskId == null) {
                task = Task(
                    id = null,
                    title = "",
                    description = "",
                    dueDate = LocalDate.now(),
                    category = null,
                    isDone = false
                )
            } else {
                task = viewModel.getTaskById(taskId)?.copy()
            }

            if (task != null) {
                binding.task = task
                setupCategoryDropdown()
                setupToolbarTitle()
            }
        }

        setupSaveButton()
    }

    private fun setupToolbarTitle() {
        val titleId = if (args.taskId == null) R.string.title_task_form else R.string.title_task_edit
        requireActivity().title = getString(titleId)
    }

    private fun setupCategoryDropdown() {
        val categories = Category.values().map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        binding.autoCompleteCategory.setAdapter(adapter)

        binding.autoCompleteCategory.setText(task?.category?.name ?: "", false)

        binding.autoCompleteCategory.setOnItemClickListener { parent, _, position, _ ->
            val selectedCategoryName = parent.getItemAtPosition(position) as String
            task?.category = Category.valueOf(selectedCategoryName)
        }
    }

    private fun setupSaveButton() {
        binding.buttonSave.setOnClickListener {
            val currentTask = task ?: return@setOnClickListener

            var esFormularioValido = true

            currentTask.title = binding.editTextTitle.text.toString()
            currentTask.description = binding.editTextDescription.text.toString()
            currentTask.isDone = binding.checkBoxIsDone.isChecked

            if (currentTask.title.isBlank()) {
                binding.textInputLayoutTitle.error = "El título no puede estar vacío"
                esFormularioValido = false
            } else {
                binding.textInputLayoutTitle.error = null
            }

            try {
                val selectedCategory = Category.valueOf(binding.autoCompleteCategory.text.toString())
                currentTask.category = selectedCategory
                binding.textInputLayoutCategory.error = null
            } catch (e: IllegalArgumentException) {
                currentTask.category = null
                binding.textInputLayoutCategory.error = "Debes seleccionar una categoría"
                esFormularioValido = false
            }

            try {
                currentTask.dueDate = LocalDate.parse(binding.editTextDueDate.text.toString())
                binding.textInputLayoutDueDate.error = null
            } catch (e: DateTimeParseException) {
                binding.textInputLayoutDueDate.error = "Formato inválido (YYYY-MM-DD)"
                esFormularioValido = false
            }

            if (esFormularioValido) {
                if (currentTask.id == null) {
                    viewModel.addTask(currentTask)
                } else {
                    viewModel.updateTask(currentTask)
                }

                findNavController().popBackStack()
            }
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}