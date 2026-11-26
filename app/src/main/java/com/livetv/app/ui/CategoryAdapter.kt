package com.livetv.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.livetv.app.R
import com.livetv.app.model.Category

class CategoryAdapter(
    private val onCategoryClick: (Category) -> Unit
) : ListAdapter<Category, CategoryAdapter.CategoryViewHolder>(CategoryDiffCallback()) {

    private var selectedPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        holder.bind(getItem(position), position == selectedPosition)
        holder.itemView.setOnClickListener {
            val prev = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(prev)
            notifyItemChanged(selectedPosition)
            onCategoryClick(getItem(holder.adapterPosition))
        }
        holder.itemView.setOnFocusChangeListener { _, hasFocus ->
            holder.setFocused(hasFocus)
        }
    }

    class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvName: TextView = itemView.findViewById(R.id.tv_category_name)
        private val tvCount: TextView = itemView.findViewById(R.id.tv_category_count)
        private val viewIndicator: View = itemView.findViewById(R.id.view_indicator)

        fun bind(category: Category, isSelected: Boolean) {
            tvName.text = category.name
            tvCount.text = if (category.channels.isNotEmpty()) category.channels.size.toString() else ""
            itemView.isSelected = isSelected
            viewIndicator.visibility = if (isSelected) View.VISIBLE else View.INVISIBLE
        }

        fun setFocused(hasFocus: Boolean) {
            itemView.isActivated = hasFocus
        }
    }

    class CategoryDiffCallback : DiffUtil.ItemCallback<Category>() {
        override fun areItemsTheSame(oldItem: Category, newItem: Category) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Category, newItem: Category) = oldItem == newItem
    }
}
