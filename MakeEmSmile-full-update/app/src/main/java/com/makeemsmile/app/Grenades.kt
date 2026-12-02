package com.makeemsmile.app

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.util.Log

/**
 * Laugh grenades: hand-made sound combos (setup → punchline → laugh) in assets/grenades/.
 * Any .ogg/.mp3/.m4a/.wav file dropped into that folder is picked up automatically.
 * Each throw plays a random combo that hasn't been played yet this session; when all have
 * been used, the pool refills.
 */
class Grenades(private val ctx: Context) {

    private val files: List<String> = try {
        ctx.assets.list("grenades").orEmpty()
            .filter { name -> AUDIO.any { name.endsWith(it, ignoreCase = true) } }
            .sorted()
    } catch (e: Exception) {
        emptyList()
    }
    private val played = HashSet<String>()
    private var player: MediaPlayer? = null

    /** Called on the main thread when a combo finishes on its own (not when stopped). */
    var onFinished: (() -> Unit)? = null

    val available: Boolean get() = files.isNotEmpty()
    val isPlaying: Boolean get() = player != null

    /** Throws a grenade. Returns false if there's nothing to play or the file couldn't be opened. */
    fun play(): Boolean {
        stop()
        if (files.isEmpty()) return false
        if (played.size >= files.size) played.clear()
        val pick = files.filter { it !in played }.random()
        played += pick
        return try {
            val mp = MediaPlayer()
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            ctx.assets.openFd("grenades/$pick").use { mp.setDataSource(it) }
            mp.setOnCompletionListener {
                release()
                onFinished?.invoke()
            }
            mp.prepare()
            mp.start()
            player = mp
            true
        } catch (e: Exception) {
            Log.e("MakeEmSmile", "Couldn't play grenade $pick", e)
            release()
            false
        }
    }

    fun stop() {
        player?.let {
            try {
                it.stop()
            } catch (_: Exception) {
            }
        }
        release()
    }

    private fun release() {
        player?.release()
        player = null
    }

    companion object {
        private val AUDIO = listOf(".ogg", ".mp3", ".m4a", ".wav")
    }
}
