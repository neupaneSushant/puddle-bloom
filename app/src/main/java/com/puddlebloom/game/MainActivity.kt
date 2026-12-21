package com.puddlebloom.game

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.puddlebloom.game.ui.GameViewModel
import com.puddlebloom.game.ui.PuddleBloomScreen
import com.puddlebloom.game.ui.theme.PuddleBloomTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContent {
            PuddleBloomTheme {
                val vm: GameViewModel = viewModel()
                PuddleBloomScreen(viewModel = vm)
            }
        }
    }
}
