package com.northfield.cantorpitch

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.cantorpitch.ui.CantorPitchAppRoot
import com.northfield.cantorpitch.ui.CantorPitchViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: CantorPitchViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            viewModel.handleLaunchDestination(intent?.getStringExtra("dest"))
        }
        setContent {
            CantorPitchAppRoot(
                viewModel = viewModel,
                activity = this,
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleLaunchDestination(intent.getStringExtra("dest"))
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResumed()
    }
}
