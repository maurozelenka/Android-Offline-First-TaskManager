package esei.uvigo.taskmanager.ui.tasklist

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import esei.uvigo.taskmanager.databinding.ItemHeaderBinding 
import esei.uvigo.taskmanager.databinding.ItemTaskBinding
import esei.uvigo.taskmanager.model.Task

// Constantes para identificar el tipo de vista
private const val ITEM_VIEW_TYPE_HEADER = 0
private const val ITEM_VIEW_TYPE_ITEM = 1

class TaskAdapter(
    private val onTaskClicked: (Task) -> Unit
) : ListAdapter<TaskListItem, RecyclerView.ViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == ITEM_VIEW_TYPE_HEADER) {
            // Inflar layout de cabecera
            val binding = ItemHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            HeaderViewHolder(binding)
        } else {
            // Inflar layout de tarea normal
            val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            TaskViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)

        when (holder) {
            is HeaderViewHolder -> {
                val headerItem = item as TaskListItem.Header
                holder.bind(headerItem)
            }
            is TaskViewHolder -> {
                val taskItem = item as TaskListItem.TaskItem
                holder.bind(taskItem.task, onTaskClicked)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is TaskListItem.Header -> ITEM_VIEW_TYPE_HEADER
            is TaskListItem.TaskItem -> ITEM_VIEW_TYPE_ITEM
        }
    }

    // --- ViewHolders ---

    class HeaderViewHolder(private val binding: ItemHeaderBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(header: TaskListItem.Header) {
            binding.textViewHeader.text = header.category.name
        }
    }

    class TaskViewHolder(private val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(task: Task, clickListener: (Task) -> Unit) {
            binding.task = task
            binding.executePendingBindings()
            binding.root.setOnClickListener { clickListener(task) }
        }
    }
}

class TaskDiffCallback : DiffUtil.ItemCallback<TaskListItem>() {
    override fun areItemsTheSame(oldItem: TaskListItem, newItem: TaskListItem): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: TaskListItem, newItem: TaskListItem): Boolean {
        return oldItem == newItem
    }
}