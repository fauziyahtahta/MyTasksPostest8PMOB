package com.fauziyah.postest8pmobile

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.fauziyah.postest8pmobile.databinding.ItemTaskBinding

class TaskAdapter(
    private val taskList: ArrayList<Task>,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onCheck: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = taskList[position]
        with(holder.binding) {
            tvTitle.text = task.title
            tvDesc.text = task.description
            tvDate.text = task.date

            cbTask.setOnCheckedChangeListener(null)
            cbTask.isChecked = task.isCompleted

            if (task.isCompleted) {
                tvTitle.paintFlags = tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
            } else {
                tvTitle.paintFlags = tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
            }

            cbTask.setOnCheckedChangeListener { _, isChecked ->
                task.isCompleted = isChecked
                onCheck(task)
            }

            btnDelete.setOnClickListener { onDelete(task) }

            root.setOnClickListener { onEdit(task) }
        }
    }

    override fun getItemCount() = taskList.size
}