package esei.uvigo.taskmanager.ui.taskform

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.datepicker.MaterialDatePicker
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.databinding.FragmentTaskFormBinding
import esei.uvigo.taskmanager.model.Category
import esei.uvigo.taskmanager.model.Task
import esei.uvigo.taskmanager.viewmodel.TaskViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class TaskFormFragment : Fragment() {

    private var _binding: FragmentTaskFormBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TaskViewModel by activityViewModels()
    private lateinit var currentTask: Task

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTaskFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // CORRECCIÓN: Añadimos 'description' y aseguramos compatibilidad con el modelo
        currentTask = Task(
            title = "",
            description = "", // Inicializamos la descripción vacía para evitar el error
            category = Category.PERSONAL,
            dueDate = LocalDate.now(),
            isDone = false
        )

        binding.task = currentTask
        binding.lifecycleOwner = viewLifecycleOwner

        setupCategoryDropdown()
        setupDatePicker()
        setupSaveButton()
    }

    private fun setupCategoryDropdown() {
        val categories = Category.values().map { it.name }
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, categories)

        (binding.spinnerCategory as? AutoCompleteTextView)?.apply {
            setAdapter(adapter)
            // CORRECCIÓN: Usamos '?.' y un valor por defecto porque category puede ser null
            setText(currentTask.category?.name ?: "", false)

            setOnItemClickListener { _, _, position, _ ->
                currentTask.category = Category.values()[position]
            }
        }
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

                currentTask.dueDate = date
                binding.editTextDate.setText(date.toString())
            }

            datePicker.show(parentFragmentManager, "DATE_PICKER")
        }
    }

    private fun setupSaveButton() {
        binding.buttonSave.setOnClickListener {
            if (currentTask.title.isBlank()) {
                binding.layoutTitle.error = getString(R.string.error_required)
            } else {
                binding.layoutTitle.error = null
                viewModel.addTask(currentTask)
                Toast.makeText(context, "Task saved", Toast.LENGTH_SHORT).show()
                findNavController().popBackStack()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}