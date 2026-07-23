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
 * Compact channel list shown inside the player (D-pad Left opens it).
 * Lets the user jump directly to any channel without going back to the grid.
 */
class PlayerChannelAdapter(
    private val channels: List<Channel>,
    private var currentIndex: Int,
    private val onPick: (Int) -> Unit
) : RecyclerView.Adapter<PlayerChannelAdapter.RowVH>() {

    fun setCurrent(index: Int) {
        val old = currentIndex
        currentIndex = index
        notifyItemChanged(old)
        notifyItemChanged(index)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowVH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_player_channel, parent, false)
        return RowVH(v)
    }

    override fun onBindViewHolder(holder: RowVH, position: Int) {
        holder.bind(channels[position], position == currentIndex)
    }

    override fun getItemCount(): Int = channels.size

    inner class RowVH(view: View) : RecyclerView.ViewHolder(view) {
        private val logo: ImageView = view.findViewById(R.id.rowLogo)
        private val initials: TextView = view.findViewById(R.id.rowInitials)
        private val name: TextView = view.findViewById(R.id.rowName)

        init {
            itemView.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_POSITION) onPick(pos)
            }
        }

        fun bind(channel: Channel, isCurrent: Boolean) {
            name.text = channel.name
            itemView.isSelected = isCurrent
            LogoLoader.load(logo, initials, channel.logoUrl, channel.name)
        }
    }
}