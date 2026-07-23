package com.mytv.livetv.ui

import com.mytv.livetv.data.Channel

/**
 * Items rendered in the single Home Grid RecyclerView.
 * A [Header] spans the full row width; a [ChannelTile] is a focusable tile.
 * Using one flat list + one RecyclerView keeps D-pad navigation seamless
 * (no nested RecyclerViews, no dead focus states between categories).
 */
sealed class GridItem {
    data class Header(val title: String) : GridItem()
    data class ChannelTile(val channel: Channel) : GridItem()
}
