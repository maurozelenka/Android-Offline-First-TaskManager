package esei.uvigo.taskmanager.ui.taskform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.databinding.FragmentTaskFormBinding
import esei.uvigo.taskmanager.model.Category
import esei.uvigo.taskmanager.model.Task
import java.time.LocalDate
import java.time.format.DateTimeParseException
import androidx.fragment.app.activityViewModels
import esei.uvigo.taskmanager.viewmodel.TaskViewModel

class TaskFormFragment : Fragment() {
    private var _binding: FragmentTaskFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private lateinit var task: Task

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

        val taskId = args.taskId
        if (taskId == -1) {
            task = Task(
                id = 0,
                title = "",
                description = "",
                dueDate = LocalDate.now(),
                category = null,
                isDone = false
            )
        } else {
            task = TaskRepository.getTaskById(taskId)!!.copy()
        }

        binding.task = task
        setupCategoryDropdown()
        setupSaveButton()
        setupToolbarTitle()
    }

    private fun setupToolbarTitle() {
        val titleId = if (args.taskId == -1) R.string.title_task_form else R.string.title_task_edit
        requireActivity().title = getString(titleId)
    }

    private fun setupCategoryDropdown() {
        val categories = Category.values().map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)
        binding.autoCompleteCategory.setAdapter(adapter)

        binding.autoCompleteCategory.setText(task.category?.name ?: "", false)

        binding.autoCompleteCategory.setOnItemClickListener { parent, _, position, _ ->
            val selectedCategoryName = parent.getItemAtPosition(position) as String
            task.category = Category.valueOf(selectedCategoryName)
        }
    }

    private fun setupSaveButton() {
        binding.buttonSave.setOnClickListener {

            var esFormularioValido = true

            if (task.title.isBlank()) {
                binding.textInputLayoutTitle.error = "El título no puede estar vacío"
                esFormularioValido = false
            } else {
                binding.textInputLayoutTitle.error = null
            }

            try {
                val selectedCategory = Category.valueOf(binding.autoCompleteCategory.text.toString())
                task.category = selectedCategory
                binding.textInputLayoutCategory.error = null
            } catch (e: IllegalArgumentException) {
                task.category = null
                binding.textInputLayoutCategory.error = "Debes seleccionar una categoría"
                esFormularioValido = false
            }

            try {
                task.dueDate = LocalDate.parse(binding.editTextDueDate.text.toString())
                binding.textInputLayoutDueDate.error = null
            } catch (e: DateTimeParseException) {
                binding.textInputLayoutDueDate.error = "Formato inválido (YYYY-MM-DD)"
                esFormularioValido = false // Marcamos que algo ha fallado
            }

            if (esFormularioValido) {
                TaskRepository.saveTask(task)

                findNavController().previousBackStackEntry?.savedStateHandle?.set("taskUpdated", true)
                findNavController().popBackStack()
            }
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}