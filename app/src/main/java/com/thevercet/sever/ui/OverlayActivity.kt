package com.thevercet.sever.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.thevercet.sever.data.repository.SettingsRepository
import com.thevercet.sever.ui.screens.SeveredScreen
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.viewmodel.OverlayViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class OverlayActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private val viewModel: OverlayViewModel by viewModels()
    private var overlayPackage by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overlayPackage = intent.getStringExtra("PACKAGE_NAME")
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                closeOverlayAndGoHome()
            }
        })

        setContent {
            val remainingTime by viewModel.remainingTime.collectAsState()
            val overrideUsed by viewModel.overrideUsed.collectAsState()
            val overrideBlocked by viewModel.overrideBlocked.collectAsState()
            val packageName = overlayPackage

            LaunchedEffect(packageName) {
                if (packageName != null) {
                    viewModel.loadApp(packageName)
                }
            }

            val themeMode by settingsRepository.themeMode.collectAsState()
            val accentPreset by settingsRepository.accentPreset.collectAsState()
            val fontScalePreset by settingsRepository.fontScalePreset.collectAsState()

            SeverTheme(
                themeMode = themeMode,
                accentPreset = accentPreset,
                fontScalePreset = fontScalePreset
            ) {
                SeveredScreen(
                    remainingTime = formatRemainingTime(remainingTime),
                    overrideUsed = overrideUsed,
                    overrideBlocked = overrideBlocked,
                    onCloseApp = {
                        closeOverlayAndGoHome()
                    },
                    onOverride = {
                        if (packageName != null) {
                            viewModel.grantExtraTime(packageName) {
                                finish()
                            }
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        overlayPackage = intent.getStringExtra("PACKAGE_NAME")
    }

    private fun formatRemainingTime(millis: Long): String {
        val seconds = millis / 1000
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        return String.format(java.util.Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, secs)
    }

    private fun closeOverlayAndGoHome() {
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_HOME)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

}
