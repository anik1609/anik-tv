package com.mytv.livetv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mytv.livetv.R
import com.mytv.livetv.data.Channel
import com.mytv.livetv.util.LogoLoader

/**
 * Adapter for the Home Grid. Renders category headers (full-width, non-focusable)
 * and focusable channel tiles with logo + initials fallback + name.
 */
class ChannelAdapter(
    private val items: List<GridItem>,
    private val onClick: (Channel) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_HEADER = 0
        private const val TYPE_CHANNEL = 1
    }

    override fun getItemViewType(position: Int): Int =
        when (items[position]) {
            is GridItem.Header -> TYPE_HEADER
            is GridItem.ChannelTile -> TYPE_CHANNEL
        }

    fun isHeader(position: Int): Boolean = items[position] is GridItem.Header

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderVH(inflater.inflate(R.layout.item_category_header, parent, false))
        } else {
            ChannelVH(inflater.inflate(R.layout.item_channel, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is GridItem.Header -> (holder as HeaderVH).bind(item)
            is GridItem.ChannelTile -> (holder as ChannelVH).bind(item)
        }
    }

    override fun getItemCount(): Int = items.size

    class HeaderVH(view: View) : RecyclerView.ViewHolder(view) {
        private val title: TextView = view.findViewById(R.id.headerTitle)
        fun bind(item: GridItem.Header) { title.text = item.title }
    }

    inner class ChannelVH(view: View) : RecyclerView.ViewHolder(view) {
        private val logo: ImageView = view.findViewById(R.id.channelLogo)
        private val initials: TextView = view.findViewById(R.id.channelInitials)
        private val name: TextView = view.findViewById(R.id.channelName)

        init {
            // Scale-up + elevation when focused so the user always sees where they are.
            itemView.setOnFocusChangeListener { v, hasFocus ->
                val scale = if (hasFocus) 1.14f else 1.0f
                v.animate().scaleX(scale).scaleY(scale).setDuration(140).start()
                v.elevation = if (hasFocus) 16f else 0f
                v.isSelected = hasFocus
            }
            itemView.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) {
                    val item = items[pos]
                    if (item is GridItem.ChannelTile) onClick(item.channel)
                }
            }
        }

        fun bind(item: GridItem.ChannelTile) {
            name.text = item.channel.name
            LogoLoader.load(logo, initials, item.channel.logoUrl, item.channel.name)
        }
    }
}