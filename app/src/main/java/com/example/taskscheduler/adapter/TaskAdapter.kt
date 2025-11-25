package com.example.taskscheduler.adapter
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.taskscheduler.R
import com.example.taskscheduler.model.Task
import com.google.android.material.checkbox.MaterialCheckBox

class TaskAdapter(
    private var tasks: List<Task> = emptyList(),
    private val onTaskStatusChanged: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.ViewHolder>() {

    fun updateTasks(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(tasks[position], onTaskStatusChanged)
    }

    override fun getItemCount() = tasks.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val taskCheck: MaterialCheckBox = itemView.findViewById(R.id.taskCheck)
        private val taskTitle: TextView = itemView.findViewById(R.id.taskItemTitle)
        private val dateText: TextView = itemView.findViewById(R.id.taskItemDate) // add this in your layout
        private val timeText: TextView = itemView.findViewById(R.id.taskItemClock)  // add this in your layout

        fun bind(task: Task, onTaskStatusChanged: (Task) -> Unit) {

            taskTitle.text = task.name
            dateText.text = task.date
            timeText.text = task.time
            taskCheck.isChecked = task.isCompleted

            taskCheck.setOnCheckedChangeListener { _, isChecked ->
                if (task.isCompleted != isChecked) {
                    val updatedTask = task.copy(isCompleted = isChecked)
                    onTaskStatusChanged(updatedTask)
                }
            }
        }
    }
}

