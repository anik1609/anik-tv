package com.mytv.livetv

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mytv.livetv.data.Channel
import com.mytv.livetv.data.Channels
import com.mytv.livetv.ui.ChannelAdapter
import com.mytv.livetv.ui.GridItem

/**
 * Home Grid screen (app entry point).
 *
 * DESIRED FLOW (confirmed): the app ALWAYS opens on this Home Grid first,
 * never directly into the player. The last-played channel is still remembered
 * in SharedPreferences (see PlayerActivity) and is used only to visually focus
 * that channel here, not to auto-launch it.
 *
 * Layout: one vertical RecyclerView + GridLayoutManager. Category headers span
 * the full width; channel tiles are focusable. This single-list design lets the
 * D-pad move left/right/up/down with no dead ends and no lost focus.
 */
class MainActivity : AppCompatActivity() {

    private val spanCount = 5   // tiles per row

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recycler = findViewById<RecyclerView>(R.id.channelGrid)

        // Build the flat display list: [Header, tiles..., Header, tiles..., ...]
        val items = buildGridItems()

        val adapter = ChannelAdapter(items) { channel -> openPlayer(channel) }

        val layoutManager = GridLayoutManager(this, spanCount)
        // Headers occupy a whole row; channel tiles occupy one cell.
        layoutManager.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int =
                if (adapter.isHeader(position)) spanCount else 1
        }

        recycler.layoutManager = layoutManager
        recycler.adapter = adapter
        recycler.setHasFixedSize(true)

        // Focus the first channel tile on launch so the remote has an anchor.
        recycler.post {
            val firstTile = items.indexOfFirst { it is GridItem.ChannelTile }
            if (firstTile >= 0) {
                recycler.scrollToPosition(0)
                recycler.findViewHolderForAdapterPosition(firstTile)?.itemView?.requestFocus()
            }
        }
    }

    /** Groups channels by category in CATEGORY_ORDER, inserting header rows. */
    private fun buildGridItems(): List<GridItem> {
        val result = ArrayList<GridItem>()
        for (category in Channels.CATEGORY_ORDER) {
            val channels = Channels.byCategory(category)
            if (channels.isEmpty()) continue
            result.add(GridItem.Header(category))
            channels.forEach { result.add(GridItem.ChannelTile(it)) }
        }
        return result
    }

    /** Opens the full-screen player seeded at the selected channel. */
    private fun openPlayer(channel: Channel) {
        val intent = Intent(this, PlayerActivity::class.java)
        intent.putExtra(PlayerActivity.EXTRA_START_INDEX, Channels.indexOf(channel))
        startActivity(intent)
    }
}
