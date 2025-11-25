package com.example.taskscheduler.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import androidx.recyclerview.widget.RecyclerView
import com.example.taskscheduler.R
import com.example.taskscheduler.model.Category

class CategoryAdapter(
    private var categories: List<Category> = emptyList(),
    private val onCategoryClick: (Category) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.ViewHolder>() {

    fun updateCategories(newCategories: List<Category>) {
        categories = newCategories
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(categories[position], onCategoryClick)
    }

    override fun getItemCount() = categories.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val projectTitle: TextView = itemView.findViewById(R.id.categoryItemTitle)
        private val netTask: TextView = itemView.findViewById(R.id.categoryItemNetTask)
        private val completed: TextView = itemView.findViewById(R.id.categoryItemCompleted)
        private val dateText: TextView = itemView.findViewById(R.id.categoryItemDate)

        private val categoryColor: MaterialCardView = itemView.findViewById(R.id.categoryColor)
        fun bind(category: Category, onCategoryClick: (Category) -> Unit) {
            projectTitle.text = category.name
            netTask.text = "${category.totalTasks - category.completedTasks} net task"
            completed.text = "${category.completedTasks} Completed"
            dateText.text = category.latestDate
            val colorRes = when(category.name){
                "Life"->R.color.category_life
                "Work"->R.color.category_work
                "Study"->R.color.category_study
                else -> R.color.text_hint
            }

            categoryColor.setCardBackgroundColor(ContextCompat.getColor(itemView.context, colorRes))

            itemView.setOnClickListener { onCategoryClick(category) }
        }
    }
}