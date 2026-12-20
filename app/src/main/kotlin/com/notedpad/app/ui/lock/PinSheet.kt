package com.notedpad.app.ui.lock

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.notedpad.app.ui.components.IosDialogContainer
import com.notedpad.app.ui.components.IosLiquidToggle
import com.notedpad.app.ui.components.IosMotion
import com.notedpad.app.ui.components.IosPillButton
import com.notedpad.app.ui.components.LiquidSurfaceStyle
import com.notedpad.app.ui.theme.NotesIcons
import com.notedpad.app.ui.theme.NotesTheme
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class PinPromptMode {
    SETUP,
    UNLOCK,
    REMOVE_LOCK,
}

@Composable
fun PinDialog(
    mode: PinPromptMode,
    biometricAvailable: Boolean,
    biometricEnabled: Boolean,
    onVerifyPin: (String) -> Boolean,
    onSetupComplete: (pin: String, enableBiometric: Boolean) -> Unit,
    onUnlockSuccess: () -> Unit,
    onRequestBiometric: (() -> Unit)? = null,
    getLockoutSeconds: () -> Int = { 0 },
    onDismiss: () -> Unit,
) {
    val colors = NotesTheme.colors
    val typography = NotesTheme.typography
    val reducedMotion = NotesTheme.reducedMotion
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var enteredPin by remember(mode) { mutableStateOf("") }
    var firstSetupPin by remember(mode) { mutableStateOf<String?>(null) }
    var enableBiometricChoice by remember(mode) { mutableStateOf(biometricAvailable) }
    var errorMessage by remember(mode) { mutableStateOf<String?>(null) }
    val shakeOffset = remember { Animatable(0f) }

    fun triggerError(msg: String) {
        errorMessage = msg
        enteredPin = ""
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (!reducedMotion) {
            scope.launch {
                shakeOffset.snapTo(0f)
                shakeOffset.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.22f, stiffness = 1200f),
                    initialVelocity = -2400f,
                )
            }
        }
    }

    fun onDigitPressed(digit: Char) {
        if (enteredPin.length >= 4) return
        if (mode != PinPromptMode.SETUP) {
            val remaining = getLockoutSeconds()
            if (remaining > 0) {
                triggerError("Too many attempts. Try again in ${remaining}s")
                return
            }
        }
        errorMessage = null
        val next = enteredPin + digit
        enteredPin = next
        if (next.length == 4) {
            when (mode) {
                PinPromptMode.SETUP -> {
                    val first = firstSetupPin
                    if (first == null) {
                        firstSetupPin = next
                        enteredPin = ""
                    } else if (first == next) {
                        onSetupComplete(next, enableBiometricChoice && biometricAvailable)
                    } else {
                        firstSetupPin = null
                        triggerError("Passcodes didn't match. Try again.")
                    }
                }
                PinPromptMode.UNLOCK, PinPromptMode.REMOVE_LOCK -> {
                    if (onVerifyPin(next)) {
                        onUnlockSuccess()
                    } else {
                        val remaining = getLockoutSeconds()
                        val msg = if (remaining > 0) {
                            "Too many attempts. Try again in ${remaining}s"
                        } else {
                            "Incorrect Passcode"
                        }
                        triggerError(msg)
                    }
                }
            }
        }
    }

    val title = when (mode) {
        PinPromptMode.SETUP -> if (firstSetupPin == null) "Set Notes Passcode" else "Confirm Passcode"
        PinPromptMode.UNLOCK -> "Enter Passcode"
        PinPromptMode.REMOVE_LOCK -> "Enter Passcode to Unlock"
    }

    val subtitle = errorMessage ?: when (mode) {
        PinPromptMode.SETUP -> if (firstSetupPin == null) {
            "Create a 4-digit passcode to lock private notes."
        } else {
            "Re-enter your 4-digit passcode."
        }
        PinPromptMode.UNLOCK -> "Unlock to view note content."
        PinPromptMode.REMOVE_LOCK -> "Passcode required to remove lock."
    }

    IosDialogContainer(
        horizontalPadding = 24.dp,
        scrimMaxAlpha = 0.42f,
        onDismiss = onDismiss,
    ) { requestDismiss ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(
                imageVector = NotesIcons.LockClosed,
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.accentGold),
                modifier = Modifier.size(30.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            // Title ("Set" -> "Confirm") and subtitle/error cross-fade instead of snapping.
            AnimatedContent(
                targetState = title,
                transitionSpec = { IosMotion.glassSwap(reducedMotion) },
                label = "PinTitle",
            ) { shownTitle ->
                BasicText(
                    text = shownTitle,
                    style = typography.title2.copy(color = colors.labelPrimary),
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            AnimatedContent(
                targetState = subtitle to (errorMessage != null),
                transitionSpec = {
                    fadeIn(IosMotion.fastFade(reducedMotion)) togetherWith fadeOut(IosMotion.fastExit(reducedMotion))
                },
                label = "PinSubtitle",
            ) { (shownSubtitle, isError) ->
                BasicText(
                    text = shownSubtitle,
                    style = typography.footnote.copy(
                        color = if (isError) colors.destructiveRed else colors.labelSecondary,
                        textAlign = TextAlign.Center,
                    ),
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                repeat(4) { idx ->
                    val filled = idx < enteredPin.length
                    val dotScale by animateFloatAsState(
                        targetValue = if (filled) 1.15f else 0.92f,
                        animationSpec = IosMotion.standardSpring(reducedMotion),
                        label = "PinDotScale",
                    )
                    val dotFill by animateColorAsState(
                        targetValue = if (filled) colors.accentGold else Color.Transparent,
                        animationSpec = IosMotion.fastColorFade(reducedMotion),
                        label = "PinDotColor",
                    )
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .graphicsLayer {
                                if (!reducedMotion) {
                                    scaleX = dotScale
                                    scaleY = dotScale
                                }
                            }
                                    .clip(CircleShape)
                                    .background(dotFill)
                                    .border(
                                        width = 1.6.dp,
                                        color = if (filled) colors.accentGold else colors.labelSecondary,
                                        shape = CircleShape,
                                    ),
                            )
                        }
                    }

                    if (mode == PinPromptMode.SETUP && biometricAvailable) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { enableBiometricChoice = !enableBiometricChoice }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            BasicText(
                                text = "Use Biometric Unlock",
                                style = typography.footnote.copy(
                                    color = colors.labelPrimary,
                                    fontWeight = FontWeight.Medium,
                                ),
                            )
                            IosLiquidToggle(
                                checked = enableBiometricChoice,
                                onCheckedChange = { enableBiometricChoice = it },
                                contentDescription = "Use Biometric Unlock",
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    val rows = listOf(
                        listOf('1', '2', '3'),
                        listOf('4', '5', '6'),
                        listOf('7', '8', '9'),
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                                rows.forEach { rowDigits ->
                            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                rowDigits.forEach { digit ->
                                    KeypadDigitButton(
                                        digit = digit,
                                        onClick = { onDigitPressed(digit) },
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val showBioBtn = mode != PinPromptMode.SETUP &&
                                biometricAvailable &&
                                biometricEnabled &&
                                onRequestBiometric != null

                            if (showBioBtn) {
                                IosPillButton(
                                    onClick = { onRequestBiometric.invoke() },
                                    modifier = Modifier.size(68.dp),
                                    shape = CircleShape,
                                    style = LiquidSurfaceStyle.Clear,
                                ) {
                                    Image(
                                        imageVector = NotesIcons.FaceIdFingerprint,
                                        contentDescription = "Biometric Unlock",
                                        colorFilter = ColorFilter.tint(colors.accentGold),
                                        modifier = Modifier.size(24.dp),
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.size(68.dp))
                            }

                            KeypadDigitButton(
                                digit = '0',
                                onClick = { onDigitPressed('0') },
                            )

                            IosPillButton(
                                onClick = {
                                    if (enteredPin.isNotEmpty()) {
                                        enteredPin = enteredPin.dropLast(1)
                                    }
                                },
                                enabled = enteredPin.isNotEmpty(),
                                modifier = Modifier.size(68.dp),
                                shape = CircleShape,
                                style = LiquidSurfaceStyle.Clear,
                            ) {
                                Image(
                                    imageVector = NotesIcons.Backspace,
                                    contentDescription = "Backspace",
                                    colorFilter = ColorFilter.tint(colors.labelPrimary),
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    BasicText(
                        text = "Cancel",
                        style = typography.headline.copy(color = colors.accentGold),
                        modifier = Modifier
                            .clickable(onClick = requestDismiss)
                            .padding(horizontal = 18.dp, vertical = 6.dp),
                    )
        }
    }
}

@Composable
private fun KeypadDigitButton(
    digit: Char,
    onClick: () -> Unit,
) {
    val colors = NotesTheme.colors
    IosPillButton(
        onClick = onClick,
        modifier = Modifier.size(68.dp),
        shape = CircleShape,
        style = LiquidSurfaceStyle.Clear,
    ) {
        BasicText(
            text = digit.toString(),
            style = NotesTheme.typography.title1.copy(
                color = colors.labelPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}
