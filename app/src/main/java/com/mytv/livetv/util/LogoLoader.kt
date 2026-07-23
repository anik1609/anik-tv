package com.mytv.livetv.util

import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.target.CustomViewTarget
import com.bumptech.glide.request.transition.Transition
import kotlin.math.abs

/**
 * Loads a channel logo into [image]. If the logo is missing or fails to load,
 * a colored circle with the channel's initials is shown in [initials], so a tile
 * never looks empty. Logos are disk-cached for instant reloads.
 *
 * Uses CustomViewTarget (stable API, safe for RecyclerView recycling) instead of
 * RequestListener to avoid Glide version nullability pitfalls.
 */
object LogoLoader {

    private val palette = intArrayOf(
        Color.parseColor("#E11D48"), Color.parseColor("#3B82F6"),
        Color.parseColor("#10B981"), Color.parseColor("#F59E0B"),
        Color.parseColor("#8B5CF6"), Color.parseColor("#EC4899"),
        Color.parseColor("#06B6D4"), Color.parseColor("#EF4444")
    )

    fun load(image: ImageView, initials: TextView, url: String, name: String) {
        // Always prepare the initials badge first.
        initials.text = initialsOf(name)
        val color = palette[abs(name.hashCode()) % palette.size]
        initials.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
        }
        initials.visibility = View.VISIBLE
        image.setImageDrawable(null)
        image.visibility = View.GONE

        if (url.isBlank()) {
            Glide.with(image.context).clear(image)
            return
        }

        Glide.with(image.context)
            .load(url)
            .diskCacheStrategy(DiskCacheStrategy.ALL)
            .centerInside()
            .timeout(12000)
            .into(object : CustomViewTarget<ImageView, Drawable>(image) {
                override fun onResourceReady(resource: Drawable, transition: Transition<in Drawable>?) {
                    initials.visibility = View.GONE      // logo loaded -> hide badge
                    image.visibility = View.VISIBLE
                    image.setImageDrawable(resource)
                }

                override fun onLoadFailed(errorDrawable: Drawable?) {
                    image.setImageDrawable(null)         // graceful fallback -> initials stay
                    image.visibility = View.GONE
                    initials.visibility = View.VISIBLE
                }

                override fun onResourceCleared(placeholder: Drawable?) {
                    image.setImageDrawable(placeholder)
                }
            })
    }

    private fun initialsOf(name: String): String {
        val words = name.trim().split(" ").filter { it.isNotBlank() }
        return when {
            words.isEmpty() -> "?"
            words.size == 1 -> words[0].take(2).uppercase()
            else -> (words[0].take(1) + words[1].take(1)).uppercase()
        }
    }
}