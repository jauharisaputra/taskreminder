package com.example.taskreminder.ui.dashboard

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.taskreminder.R
import com.example.taskreminder.data.local.db.TaskEntity
import com.example.taskreminder.databinding.ItemTaskBinding

class TaskAdapter(
    private val onItemCheckedChange: (TaskEntity, Boolean) -> Unit,
    private val onEditClick: (TaskEntity) -> Unit,       // TAMBAHAN BARU UNTUK EDIT
    private val onDeleteClick: (TaskEntity) -> Unit      // TAMBAHAN BARU UNTUK HAPUS
) : ListAdapter<TaskEntity, TaskAdapter.TaskViewHolder>(TaskDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TaskViewHolder(private val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(task: TaskEntity) {
            binding.tvTaskTitle.text = task.title
            binding.tvTaskDesc.text = task.description
            binding.tvTaskDueDate.text = task.dueDate
            binding.tvPriorityBadge.text = task.priority

            // Priority badge styling
            when (task.priority.lowercase()) {
                "tinggi", "high" -> {
                    binding.tvPriorityBadge.setTextColor(ContextCompat.getColor(itemView.context, R.color.accent_rose))
                }
                "sedang", "medium" -> {
                    binding.tvPriorityBadge.setTextColor(ContextCompat.getColor(itemView.context, R.color.accent_amber))
                }
                else -> {
                    binding.tvPriorityBadge.setTextColor(ContextCompat.getColor(itemView.context, R.color.accent_emerald))
                }
            }

            // Completed state styling (strike-through text)
            binding.cbTaskCompleted.setOnCheckedChangeListener(null)
            binding.cbTaskCompleted.isChecked = task.isCompleted

            if (task.isCompleted) {
                binding.tvTaskTitle.paintFlags = binding.tvTaskTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                binding.root.alpha = 0.6f
            } else {
                binding.tvTaskTitle.paintFlags = binding.tvTaskTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                binding.root.alpha = 1.0f
            }

            binding.cbTaskCompleted.setOnCheckedChangeListener { _, isChecked ->
                onItemCheckedChange(task, isChecked)
            }

            // ==========================================
            // TAMBAHAN KODE UNTUK FITUR EDIT DAN HAPUS
            // ==========================================
            
            // Aksi Klik Sekali (Edit)
            binding.root.setOnClickListener { 
                onEditClick(task) 
            }
            
            // Aksi Tahan Lama (Hapus)
            binding.root.setOnLongClickListener {
                onDeleteClick(task)
                true // Kembalikan true agar klik tidak merambat ke fungsi lain
            }
        }
    }

    class TaskDiffCallback : DiffUtil.ItemCallback<TaskEntity>() {
        override fun areItemsTheSame(oldItem: TaskEntity, newItem: TaskEntity): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: TaskEntity, newItem: TaskEntity): Boolean {
            return oldItem == newItem
        }
    }
}