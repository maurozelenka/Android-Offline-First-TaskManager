package esei.uvigo.taskmanager.ui.tasklist

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.AnimationSet
import android.view.animation.TranslateAnimation
import androidx.recyclerview.widget.RecyclerView
import esei.uvigo.taskmanager.databinding.ItemHeaderBinding
import esei.uvigo.taskmanager.databinding.ItemTaskBinding
import esei.uvigo.taskmanager.model.Task
import java.util.Collections

private const val ITEM_VIEW_TYPE_HEADER = 0
private const val ITEM_VIEW_TYPE_ITEM = 1

class TaskAdapter(
    private val onTaskClicked: (Task) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var currentList: MutableList<TaskListItem> = mutableListOf()
        private set

    private var lastPosition = -1

    fun submitList(list: List<TaskListItem>) {
        currentList = list.toMutableList()
        notifyDataSetChanged()
    }

    fun moveItem(fromPosition: Int, toPosition: Int) {
        if (fromPosition < currentList.size && toPosition < currentList.size) {
            Collections.swap(currentList, fromPosition, toPosition)
            notifyItemMoved(fromPosition, toPosition)
        }
    }

    fun getItem(position: Int): TaskListItem = currentList[position]

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == ITEM_VIEW_TYPE_HEADER) {
            val binding = ItemHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            HeaderViewHolder(binding)
        } else {
            val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            TaskViewHolder(binding)
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)

        setAnimation(holder.itemView, position)

        when (holder) {
            is HeaderViewHolder -> holder.bind(item as TaskListItem.Header)
            is TaskViewHolder -> holder.bind((item as TaskListItem.TaskItem).task, onTaskClicked)
        }
    }

    private fun setAnimation(viewToAnimate: View, position: Int) {
        if (position > lastPosition) {
            val animSet = AnimationSet(true)

            val translate = TranslateAnimation(
                Animation.RELATIVE_TO_SELF, 0.0f,
                Animation.RELATIVE_TO_SELF, 0.0f,
                Animation.RELATIVE_TO_SELF, 0.5f,
                Animation.RELATIVE_TO_SELF, 0.0f
            )
            translate.duration = 400

            val alpha = AlphaAnimation(0.0f, 1.0f)
            alpha.duration = 400

            animSet.addAnimation(translate)
            animSet.addAnimation(alpha)

            viewToAnimate.startAnimation(animSet)
            lastPosition = position
        }
    }

    override fun getItemCount(): Int = currentList.size

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is TaskListItem.Header -> ITEM_VIEW_TYPE_HEADER
            is TaskListItem.TaskItem -> ITEM_VIEW_TYPE_ITEM
        }
    }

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