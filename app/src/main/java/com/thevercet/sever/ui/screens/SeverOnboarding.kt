package com.thevercet.sever.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.StopScreenShare
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thevercet.sever.R
import com.thevercet.sever.ui.theme.*
import com.thevercet.sever.ui.viewmodel.OnboardingViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeverOnboardingScreen(viewModel: OnboardingViewModel = viewModel()) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val context = LocalContext.current
    val activity = (LocalContext.current as? Activity)

    val nextScreenAction = viewModel::nextScreen
    val prevScreenAction = viewModel::prevScreen

    BackHandler(enabled = currentScreen > 1) {
        prevScreenAction()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(id = R.string.security_protocol_title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    if (currentScreen > 1) {
                        IconButton(onClick = prevScreenAction) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = SeverBackground,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = SeverBackground
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. The content area, which switches between screens
            AnimatedContent(targetState = currentScreen, label = "screen-animation", modifier = Modifier.weight(1f)) { screen ->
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

            // 3. The centralized navigation controls
            if (currentScreen < 4) {
                // "Proceed" button for screens 1, 2, and 3
                Button(
                    onClick = nextScreenAction,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverAccent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = stringResource(id = R.string.proceed_button),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            } else {
                // Final buttons for screen 4
                Button(
                    onClick = { openAccessibilitySettings(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeverAccent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Text(
                        text = "ENABLE SECURITY PROTOCOL",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            ProgressBar(currentStep = currentScreen, totalSteps = 4)
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}


@Composable
private fun Screen1CoreExplanation() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(modifier = Modifier.height(64.dp))
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(SeverAccent.copy(alpha = 0.1f))
                .border(1.dp, SeverAccent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Lock,
                contentDescription = "Lock Icon",
                tint = SeverAccent,
                modifier = Modifier.size(80.dp)
            )
        }
        Spacer(modifier = Modifier.height(30.dp))
        Text(
            text = stringResource(id = R.string.control_activation_required_title),
            style = MaterialTheme.typography.headlineLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                fontFamily = JetbrainsMono,
                fontSize = 22.sp
            )
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = buildAnnotatedString {
                append("Sever monitors app launches in real-time using ")
                withStyle(style = SpanStyle(color = SeverAccent, fontWeight = FontWeight.Bold)) {
                    append("elevated system access")
                }
                append(". This protocol requires mandatory accessibility permissions, similar to enterprise-grade device protection tools, to maintain operational integrity.")
            },
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        )
    }
}

@Composable
private fun Screen2WhatSeverCanDo() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start,
    ) {

        Spacer(modifier = Modifier.height(30.dp))
        Text(
            text = stringResource(id = R.string.what_sever_can_do_title),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Start,
                fontFamily = JetbrainsMono,
                fontSize = 22.sp
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
        InfoCard(
            icon = Icons.Default.TrackChanges,
            title = stringResource(id = R.string.can_do_point_1),
            subtitle = stringResource(id = R.string.can_do_point_1_desc)
        )
        Spacer(modifier = Modifier.height(16.dp))
        InfoCard(
            icon = Icons.Default.Block,
            title = stringResource(id = R.string.can_do_point_2),
            subtitle = stringResource(id = R.string.can_do_point_2_desc)
        )
        Spacer(modifier = Modifier.height(16.dp))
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
        Spacer(modifier = Modifier.height(50.dp))
        Text(
            text = stringResource(id = R.string.privacy_integrity_title),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                fontFamily = JetbrainsMono,
                fontSize = 22.sp
            )
        )
        Spacer(modifier = Modifier.height(24.dp))
        // A Box to allow the Chip to overlap the Icon's background
        Box(contentAlignment = Alignment.Center) {
            // Circular background for the icon
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(SeverAccent.copy(alpha = 0.1f))
                    .border(1.dp, SeverAccent, CircleShape),

                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.PrivacyTip,
                    contentDescription = "Privacy Icon",
                    tint = SeverAccent,
                    modifier = Modifier.size(80.dp)
                )
            }
            Chip(
                label = stringResource(id = R.string.local_only),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 12.dp)
                    .offset(x = 45.dp)
            )
        }

        // Add extra space to account for the overlapping chip
        Spacer(modifier = Modifier.height(36.dp))

        Text(
            text = stringResource(id = R.string.trust_anchor),
            color = SeverAccent,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1F1F))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Use buildAnnotatedString to highlight "entirely"
                Text(
                    text = buildAnnotatedString {
                        append("Sever operates ")
                        withStyle(style = SpanStyle(color = SeverAccent, fontWeight = FontWeight.Bold)) {
                            append("entirely")
                        }
                        append(" on your device")
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(id = R.string.privacy_notice_body),
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        PrivacyFact(icon = Icons.AutoMirrored.Filled.StopScreenShare, text = stringResource(id = R.string.no_screen_content))
        Spacer(modifier = Modifier.height(16.dp))
        PrivacyFact(icon = Icons.Default.KeyboardHide, text = stringResource(id = R.string.no_keystrokes))
        Spacer(modifier = Modifier.height(16.dp))
        PrivacyFact(icon = Icons.Default.CloudOff, text = stringResource(id = R.string.no_personal_data))
    }
}


@Composable
private fun Screen4InstructionalBridge() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Spacer(modifier = Modifier.height(50.dp))
        Text(
            text = "SYSTEM BRIDGE",
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center,
                fontFamily = JetbrainsMono,
                fontSize = 22.sp
            )
        )
        Spacer(modifier = Modifier.height(48.dp))
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(SeverAccent.copy(alpha = 0.1f))
                .border(1.dp, SeverAccent, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Filled.Settings,
                contentDescription = "Settings Icon",
                tint = SeverAccent,
                modifier = Modifier.size(80.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Icon(
            Icons.Default.ArrowDownward,
            contentDescription = "Arrow Down",
            tint = SeverAccent,
            modifier = Modifier.size(32.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(
            color = SeverAccent.copy(alpha = 0.5f),
            thickness = 2.dp,
            modifier = Modifier.width(80.dp)
        )
        Spacer(modifier = Modifier.height(48.dp))
        Text(
            text = buildAnnotatedString {
                append("Next, you'll be taken to your device's Accessibility settings.\n\n")

                append("Scroll to ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("Installed Apps")
                }
                append(" or ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("Installed Services")
                }
                append(".\n")

                append("Find and tap ")
                withStyle(style = SpanStyle(color = SeverAccent, fontWeight = FontWeight.Bold)) {
                    append("Sever")
                }
                append(". Then turn the switch ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("ON")
                }
                append(" and press ")
                withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("Allow")
                }
                append(" to activate Sever.")
            },
            style = MaterialTheme.typography.bodyLarge.copy(
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        )
    }
}

// --- Reusable Components (Unchanged) ---

@Composable
fun InfoCard(icon: ImageVector, title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1F1F1F)
        )
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(
                        color = SeverAccent.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = SeverAccent,
                    modifier = Modifier.size(60.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }

        }
    }
}

@Composable
fun Chip(label: String, modifier: Modifier = Modifier) {
    Box(

        modifier = modifier
            .background(color = SeverAccent, shape = RoundedCornerShape(50))
            .padding(horizontal = 14.dp, vertical = 4.dp)

    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = label, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 10.sp)
        }
    }
}

@Composable
fun PrivacyFact(icon: ImageVector, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color(0xFF1F1F1F), shape = RoundedCornerShape(12.dp))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = SeverAccent, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = text, color = Color.White, fontWeight = FontWeight.Medium)
    }
}


@Composable
fun ProgressBar(currentStep: Int, totalSteps: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..totalSteps) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .background(
                        color = if (i <= currentStep) SeverAccent else Color.DarkGray,
                        shape = RoundedCornerShape(2.dp)
                    )
            )
            if (i < totalSteps) {
                Spacer(modifier = Modifier.width(4.dp))
            }
        }
    }
}


private fun openAccessibilitySettings(context: Context) {
    val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
    context.startActivity(intent)
}

// --- Previews for the Refactored Onboarding Flow ---
@Preview(showBackground = true, backgroundColor = 0xFF121212, name = "Onboarding Screen 1")
@Composable
private fun OnboardingScreen1Preview() {
    SeverTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Screen1CoreExplanation()
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeverAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = stringResource(id = R.string.proceed_button),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            ProgressBar(currentStep = 1, totalSteps = 4)
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212, name = "Onboarding Screen 2")
@Composable
private fun OnboardingScreen2Preview() {
    SeverTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Screen2WhatSeverCanDo()
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeverAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = stringResource(id = R.string.proceed_button),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            ProgressBar(currentStep = 2, totalSteps = 4)
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212, name = "Onboarding Screen 3")
@Composable
private fun OnboardingScreen3Preview() {
    SeverTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Screen3PrivacyNotice()
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeverAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = stringResource(id = R.string.proceed_button),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            ProgressBar(currentStep = 3, totalSteps = 4)
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212, name = "Onboarding Screen 4")
@Composable
private fun OnboardingScreen4Preview() {
    SeverTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Screen4InstructionalBridge()
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeverAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = "ENABLE SECURITY PROTOCOL",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            ProgressBar(currentStep = 4, totalSteps = 4)
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}