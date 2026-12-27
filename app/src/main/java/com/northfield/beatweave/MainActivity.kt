package com.northfield.beatweave

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.beatweave.ui.BeatWeaveApp
import com.northfield.beatweave.ui.StudioViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: StudioViewModel by viewModels {
        val app = application as BeatWeaveApplication
        StudioViewModel.Factory(app.repository, app.exporter)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleLaunchIntentAction(intent?.action)
        setContent {
            BeatWeaveApp(viewModel = viewModel)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleLaunchIntentAction(intent.action)
    }

    companion object {
        const val ACTION_START_SPRINT_15 = "com.northfield.beatweave.ACTION_START_SPRINT_15"
        const val ACTION_NEW_BEAT = "com.northfield.beatweave.ACTION_NEW_BEAT"
    }
}
