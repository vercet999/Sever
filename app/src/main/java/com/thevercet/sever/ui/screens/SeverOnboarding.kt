package com.thevercet.sever.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.StopScreenShare
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thevercet.sever.R
import com.thevercet.sever.ui.components.SeverIconBadge
import com.thevercet.sever.ui.theme.SeverAccent
import com.thevercet.sever.ui.theme.SeverAccentMuted
import com.thevercet.sever.ui.theme.SeverBackground
import com.thevercet.sever.ui.theme.SeverBorder
import com.thevercet.sever.ui.theme.SeverDark
import com.thevercet.sever.ui.theme.SeverSurface
import com.thevercet.sever.ui.theme.SeverSurfaceElevated
import com.thevercet.sever.ui.theme.SeverTextPrimary
import com.thevercet.sever.ui.theme.SeverTextSecondary
import com.thevercet.sever.ui.theme.SeverTheme
import com.thevercet.sever.ui.viewmodel.OnboardingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeverOnboardingScreen(viewModel: OnboardingViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val context = LocalContext.current

    BackHandler(enabled = currentScreen > 1) {
        viewModel.prevScreen()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(id = R.string.security_protocol_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = SeverTextSecondary
                    )
                },
                navigationIcon = {
                    if (currentScreen > 1) {
                        IconButton(onClick = viewModel::prevScreen) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = SeverTextPrimary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = SeverBackground)
            )
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedContent(
                targetState = currentScreen,
                label = "screen-animation",
                modifier = Modifier.weight(1f)
            ) { screen ->
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = if (screen == 2) Alignment.Center else Alignment.TopCenter
                ) {
                    when (screen) {
                        1 -> Screen1CoreExplanation()
                        2 -> Screen2WhatSeverCanDo()
                        3 -> Screen3PrivacyNotice()
                        4 -> Screen4InstructionalBridge()
                    }
                }
            }

            Button(
                onClick = {
                    if (currentScreen < 4) viewModel.nextScreen()
                    else openAccessibilitySettings(context)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeverAccent,
                    contentColor = SeverDark
                )
            ) {
                Text(
                    text = if (currentScreen < 4) stringResource(id = R.string.proceed_button)
                    else "Enable accessibility access",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            ProgressBar(currentStep = currentScreen, totalSteps = 4)
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Screen1CoreExplanation() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(56.dp))
        Box(
            modifier = Modifier
                .size(104.dp)
                .clip(CircleShape)
                .background(SeverAccentMuted)
                .border(1.dp, SeverAccent.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Lock,
                contentDescription = "Lock Icon",
                tint = SeverAccent,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(modifier = Modifier.height(28.dp))
        Text(
            text = stringResource(id = R.string.control_activation_required_title),
            style = MaterialTheme.typography.headlineMedium,
            color = SeverTextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = buildAnnotatedString {
                append("Sever monitors app launches in real-time using ")
                withStyle(style = SpanStyle(color = SeverAccent, fontWeight = FontWeight.SemiBold)) {
                    append("accessibility access")
                }
                append(" so daily limits and lockdowns apply reliably the moment you open a distraction.")
            },
            style = MaterialTheme.typography.bodyMedium,
            color = SeverTextSecondary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun Screen2WhatSeverCanDo() {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.what_sever_can_do_title),
            style = MaterialTheme.typography.headlineMedium,
            color = SeverTextPrimary
        )
        Spacer(modifier = Modifier.height(20.dp))
        InfoCard(
            icon = Icons.Default.TrackChanges,
            title = stringResource(id = R.string.can_do_point_1),
            subtitle = stringResource(id = R.string.can_do_point_1_desc)
        )
        Spacer(modifier = Modifier.height(12.dp))
        InfoCard(
            icon = Icons.Default.Block,
            title = stringResource(id = R.string.can_do_point_2),
            subtitle = stringResource(id = R.string.can_do_point_2_desc)
        )
        Spacer(modifier = Modifier.height(12.dp))
        InfoCard(
            icon = Icons.Filled.Shield,
            title = stringResource(id = R.string.can_do_point_3),
            subtitle = stringResource(id = R.string.can_do_point_3_desc)
        )
    }
}

@Composable
private fun Screen3PrivacyNotice() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(36.dp))
        Text(
            text = stringResource(id = R.string.privacy_integrity_title),
            style = MaterialTheme.typography.headlineMedium,
            color = SeverTextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(24.dp))
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(SeverAccentMuted)
                    .border(1.dp, SeverAccent.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PrivacyTip,
                    contentDescription = "Privacy Icon",
                    tint = SeverAccent,
                    modifier = Modifier.size(46.dp)
                )
            }
            Chip(
                label = stringResource(id = R.string.local_only),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 12.dp)
            )
        }
        Spacer(modifier = Modifier.height(28.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = SeverSurface,
            border = BorderStroke(1.dp, SeverBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = buildAnnotatedString {
                        append("Sever operates ")
                        withStyle(style = SpanStyle(color = SeverAccent, fontWeight = FontWeight.SemiBold)) {
                            append("entirely")
                        }
                        append(" on your device")
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = SeverTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.privacy_notice_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = SeverTextSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        PrivacyFact(icon = Icons.AutoMirrored.Filled.StopScreenShare, text = stringResource(id = R.string.no_screen_content))
        Spacer(modifier = Modifier.height(10.dp))
        PrivacyFact(icon = Icons.Default.KeyboardHide, text = stringResource(id = R.string.no_keystrokes))
        Spacer(modifier = Modifier.height(10.dp))
        PrivacyFact(icon = Icons.Default.CloudOff, text = stringResource(id = R.string.no_personal_data))
    }
}

@Composable
private fun Screen4InstructionalBridge() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(44.dp))
        Text(
            text = "System bridge",
            style = MaterialTheme.typography.headlineMedium,
            color = SeverTextPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(36.dp))
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(SeverAccentMuted)
                .border(1.dp, SeverAccent.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Settings,
                contentDescription = "Settings Icon",
                tint = SeverAccent,
                modifier = Modifier.size(44.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Icon(
            Icons.Default.ArrowDownward,
            contentDescription = null,
            tint = SeverAccent,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(
            color = SeverBorder,
            thickness = 1.dp,
            modifier = Modifier.width(64.dp)
        )
        Spacer(modifier = Modifier.height(28.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = SeverSurface,
            border = BorderStroke(1.dp, SeverBorder)
        ) {
            Text(
                text = buildAnnotatedString {
                    append("You'll be taken to Accessibility settings.\n\nScroll to ")
                    withStyle(SpanStyle(color = SeverTextPrimary, fontWeight = FontWeight.SemiBold)) {
                        append("Installed apps")
                    }
                    append(" or ")
                    withStyle(SpanStyle(color = SeverTextPrimary, fontWeight = FontWeight.SemiBold)) {
                        append("Installed services")
                    }
                    append(", tap ")
                    withStyle(SpanStyle(color = SeverAccent, fontWeight = FontWeight.SemiBold)) {
                        append("Sever")
                    }
                    append(", toggle it ")
                    withStyle(SpanStyle(color = SeverTextPrimary, fontWeight = FontWeight.SemiBold)) {
                        append("On")
                    }
                    append(", and tap ")
                    withStyle(SpanStyle(color = SeverTextPrimary, fontWeight = FontWeight.SemiBold)) {
                        append("Allow")
                    }
                    append(".")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = SeverTextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(20.dp)
            )
        }
    }
}

@Composable
fun InfoCard(icon: ImageVector, title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SeverIconBadge(
                icon = icon,
                tint = SeverAccent,
                containerColor = SeverAccentMuted,
                size = 48.dp,
                iconSize = 24.dp,
                cornerRadius = 14.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall, color = SeverTextPrimary)
                Spacer(modifier = Modifier.height(3.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = SeverTextSecondary)
            }
        }
    }
}

@Composable
fun Chip(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = SeverAccent,
        shape = CircleShape
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = SeverDark,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun PrivacyFact(icon: ImageVector, text: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = SeverSurface,
        border = BorderStroke(1.dp, SeverBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = SeverAccent, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(14.dp))
            Text(text = text, style = MaterialTheme.typography.bodyMedium, color = SeverTextPrimary)
        }
    }
}

@Composable
fun ProgressBar(currentStep: Int, totalSteps: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..totalSteps) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(if (i <= currentStep) SeverAccent else SeverSurfaceElevated)
            )
        }
    }
}

private fun openAccessibilitySettings(context: Context) {
    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
}

@Preview(showBackground = true, name = "Onboarding Screen 1")
@Composable
private fun OnboardingScreen1Preview() {
    SeverTheme {
        Box(modifier = Modifier.background(SeverBackground).padding(24.dp)) {
            Screen1CoreExplanation()
        }
    }
}

@Preview(showBackground = true, name = "Onboarding Screen 2")
@Composable
private fun OnboardingScreen2Preview() {
    SeverTheme {
        Box(modifier = Modifier.background(SeverBackground).padding(24.dp)) {
            Screen2WhatSeverCanDo()
        }
    }
}

@Preview(showBackground = true, name = "Onboarding Screen 3")
@Composable
private fun OnboardingScreen3Preview() {
    SeverTheme {
        Box(modifier = Modifier.background(SeverBackground).padding(24.dp)) {
            Screen3PrivacyNotice()
        }
    }
}
