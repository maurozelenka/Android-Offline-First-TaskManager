package esei.uvigo.taskmanager.ui.tasklist

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.*
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import esei.uvigo.taskmanager.R
import esei.uvigo.taskmanager.databinding.FragmentTaskListBinding
import esei.uvigo.taskmanager.viewmodel.TaskViewModel
import java.util.*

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
        setupSwipeGestures()

        viewModel.taskListItems.observe(viewLifecycleOwner) { taskListItems ->
            taskAdapter.submitList(taskListItems)
        }

        viewModel.loadTasks()
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter { task ->
            val action = TaskListFragmentDirections.actionTaskListFragmentToTaskDetailFragment(task)
            findNavController().navigate(action)
        }

        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewTasks.adapter = taskAdapter
    }

    private fun setupSwipeGestures() {
        val itemTouchHelperCallback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            // 1. Esto controla qué elementos aceptan recibir al que estás arrastrando
            override fun canDropOver(
                recyclerView: RecyclerView,
                current: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val fromPosition = current.bindingAdapterPosition
                val toPosition = target.bindingAdapterPosition

                // Accedemos a la lista de forma segura
                val list = taskAdapter.currentList
                val fromItem = list.getOrNull(fromPosition)
                val toItem = list.getOrNull(toPosition)

                // LÓGICA DE RESTRICCIÓN:
                // Solo permitimos "aterrizar" si el destino es también una tarea y de la MISMA categoría.
                // Si devuelves 'false', el ítem rebotará visualmente y no empujará a los de otras categorías.
                return if (fromItem is TaskListItem.TaskItem && toItem is TaskListItem.TaskItem) {
                    fromItem.task.category == toItem.task.category
                } else {
                    false
                }
            }

            override fun getMovementFlags(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder
            ): Int {
                val position = viewHolder.bindingAdapterPosition
                if (position == RecyclerView.NO_POSITION) return 0

                // Usamos el método getItem nuevo del adaptador
                val item = taskAdapter.currentList.getOrNull(position)

                return when {
                    item is TaskListItem.Header -> 0
                    item is TaskListItem.TaskItem -> {
                        val dragFlags = ItemTouchHelper.UP or ItemTouchHelper.DOWN
                        val swipeFlags = if (item.task.isDone) ItemTouchHelper.LEFT else ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
                        makeMovementFlags(dragFlags, swipeFlags)
                    }
                    else -> 0
                }
            }

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val fromPosition = viewHolder.bindingAdapterPosition
                val toPosition = target.bindingAdapterPosition

                // Como 'canDropOver' ya filtra la mayoría de casos inválidos, aquí confirmamos y movemos
                // (Es una doble seguridad, pero canDropOver hace el trabajo visual pesado)
                val fromItem = taskAdapter.currentList.getOrNull(fromPosition)
                val toItem = taskAdapter.currentList.getOrNull(toPosition)

                if (fromItem is TaskListItem.TaskItem && toItem is TaskListItem.TaskItem) {
                    if (fromItem.task.category == toItem.task.category) {
                        taskAdapter.moveItem(fromPosition, toPosition)
                        return true
                    }
                }
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                val item = taskAdapter.currentList.getOrNull(position)

                if (item is TaskListItem.TaskItem) {
                    item.task.id?.let { id ->
                        when (direction) {
                            ItemTouchHelper.LEFT -> viewModel.deleteTask(id)
                            ItemTouchHelper.RIGHT -> viewModel.markTaskDone(id)
                        }
                    }
                }
            }

            override fun onChildDraw(
                c: Canvas,
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                dX: Float,
                dY: Float,
                actionState: Int,
                isCurrentlyActive: Boolean
            ) {
                val itemView = viewHolder.itemView
                val icon: Drawable?
                val background: ColorDrawable

                if (actionState == ItemTouchHelper.ACTION_STATE_SWIPE) {
                    if (dX > 0) {
                        background = ColorDrawable(Color.parseColor("#388E3C"))
                        icon = ContextCompat.getDrawable(requireContext(), android.R.drawable.checkbox_on_background)
                    } else {
                        background = ColorDrawable(Color.parseColor("#B3261E"))
                        icon = ContextCompat.getDrawable(requireContext(), android.R.drawable.ic_menu_delete)
                    }

                    if (dX > 0) {
                        background.setBounds(itemView.left, itemView.top, itemView.left + dX.toInt(), itemView.bottom)
                    } else if (dX < 0) {
                        background.setBounds(itemView.right + dX.toInt(), itemView.top, itemView.right, itemView.bottom)
                    } else {
                        background.setBounds(0, 0, 0, 0)
                    }
                    background.draw(c)

                    icon?.let {
                        val iconMargin = (itemView.height - it.intrinsicHeight) / 2
                        val iconTop = itemView.top + (itemView.height - it.intrinsicHeight) / 2
                        val iconBottom = iconTop + it.intrinsicHeight

                        if (dX > 0) {
                            val iconLeft = itemView.left + iconMargin
                            val iconRight = itemView.left + iconMargin + it.intrinsicWidth
                            it.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                        } else if (dX < 0) {
                            val iconRight = itemView.right - iconMargin
                            val iconLeft = itemView.right - iconMargin - it.intrinsicWidth
                            it.setBounds(iconLeft, iconTop, iconRight, iconBottom)
                        }
                        if (dX != 0f) it.draw(c)
                    }
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive)
            }
        }

        val itemTouchHelper = ItemTouchHelper(itemTouchHelperCallback)
        itemTouchHelper.attachToRecyclerView(binding.recyclerViewTasks)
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