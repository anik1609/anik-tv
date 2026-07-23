package com.mytv.livetv

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mytv.livetv.data.Channels
import com.mytv.livetv.ui.PlayerChannelAdapter
import com.mytv.livetv.util.LogoLoader

/**
 * Full-screen player with quality selection, aspect-ratio modes, a control bar
 * and a channel-list drawer.
 *
 * Streaming fix: a browser-like User-Agent + cross-protocol redirects + generous
 * timeouts are applied to the HTTP data source. Many IPTV streams reject the
 * default player client, so this makes far more channels play instead of showing
 * "Channel unavailable".
 *
 * Remote controls:
 *  - Up/Down            : previous / next channel (whole list), instant.
 *  - Left               : open channel-list drawer.
 *  - OK / Right         : show control bar (Channels / Quality / Aspect).
 *  - Back               : close drawer -> close controls -> return to Home Grid.
 */
@UnstableApi
class PlayerActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_START_INDEX = "start_index"
        private const val PREFS = "livetv_prefs"
        private const val KEY_LAST_INDEX = "last_channel_index"
        private const val OSD_TIMEOUT_MS = 3000L
        private const val CONTROLS_TIMEOUT_MS = 6000L
    }

    private enum class UiState { WATCHING, CONTROLS, DRAWER }
    private var uiState = UiState.WATCHING

    private var player: ExoPlayer? = null
    private lateinit var trackSelector: DefaultTrackSelector
    private var currentIndex = 0

    // Aspect-ratio cycling
    private val resizeModes = intArrayOf(
        AspectRatioFrameLayout.RESIZE_MODE_FIT,
        AspectRatioFrameLayout.RESIZE_MODE_FILL,
        AspectRatioFrameLayout.RESIZE_MODE_ZOOM
    )
    private var resizeIndex = 0

    // Views
    private lateinit var playerView: PlayerView
    private lateinit var bufferingBar: ProgressBar
    private lateinit var osdContainer: View
    private lateinit var osdLogo: ImageView
    private lateinit var osdInitials: TextView
    private lateinit var osdName: TextView
    private lateinit var osdNumber: TextView
    private lateinit var messageText: TextView
    private lateinit var controlBar: View
    private lateinit var controlChannelName: TextView
    private lateinit var btnChannels: TextView
    private lateinit var btnQuality: TextView
    private lateinit var btnAspect: TextView
    private lateinit var channelDrawer: View
    private lateinit var drawerList: RecyclerView
    private lateinit var drawerAdapter: PlayerChannelAdapter

    private val handler = Handler(Looper.getMainLooper())
    private val hideOsdRunnable = Runnable { osdContainer.visibility = View.GONE }
    private val hideControlsRunnable = Runnable { hideControls() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        playerView = findViewById(R.id.playerView)
        bufferingBar = findViewById(R.id.bufferingBar)
        osdContainer = findViewById(R.id.osdContainer)
        osdLogo = findViewById(R.id.osdLogo)
        osdInitials = findViewById(R.id.osdInitials)
        osdName = findViewById(R.id.osdName)
        osdNumber = findViewById(R.id.osdNumber)
        messageText = findViewById(R.id.messageText)
        controlBar = findViewById(R.id.controlBar)
        controlChannelName = findViewById(R.id.controlChannelName)
        btnChannels = findViewById(R.id.btnChannels)
        btnQuality = findViewById(R.id.btnQuality)
        btnAspect = findViewById(R.id.btnAspect)
        channelDrawer = findViewById(R.id.channelDrawer)
        drawerList = findViewById(R.id.drawerList)

        currentIndex = intent.getIntExtra(EXTRA_START_INDEX, 0)
            .coerceIn(0, Channels.ALL.lastIndex)

        setupControls()
        setupDrawer()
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

    // ---- Player setup -------------------------------------------------------

    private fun initPlayer() {
        if (player != null) return

        // Browser-like headers so IPTV servers accept the request.
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15000)
            .setReadTimeoutMs(15000)

        trackSelector = DefaultTrackSelector(this).apply {
            // Default cap at 1080p as requested.
            parameters = buildUponParameters().setMaxVideoSize(1920, 1080).build()
        }

        val exo = ExoPlayer.Builder(this)
            .setTrackSelector(trackSelector)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
            .build()

        playerView.player = exo
        playerView.setUseController(false)
        playerView.resizeMode = resizeModes[resizeIndex]
        exo.playWhenReady = true
        exo.addListener(object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                bufferingBar.visibility = View.GONE
                showMessage(getString(R.string.channel_unavailable))
            }

            override fun onPlaybackStateChanged(state: Int) {
                bufferingBar.visibility = if (state == Player.STATE_BUFFERING) View.VISIBLE else View.GONE
                if (state == Player.STATE_READY) hideMessage()
            }
        })
        player = exo
    }

    private fun releasePlayer() {
        player?.release()
        player = null
    }

    /** Loads + auto-plays the channel at [index] in the flat list. */
    private fun playIndex(index: Int) {
        val channel = Channels.ALL[index]
        currentIndex = index
        saveLastIndex(index)
        showOsd(index)
        if (::drawerAdapter.isInitialized) drawerAdapter.setCurrent(index)
        controlChannelName.text = channel.name

        if (channel.streamUrl.isBlank()) {
            player?.stop()
            player?.clearMediaItems()
            bufferingBar.visibility = View.GONE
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
        playIndex(if (currentIndex >= Channels.ALL.lastIndex) 0 else currentIndex + 1)
    }

    private fun previousChannel() {
        playIndex(if (currentIndex <= 0) Channels.ALL.lastIndex else currentIndex - 1)
    }

    // ---- Control bar --------------------------------------------------------

    private fun setupControls() {
        btnChannels.setOnClickListener { openDrawer() }
        btnQuality.setOnClickListener { showQualityDialog() }
        btnAspect.setOnClickListener { cycleAspect() }
    }

    private fun showControls() {
        uiState = UiState.CONTROLS
        controlBar.visibility = View.VISIBLE
        btnChannels.requestFocus()
        handler.removeCallbacks(hideControlsRunnable)
        handler.postDelayed(hideControlsRunnable, CONTROLS_TIMEOUT_MS)
    }

    private fun hideControls() {
        controlBar.visibility = View.GONE
        handler.removeCallbacks(hideControlsRunnable)
        if (uiState == UiState.CONTROLS) uiState = UiState.WATCHING
    }

    private fun cycleAspect() {
        resizeIndex = (resizeIndex + 1) % resizeModes.size
        playerView.resizeMode = resizeModes[resizeIndex]
        btnAspect.text = when (resizeModes[resizeIndex]) {
            AspectRatioFrameLayout.RESIZE_MODE_FILL -> getString(R.string.aspect_fill)
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> getString(R.string.aspect_zoom)
            else -> getString(R.string.aspect_fit)
        }
        handler.removeCallbacks(hideControlsRunnable)
        handler.postDelayed(hideControlsRunnable, CONTROLS_TIMEOUT_MS)
    }

    private fun showQualityDialog() {
        val labels = arrayOf(
            getString(R.string.quality_auto),
            getString(R.string.quality_1080),
            getString(R.string.quality_720),
            getString(R.string.quality_480)
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.quality)
            .setItems(labels) { _, which ->
                val builder = trackSelector.buildUponParameters()
                when (which) {
                    0 -> builder.setMaxVideoSize(1920, 1080)   // Auto up to 1080p
                    1 -> builder.setMaxVideoSize(1920, 1080)
                    2 -> builder.setMaxVideoSize(1280, 720)
                    3 -> builder.setMaxVideoSize(854, 480)
                }
                trackSelector.parameters = builder.build()
            }
            .show()
    }

    // ---- Channel drawer -----------------------------------------------------

    private fun setupDrawer() {
        drawerAdapter = PlayerChannelAdapter(Channels.ALL, currentIndex) { index ->
            closeDrawer()
            playIndex(index)
        }
        drawerList.layoutManager = LinearLayoutManager(this)
        drawerList.adapter = drawerAdapter
    }

    private fun openDrawer() {
        hideControls()
        uiState = UiState.DRAWER
        channelDrawer.visibility = View.VISIBLE
        drawerList.scrollToPosition(currentIndex)
        drawerList.post {
            drawerList.findViewHolderForAdapterPosition(currentIndex)?.itemView?.requestFocus()
                ?: drawerList.getChildAt(0)?.requestFocus()
        }
    }

    private fun closeDrawer() {
        channelDrawer.visibility = View.GONE
        if (uiState == UiState.DRAWER) uiState = UiState.WATCHING
    }

    // ---- Key handling -------------------------------------------------------

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (uiState) {
                UiState.WATCHING -> if (handleWatchingKey(event.keyCode)) return true
                UiState.CONTROLS -> {
                    when (event.keyCode) {
                        KeyEvent.KEYCODE_BACK,
                        KeyEvent.KEYCODE_DPAD_UP,
                        KeyEvent.KEYCODE_DPAD_DOWN -> { hideControls(); return true }
                        else -> {
                            // Let the framework move focus between buttons / click.
                            handler.removeCallbacks(hideControlsRunnable)
                            handler.postDelayed(hideControlsRunnable, CONTROLS_TIMEOUT_MS)
                        }
                    }
                }
                UiState.DRAWER -> {
                    when (event.keyCode) {
                        KeyEvent.KEYCODE_BACK,
                        KeyEvent.KEYCODE_DPAD_LEFT -> { closeDrawer(); return true }
                        // Up/Down/Center handled by the list itself.
                    }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }

    /** @return true if the key was consumed. */
    private fun handleWatchingKey(keyCode: Int): Boolean = when (keyCode) {
        KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_CHANNEL_DOWN -> { nextChannel(); true }
        KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_CHANNEL_UP -> { previousChannel(); true }
        KeyEvent.KEYCODE_DPAD_LEFT -> { openDrawer(); true }
        KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER,
        KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_MENU -> { showControls(); true }
        else -> false   // BACK etc. fall through to default (return to grid)
    }

    // ---- OSD + messages -----------------------------------------------------

    private fun showOsd(index: Int) {
        val channel = Channels.ALL[index]
        osdNumber.text = "CH ${index + 1} / ${Channels.ALL.size}"
        osdName.text = channel.name
        LogoLoader.load(osdLogo, osdInitials, channel.logoUrl, channel.name)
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

    // ---- Persistence --------------------------------------------------------

    private fun saveLastIndex(index: Int) {
        getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putInt(KEY_LAST_INDEX, index).apply()
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacksAndMessages(null)
    }
}