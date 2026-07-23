package com.mytv.livetv.data

/**
 * A single IPTV channel entry.
 *
 * @param id         Stable unique id (used for last-played SharedPreferences).
 * @param name       Display name shown on the tile and OSD overlay.
 * @param category   Category / section name (drives the grid grouping order).
 * @param logoUrl    Remote logo image URL (from iptv-org). May fail -> placeholder shown.
 * @param streamUrl  HLS (.m3u8) / stream URL played by ExoPlayer.
 */
data class Channel(
    val id: String,
    val name: String,
    val category: String,
    val logoUrl: String,
    val streamUrl: String
)
