package com.mytv.livetv

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.bumptech.glide.Glide
import com.mytv.livetv.data.Channels

/**
 * Full-screen player.
 *
 * Controls:
 *  - D-pad UP    -> previous channel in the FLAT list (wraps around), auto-plays.
 *  - D-pad DOWN  -> next channel in the FLAT list (wraps around), auto-plays.
 *  - BACK        -> returns to the Home Grid (player is released).
 *
 * Channel switching never returns to the grid. A transient OSD (logo + name)
 * appears on every switch and auto-hides after ~2.5s. Stream errors show a
 * brief "Channel unavailable" message; UP/DOWN still work to skip away.
 */
@androidx.media3.common.util.UnstableApi
class PlayerActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_START_INDEX = "start_index"
        private const val PREFS = "livetv_prefs"
        private const val KEY_LAST_INDEX = "last_channel_index"
        private const val OSD_TIMEOUT_MS = 2500L
    }

    private var player: ExoPlayer? = null
    private var currentIndex = 0

    private lateinit var playerView: PlayerView
    private lateinit var osdContainer: View
    private lateinit var osdLogo: ImageView
    private lateinit var osdName: TextView
    private lateinit var messageText: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val hideOsdRunnable = Runnable { osdContainer.visibility = View.GONE }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        playerView = findViewById(R.id.playerView)
        osdContainer = findViewById(R.id.osdContainer)
        osdLogo = findViewById(R.id.osdLogo)
        osdName = findViewById(R.id.osdName)
        messageText = findViewById(R.id.messageText)

        currentIndex = intent.getIntExtra(EXTRA_START_INDEX, 0)
            .coerceIn(0, Channels.ALL.lastIndex)
    }

    override fun onStart() {
        super.onStart()
        initPlayer()
        playIndex(currentIndex)
    }

    override fun onStop() {
        super.onStop()
        releasePlayer()
    }

    private fun initPlayer() {
        if (player != null) return
        val exo = ExoPlayer.Builder(this).build()
        playerView.player = exo
        playerView.setUseController(false)   // TV remote drives everything, no on-screen controls
        exo.playWhenReady = true
        exo.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                // Graceful failure: tell the user and let them skip with UP/DOWN.
                showMessage(getString(R.string.channel_unavailable))
            }

            override fun onPlaybackStateChanged(state: Int) {
                if (state == Player.STATE_READY) hideMessage()
            }
        })
        player = exo
    }

    private fun releasePlayer() {
        player?.release()
        player = null
    }

    /** Loads and auto-plays the channel at [index] in the flat list. */
    private fun playIndex(index: Int) {
        val channel = Channels.ALL[index]
        currentIndex = index
        saveLastIndex(index)
        showOsd(index)

        // Placeholder channels (e.g. CNN International) have no stream.
        if (channel.streamUrl.isBlank()) {
            player?.stop()
            player?.clearMediaItems()
            showMessage(getString(R.string.channel_unavailable))
            return
        }

        hideMessage()
        player?.apply {
            setMediaItem(MediaItem.fromUri(channel.streamUrl))
            prepare()
            play()
        }
    }

    private fun nextChannel() {
        val next = if (currentIndex >= Channels.ALL.lastIndex) 0 else currentIndex + 1
        playIndex(next)
    }

    private fun previousChannel() {
        val prev = if (currentIndex <= 0) Channels.ALL.lastIndex else currentIndex - 1
        playIndex(prev)
    }

    // ---- Remote / D-pad handling -------------------------------------------

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_CHANNEL_DOWN -> {
                nextChannel(); true
            }
            KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_CHANNEL_UP -> {
                previousChannel(); true
            }
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                showOsd(currentIndex); true   // re-show channel info on OK
            }
            else -> super.onKeyDown(keyCode, event)
        }
        // BACK is intentionally NOT handled here, so the default behaviour
        // (finish -> return to Home Grid) applies.
    }

    // ---- OSD + message overlays --------------------------------------------

    /** Shows the transient channel-change overlay, then auto-hides it. */
    private fun showOsd(index: Int) {
        val channel = Channels.ALL[index]
        osdName.text = channel.name
        Glide.with(this)
            .load(channel.logoUrl.ifBlank { null })
            .placeholder(R.drawable.placeholder_channel)
            .error(R.drawable.placeholder_channel)
            .centerInside()
            .into(osdLogo)
        osdContainer.visibility = View.VISIBLE
        handler.removeCallbacks(hideOsdRunnable)
        handler.postDelayed(hideOsdRunnable, OSD_TIMEOUT_MS)
    }

    private fun showMessage(text: String) {
        messageText.text = text
        messageText.visibility = View.VISIBLE
    }

    private fun hideMessage() {
        messageText.visibility = View.GONE
    }

    // ---- Last-played persistence -------------------------------------------

    private fun saveLastIndex(index: Int) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt(KEY_LAST_INDEX, index).apply()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(hideOsdRunnable)
    }
}

