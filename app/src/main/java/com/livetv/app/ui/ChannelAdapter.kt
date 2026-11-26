package com.livetv.app.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.livetv.app.R
import com.livetv.app.model.Channel

class ChannelAdapter(
    private val onChannelClick: (Channel) -> Unit
) : ListAdapter<Channel, ChannelAdapter.ChannelViewHolder>(ChannelDiffCallback()) {

    private var selectedPosition = -1

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChannelViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_channel, parent, false)
        return ChannelViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChannelViewHolder, position: Int) {
        holder.bind(getItem(position), position == selectedPosition)
        holder.itemView.setOnClickListener {
            val prev = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(prev)
            notifyItemChanged(selectedPosition)
            onChannelClick(getItem(holder.adapterPosition))
        }
        holder.itemView.setOnFocusChangeListener { _, hasFocus ->
            holder.setFocused(hasFocus)
        }
    }

    class ChannelViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivLogo: ImageView = itemView.findViewById(R.id.iv_channel_logo)
        private val tvName: TextView = itemView.findViewById(R.id.tv_channel_name)
        private val cardView = itemView.findViewById<View>(R.id.card_channel)

        fun bind(channel: Channel, isSelected: Boolean) {
            tvName.text = channel.name
            if (channel.logo.isNotEmpty()) {
                Glide.with(itemView.context)
                    .load(channel.logo)
                    .placeholder(R.drawable.ic_channel_placeholder)
                    .error(R.drawable.ic_channel_placeholder)
                    .into(ivLogo)
            } else {
                ivLogo.setImageResource(R.drawable.ic_channel_placeholder)
            }
            cardView.isSelected = isSelected
            itemView.isSelected = isSelected
        }

        fun setFocused(hasFocus: Boolean) {
            val scale = if (hasFocus) 1.08f else 1.0f
            itemView.animate().scaleX(scale).scaleY(scale).setDuration(150).start()
            cardView.isActivated = hasFocus
        }
    }

    class ChannelDiffCallback : DiffUtil.ItemCallback<Channel>() {
        override fun areItemsTheSame(oldItem: Channel, newItem: Channel) = oldItem.id == newItem.id && oldItem.url == newItem.url
        override fun areContentsTheSame(oldItem: Channel, newItem: Channel) = oldItem == newItem
    }
}
