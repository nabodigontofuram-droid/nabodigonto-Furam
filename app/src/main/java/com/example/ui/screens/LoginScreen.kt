package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.BanglaUtils
import com.example.ui.MainUiState
import com.example.ui.theme.AlertRed
import com.example.ui.theme.AlertRedBorder
import com.example.ui.theme.AlertRedLight
import com.example.ui.theme.CardSurface
import com.example.ui.theme.Dawn
import com.example.ui.theme.DawnLight
import com.example.ui.theme.Hairline
import com.example.ui.theme.Ink
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkSoft
import com.example.ui.theme.Paddy
import com.example.ui.theme.PaddyBorder
import com.example.ui.theme.PaddyDark
import com.example.ui.theme.PaddyLight
import com.example.ui.theme.Paper

@Composable
fun LoginScreen(
    uiState: MainUiState,
    onLogin: (memberId: String, pin: String) -> Unit,
    onSaveServerUrl: (String) -> Unit,
    onTestServer: (String) -> Unit,
    onClearError: () -> Unit,
    onClearPing: () -> Unit,
) {
    var memberId by rememberSaveable(uiState.lastMemberId) { mutableStateOf(uiState.lastMemberId) }
    var pin by rememberSaveable { mutableStateOf("") }
    var pinVisible by rememberSaveable { mutableStateOf(false) }
    var showServerDialog by rememberSaveable { mutableStateOf(false) }
    val isServerConfigured = BanglaUtils.isSafeAppsScriptUrl(uiState.scriptUrl)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Dark Ink Hero with Half-Sun Sunrise Illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(316.dp)
                    .background(InkDeep)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_dawn_hero),
                    contentDescription = "নবদিগন্ত সূর্যোদয়",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )

                // Soft vertical vignette for crisp white typography
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    InkDeep.copy(alpha = 0.72f),
                                    Ink.copy(alpha = 0.30f),
                                    InkDeep.copy(alpha = 0.55f),
                                )
                            )
                        )
                )

                // Crisp top-right server settings button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = {
                            onClearPing()
                            showServerDialog = true
                        },
                        shape = RoundedCornerShape(999.dp),
                        color = if (isServerConfigured) Paddy.copy(alpha = 0.85f) else Dawn.copy(alpha = 0.92f),
                        modifier = Modifier.testTag("server_status_chip"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = if (isServerConfigured) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                                contentDescription = null,
                                tint = if (isServerConfigured) Color.White else InkDeep,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (isServerConfigured) "সার্ভার সংযুক্ত" else "সার্ভার সেটআপ করুন",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isServerConfigured) Color.White else InkDeep,
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            onClearPing()
                            showServerDialog = true
                        },
                        modifier = Modifier.testTag("server_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "সার্ভার সেটিংস",
                            tint = Color.White,
                        )
                    }
                }

                // Centered emblem & title
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(top = 18.dp, start = 24.dp, end = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Golden half-sun vector badge over deep ink circle
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Ink.copy(alpha = 0.78f))
                            .border(2.dp, Dawn.copy(alpha = 0.78f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.size(50.dp)) {
                            val centerX = size.width / 2f
                            val horizonY = size.height * 0.68f
                            val sunRadius = size.width * 0.28f
                            drawArc(
                                color = Dawn,
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = true,
                                topLeft = Offset(centerX - sunRadius, horizonY - sunRadius),
                                size = Size(sunRadius * 2, sunRadius * 2),
                            )
                            drawArc(
                                color = Dawn.copy(alpha = 0.45f),
                                startAngle = 195f,
                                sweepAngle = 150f,
                                useCenter = false,
                                topLeft = Offset(centerX - sunRadius * 1.45f, horizonY - sunRadius * 1.45f),
                                size = Size(sunRadius * 2.9f, sunRadius * 2.9f),
                                style = Stroke(width = 3f),
                            )
                            drawLine(
                                color = Paddy,
                                start = Offset(size.width * 0.08f, horizonY + 4f),
                                end = Offset(size.width * 0.92f, horizonY + 4f),
                                strokeWidth = 5f,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "নবদিগন্ত ফোরাম",
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "সদস্যদের হিসাব ও তথ্য",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Overlapping crisp login card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
                    .padding(horizontal = 20.dp)
                    .offset(y = (-34).dp),
                shape = RoundedCornerShape(24.dp),
                color = CardSurface,
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, Hairline),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column {
                        Text(
                            text = "সদস্য লগইন",
                            style = MaterialTheme.typography.titleLarge,
                            color = Ink,
                        )
                        Text(
                            text = "আপনার সদস্য আইডি এবং ৬ সংখ্যার গোপন পিন দিন",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted,
                        )
                    }

                    AnimatedVisibility(visible = !isServerConfigured) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DawnLight,
                            border = BorderStroke(1.dp, Dawn.copy(alpha = 0.45f)),
                            onClick = {
                                onClearPing()
                                showServerDialog = true
                            },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = null,
                                    tint = Dawn,
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = "Google Apps Script Web App URL যুক্ত করতে এখানে ট্যাপ করুন।",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = Ink,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = memberId,
                        onValueChange = {
                            memberId = it.uppercase().filter { ch -> ch.isLetterOrDigit() || ch == '-' }
                            onClearError()
                        },
                        label = { Text("সদস্য আইডি") },
                        placeholder = { Text("যেমন: NF-001") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Badge, contentDescription = null, tint = Paddy)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Next,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Paddy,
                            unfocusedBorderColor = Hairline,
                            focusedLabelColor = Paddy,
                            cursorColor = Paddy,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("member_id_input"),
                    )

                    OutlinedTextField(
                        value = pin,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(6)
                            pin = digits
                            onClearError()
                        },
                        label = { Text("৬ সংখ্যার পিন") },
                        placeholder = { Text("••••••") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = Paddy)
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { pinVisible = !pinVisible },
                                modifier = Modifier.testTag("toggle_pin_visibility"),
                            ) {
                                Icon(
                                    imageVector = if (pinVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = if (pinVisible) "পিন লুকান" else "পিন দেখুন",
                                    tint = InkMuted,
                                )
                            }
                        },
                        visualTransformation = if (pinVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.NumberPassword,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { if (!uiState.isBusy) onLogin(memberId, pin) }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Paddy,
                            unfocusedBorderColor = Hairline,
                            focusedLabelColor = Paddy,
                            cursorColor = Paddy,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pin_input"),
                    )

                    AnimatedVisibility(visible = !uiState.loginError.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = AlertRedLight,
                            border = BorderStroke(1.dp, AlertRedBorder),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = AlertRed,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = uiState.loginError.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AlertRed,
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onLogin(memberId, pin) },
                        enabled = !uiState.isBusy,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Paddy,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_button"),
                    ) {
                        if (uiState.isBusy) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("যাচাই করা হচ্ছে...")
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Login,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "প্রবেশ করুন",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        }
                    }
                }
            }

            // Security footer note
            Text(
                text = "SHA-256 পিন সুরক্ষা · ৫ বার ভুল পিনে ১৫ মিনিট লক · ৬ ঘণ্টা সেশন",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .offset(y = (-16).dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showServerDialog) {
        ServerSettingsDialog(
            currentUrl = uiState.scriptUrl,
            isPinging = uiState.isPinging,
            pingStatus = uiState.pingStatus,
            pingSuccess = uiState.pingSuccess,
            onDismiss = { showServerDialog = false },
            onTest = onTestServer,
            onSave = {
                onSaveServerUrl(it)
                showServerDialog = false
            },
        )
    }
}

@Composable
fun ServerSettingsDialog(
    currentUrl: String,
    isPinging: Boolean,
    pingStatus: String?,
    pingSuccess: Boolean?,
    onDismiss: () -> Unit,
    onTest: (String) -> Unit,
    onSave: (String) -> Unit,
) {
    var draftUrl by remember(currentUrl) { mutableStateOf(currentUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        titleContentColor = Ink,
        title = {
            Text(
                text = "সার্ভার সেটিংস",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "আপনার ডিপ্লয় করা Google Apps Script Web App URL পেস্ট করুন (যেমন: https://script.google.com/macros/s/.../exec)।",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                )
                OutlinedTextField(
                    value = draftUrl,
                    onValueChange = { draftUrl = it },
                    label = { Text("Apps Script URL") },
                    placeholder = { Text("https://script.google.com/macros/s/...") },
                    singleLine = false,
                    maxLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Paddy,
                        unfocusedBorderColor = Hairline,
                        focusedLabelColor = Paddy,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("script_url_input"),
                )

                if (!pingStatus.isNullOrBlank()) {
                    val isOk = pingSuccess == true
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isOk) PaddyLight else AlertRedLight,
                        border = BorderStroke(1.dp, if (isOk) PaddyBorder else AlertRedBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = if (isOk) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = if (isOk) PaddyDark else AlertRed,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = pingStatus,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isOk) PaddyDark else AlertRed,
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { onTest(draftUrl) },
                    enabled = !isPinging && draftUrl.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("ping_server_button"),
                ) {
                    if (isPinging) {
                        CircularProgressIndicator(
                            color = Paddy,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("পরীক্ষা হচ্ছে...")
                    } else {
                        Text("সংযোগ পরীক্ষা করুন")
                    }
                }

                if (draftUrl.trim() != com.example.core.AppConfig.WEB_APP_URL) {
                    TextButton(
                        onClick = { draftUrl = com.example.core.AppConfig.WEB_APP_URL },
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("reset_default_url_button"),
                    ) {
                        Text("ডিফল্ট লাইভ URL ব্যবহার করুন", color = Paddy)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(draftUrl) },
                enabled = draftUrl.isBlank() || BanglaUtils.isSafeAppsScriptUrl(draftUrl),
                colors = ButtonDefaults.buttonColors(containerColor = Paddy),
                modifier = Modifier.testTag("save_server_url_button"),
            ) {
                Text("সংরক্ষণ করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("বাতিল", color = InkMuted)
            }
        },
    )
}
