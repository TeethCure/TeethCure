package com.teethcure.demo.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import com.teethcure.demo.R

/**
 * SoundPool-based sound effect player for low-latency feedback.
 */
class SoundEffectPlayer(private val context: Context) {
    private var soundPool: SoundPool? = null
    private var clickSoundId: Int = -1

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(5)
            .setAudioAttributes(audioAttributes)
            .build()

        // Load the sound resource
        clickSoundId = soundPool?.load(context, R.raw.button_bgm, 1) ?: -1
    }

    /**
     * Play the standard button click sound.
     */
    fun playClickSound() {
        if (clickSoundId != -1) {
            soundPool?.play(clickSoundId, 1.0f, 1.0f, 0, 0, 1.0f)
        }
    }

    /**
     * Release SoundPool resources when finished (e.g., in Activity.onDestroy).
     */
    fun release() {
        soundPool?.release()
        soundPool = null
    }
}

/**
 * CompositionLocal to provide SoundEffectPlayer to all Composables.
 */
val LocalSoundEffectPlayer = androidx.compose.runtime.staticCompositionLocalOf<SoundEffectPlayer?> { null }

/**
 * Enhanced clickable modifier that plays a sound effect on click.
 */
fun Modifier.soundClickable(
    enabled: Boolean = true,
    onClickLabel: String? = null,
    role: androidx.compose.ui.semantics.Role? = null,
    onClick: () -> Unit
) = composed {
    val soundPlayer = LocalSoundEffectPlayer.current
    this.clickable(
        enabled = enabled,
        onClickLabel = onClickLabel,
        role = role,
        onClick = {
            soundPlayer?.playClickSound()
            onClick()
        }
    )
}

/**
 * Simple helper to play sound within an existing onClick handler.
 */
@Composable
fun rememberSoundClickHandler(onClick: () -> Unit): () -> Unit {
    val soundPlayer = LocalSoundEffectPlayer.current
    return remember(onClick, soundPlayer) {
        {
            soundPlayer?.playClickSound()
            onClick()
        }
    }
}
