package com.teethcure.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import com.teethcure.demo.ui.theme.TeethCureTheme
import com.teethcure.demo.util.LocalSoundEffectPlayer
import com.teethcure.demo.util.SoundEffectPlayer

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<TeethCureViewModel>()
    private var soundEffectPlayer: SoundEffectPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        soundEffectPlayer = SoundEffectPlayer(this)

        setContent {
            TeethCureTheme {
                CompositionLocalProvider(LocalSoundEffectPlayer provides soundEffectPlayer) {
                    Surface(color = MaterialTheme.colorScheme.background) {
                        TeethCureApp(viewModel = viewModel)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        soundEffectPlayer?.release()
        soundEffectPlayer = null
    }
}
