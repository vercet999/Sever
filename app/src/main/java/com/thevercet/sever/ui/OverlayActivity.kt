package com.thevercet.sever.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import com.thevercet.sever.ui.screens.SeveredScreen
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.viewmodel.OverlayViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OverlayActivity : ComponentActivity() {

    private val viewModel: OverlayViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val packageName = intent.getStringExtra("PACKAGE_NAME")

        setContent {
            val remainingTime = viewModel.remainingTime.collectAsState()
            SeverTheme {
                SeveredScreen(
                    remainingTime = formatRemainingTime(remainingTime.value),
                    onCloseApp = {
                        closeOverlayAndGoHome()
                    },
                    onOverride = {
                        if (packageName != null) {
                            viewModel.grantExtraTime(packageName)
                            finish()
                        }
                    }
                )
            }
        }
    }

    private fun formatRemainingTime(millis: Long): String {
        val seconds = millis / 1000
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return String.format("%02d:%02d:%02d", hours, minutes, secs)
    }

    private fun closeOverlayAndGoHome() {
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_HOME)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        closeOverlayAndGoHome()
    }
}