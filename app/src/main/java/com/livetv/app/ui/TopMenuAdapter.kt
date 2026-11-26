package com.livetv.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.livetv.app.R

class TopMenuAdapter(
    private val tabs: List<String>,
    private val onTabSelected: (Int) -> Unit
) : RecyclerView.Adapter<TopMenuAdapter.TabViewHolder>() {

    private var selectedIndex = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TabViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_top_menu, parent, false)
        return TabViewHolder(view)
    }

    override fun onBindViewHolder(holder: TabViewHolder, position: Int) {
        holder.bind(tabs[position], position == selectedIndex)
        holder.itemView.setOnClickListener {
            val prev = selectedIndex
            selectedIndex = holder.adapterPosition
            notifyItemChanged(prev)
            notifyItemChanged(selectedIndex)
            onTabSelected(selectedIndex)
        }
        holder.itemView.setOnFocusChangeListener { _, hasFocus ->
            holder.itemView.isActivated = hasFocus
        }
    }

    override fun getItemCount() = tabs.size

    class TabViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTab: TextView = itemView.findViewById(R.id.tv_tab_name)
        private val viewUnderline: View = itemView.findViewById(R.id.view_underline)

        fun bind(name: String, isSelected: Boolean) {
            tvTab.text = name
            itemView.isSelected = isSelected
            viewUnderline.visibility = if (isSelected) View.VISIBLE else View.INVISIBLE
        }
    }
}
