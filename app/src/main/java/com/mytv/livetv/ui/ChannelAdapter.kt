package com.mytv.livetv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mytv.livetv.R

/**
 * Adapter for the Home Grid. Renders two view types:
 *  - category headers (full-width, non-focusable)
 *  - channel tiles (focusable, remote-selectable)
 *
 * @param items    Flat list of headers + tiles in display order.
 * @param onClick  Called with the tile's channel when OK/Enter is pressed.
 */
class ChannelAdapter(
    private val items: List<GridItem>,
    private val onClick: (com.mytv.livetv.data.Channel) -> Unit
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

    /** Full-width category title row. */
    class HeaderVH(view: View) : RecyclerView.ViewHolder(view) {
        private val title: TextView = view.findViewById(R.id.headerTitle)
        fun bind(item: GridItem.Header) { title.text = item.title }
    }

    /** Focusable channel tile with logo + name + focus highlight. */
    inner class ChannelVH(view: View) : RecyclerView.ViewHolder(view) {
        private val logo: ImageView = view.findViewById(R.id.channelLogo)
        private val name: TextView = view.findViewById(R.id.channelName)

        init {
            // Scale-up + slight elevation when focused via remote, so the user
            // always knows exactly where they are on screen.
            itemView.setOnFocusChangeListener { v, hasFocus ->
                val scale = if (hasFocus) 1.12f else 1.0f
                v.animate().scaleX(scale).scaleY(scale).setDuration(120).start()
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
            Glide.with(logo.context)
                .load(item.channel.logoUrl.ifBlank { null })
                .placeholder(R.drawable.placeholder_channel)
                .error(R.drawable.placeholder_channel)
                .centerInside()
                .into(logo)
        }
    }
}
