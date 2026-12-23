package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import com.example.service.MentorPinManager
import com.example.service.reauthenticateWithGoogle
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusGapBg
import com.example.ui.theme.StatusGapBorder
import com.example.ui.theme.StatusGapRed
import com.example.ui.theme.SurfaceVariantLight
import com.example.ui.theme.SurfaceWhite
import com.example.viewmodel.PinModalMode
import com.example.viewmodel.PinModalState
import kotlin.math.roundToInt

/**
 * Light-Mode 4-Digit Mentor PIN Modal supporting:
 * - First-time 2-step PIN creation (Setup -> Confirm)
 * - Fast 4-digit unlock with auto-check & 5-attempt / 60s persistent lockout
 * - 3-step Change PIN (Current -> New -> Confirm)
 * - Forgot PIN recovery gated by Google re-authentication or exact account email match
 * - Both touch-friendly 0-9 virtual keypad and physical keyboard (0-9, Backspace, Esc)
 */
@Composable
fun MentorPinDialog(
    state: PinModalState,
    userEmail: String,
    onDismiss: () -> Unit,
    onSubmitUnlockPin: (String) -> Unit,
    onSubmitNewPin: (newPin: String, fromChangeFlow: Boolean) -> Unit,
    onVerifyOldPin: (String) -> Boolean,
    onOpenForgotPin: () -> Unit,
    onVerifyEmailReset: (String) -> Boolean,
    onGoogleReauthSuccess: () -> Unit,
    onClearError: () -> Unit
) {
    if (state.mode == PinModalMode.HIDDEN) return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    // Internal step state reset whenever modal mode changes
    // SETUP_NEW: step 0 = enter new, step 1 = confirm new
    // CHANGE_PIN: step 0 = verify current, step 1 = enter new, step 2 = confirm new
    var step by remember(state.mode) { mutableIntStateOf(0) }
    var currentInput by remember(state.mode) { mutableStateOf("") }
    var firstNewPin by remember(state.mode) { mutableStateOf("") }
    var localError by remember(state.mode) { mutableStateOf<String?>(null) }
    var localShakeNonce by remember(state.mode) { mutableIntStateOf(0) }

    // Forgot PIN states
    var emailInput by remember(state.mode) { mutableStateOf("") }
    var googleReauthLoading by remember(state.mode) { mutableStateOf(false) }
    var googleReauthError by remember(state.mode) { mutableStateOf<String?>(null) }

    val shakeOffset = remember { Animatable(0f) }
    val combinedShake = state.shakeNonce + localShakeNonce
    LaunchedEffect(combinedShake) {
        if (combinedShake > 0) {
            currentInput = ""
            val deltas = listOf(-14f, 14f, -10f, 10f, -6f, 6f, 0f)
            deltas.forEach { target ->
                shakeOffset.animateTo(target, animationSpec = tween(durationMillis = 42))
            }
        }
    }

    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(state.mode) {
        if (state.mode != PinModalMode.FORGOT_PIN_REAUTH) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    val isLockedOut = state.lockoutSecondsRemaining > 0 &&
        (state.mode == PinModalMode.VERIFY_UNLOCK || (state.mode == PinModalMode.CHANGE_PIN && step == 0))

    fun handleFourDigitsComplete(digits: String) {
        when (state.mode) {
            PinModalMode.VERIFY_UNLOCK -> {
                onSubmitUnlockPin(digits)
            }
            PinModalMode.SETUP_NEW -> {
                if (step == 0) {
                    firstNewPin = digits
                    currentInput = ""
                    localError = null
                    step = 1
                } else {
                    if (digits == firstNewPin) {
                        localError = null
                        onSubmitNewPin(digits, false)
                    } else {
                        localError = "Mã PIN xác nhận chưa khớp. Vui lòng nhập lại bước xác nhận."
                        localShakeNonce += 1
                    }
                }
            }
            PinModalMode.CHANGE_PIN -> {
                when (step) {
                    0 -> {
                        val validOld = onVerifyOldPin(digits)
                        if (validOld) {
                            currentInput = ""
                            localError = null
                            step = 1
                        } else {
                            currentInput = ""
                        }
                    }
                    1 -> {
                        firstNewPin = digits
                        currentInput = ""
                        localError = null
                        step = 2
                    }
                    else -> {
                        if (digits == firstNewPin) {
                            localError = null
                            onSubmitNewPin(digits, true)
                        } else {
                            localError = "Mã PIN mới xác nhận chưa khớp. Vui lòng nhập lại."
                            localShakeNonce += 1
                        }
                    }
                }
            }
            else -> Unit
        }
    }

    fun appendDigit(digit: Char) {
        if (isLockedOut || state.isSaving || state.mode == PinModalMode.FORGOT_PIN_REAUTH) return
        if (currentInput.length >= MentorPinManager.PIN_LENGTH) return
        localError = null
        onClearError()
        val updated = currentInput + digit
        currentInput = updated
        if (updated.length == MentorPinManager.PIN_LENGTH) {
            handleFourDigitsComplete(updated)
        }
    }

    fun deleteDigit() {
        if (isLockedOut || state.isSaving || currentInput.isEmpty()) return
        currentInput = currentInput.dropLast(1)
    }

    val titleText = when (state.mode) {
        PinModalMode.SETUP_NEW -> if (step == 0) "Tạo mã PIN Người kèm" else "Xác nhận mã PIN mới"
        PinModalMode.VERIFY_UNLOCK -> "Nhập mã PIN Người kèm"
        PinModalMode.CHANGE_PIN -> when (step) {
            0 -> "Đổi mã PIN — Bước 1/3"
            1 -> "Đổi mã PIN — Bước 2/3"
            else -> "Đổi mã PIN — Bước 3/3"
        }
        PinModalMode.FORGOT_PIN_REAUTH -> "Khôi phục mã PIN Người kèm"
        PinModalMode.HIDDEN -> ""
    }

    val subtitleText = when (state.mode) {
        PinModalMode.SETUP_NEW -> if (step == 0) {
            "Thiết lập 4 chữ số bí mật để khóa đáp án, chỉnh điểm & giáo án dạy bù."
        } else {
            "Nhập lại 4 chữ số vừa tạo để xác nhận khớp."
        }
        PinModalMode.VERIFY_UNLOCK -> "Nhập 4 chữ số để mở khóa quyền Người kèm cho phiên học này."
        PinModalMode.CHANGE_PIN -> when (step) {
            0 -> "Nhập mã PIN hiện tại (4 chữ số) để xác nhận quyền sở hữu."
            1 -> "Nhập mã PIN mới gồm 4 chữ số."
            else -> "Nhập lại mã PIN mới để xác nhận khớp."
        }
        PinModalMode.FORGOT_PIN_REAUTH -> "Cần xác thực lại chủ tài khoản Google trước khi đặt mã PIN mới."
        PinModalMode.HIDDEN -> ""
    }

    val displayedError = localError ?: googleReauthError ?: state.errorMessage

    Dialog(
        onDismissRequest = { if (!state.isSaving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .widthIn(max = 400.dp)
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .focusable()
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        if (keyEvent.key == Key.Escape) {
                            if (!state.isSaving) onDismiss()
                            return@onPreviewKeyEvent true
                        }
                        if (state.mode != PinModalMode.FORGOT_PIN_REAUTH) {
                            val digit = mapKeyToDigit(keyEvent.key)
                            if (digit != null) {
                                appendDigit(digit)
                                return@onPreviewKeyEvent true
                            }
                            if (keyEvent.key == Key.Backspace) {
                                deleteDigit()
                                return@onPreviewKeyEvent true
                            }
                        }
                    }
                    false
                }
                .testTag("mentor_pin_dialog"),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceWhite,
            border = BorderStroke(1.dp, BorderHairline),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header row with icon & close button (48dp touch target)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(EmeraldContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when (state.mode) {
                                PinModalMode.FORGOT_PIN_REAUTH -> Icons.Rounded.LockReset
                                PinModalMode.CHANGE_PIN -> Icons.Rounded.Key
                                else -> Icons.Rounded.Lock
                            },
                            contentDescription = null,
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { if (!state.isSaving) onDismiss() },
                        modifier = Modifier.testTag("pin_dialog_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Đóng cửa sổ mã PIN",
                            tint = InkSecondary
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(18.dp))

                if (state.mode == PinModalMode.FORGOT_PIN_REAUTH) {
                    ForgotPinReauthContent(
                        userEmail = userEmail,
                        emailInput = emailInput,
                        onEmailInputChange = {
                            emailInput = it
                            localError = null
                            googleReauthError = null
                            onClearError()
                        },
                        googleReauthLoading = googleReauthLoading,
                        displayedError = displayedError,
                        onGoogleReauthClick = {
                            googleReauthError = null
                            googleReauthLoading = true
                            reauthenticateWithGoogle(
                                context = context,
                                credentialManager = credentialManager,
                                onSuccess = {
                                    googleReauthLoading = false
                                    onGoogleReauthSuccess()
                                },
                                onError = { msg ->
                                    googleReauthLoading = false
                                    googleReauthError = msg
                                },
                                scope = scope,
                                onCancelled = { googleReauthLoading = false }
                            )
                        },
                        onVerifyEmailClick = {
                            onVerifyEmailReset(emailInput)
                        }
                    )
                } else {
                    // 4 Masked PIN Dots with Shake Animation
                    Row(
                        modifier = Modifier
                            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                            .testTag("pin_dots_row"),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(MentorPinManager.PIN_LENGTH) { idx ->
                            val filled = idx < currentInput.length
                            val dotBorder = when {
                                isLockedOut || !displayedError.isNullOrBlank() -> StatusGapRed
                                filled -> EmeraldPrimary
                                else -> BorderStrong
                            }
                            Surface(
                                modifier = Modifier.size(44.dp),
                                shape = CircleShape,
                                color = if (filled) EmeraldContainer else SurfaceVariantLight,
                                border = BorderStroke(if (filled) 2.dp else 1.5.dp, dotBorder)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (filled) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .background(EmeraldPrimary, CircleShape)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Lockout Countdown or Error Feedback Banner
                    if (isLockedOut) {
                        Surface(
                            color = StatusGapBg,
                            border = BorderStroke(1.dp, StatusGapBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pin_lockout_banner")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Tạm khóa nhập PIN do sai 5 lần liên tiếp",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StatusGapRed,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = String.format("Thử lại sau 00:%02d", state.lockoutSecondsRemaining),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = StatusGapRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else if (!displayedError.isNullOrBlank()) {
                        Surface(
                            color = StatusGapBg,
                            border = BorderStroke(1.dp, StatusGapBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = displayedError,
                                style = MaterialTheme.typography.bodySmall,
                                color = StatusGapRed,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    } else if (state.isSaving) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = "Đang mã hóa SHA-256 & đồng bộ...",
                                style = MaterialTheme.typography.bodySmall,
                                color = EmeraldPrimary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    } else {
                        Spacer(Modifier.height(20.dp))
                    }

                    Spacer(Modifier.height(14.dp))

                    // Touch-friendly 0–9 Virtual Keypad
                    NumericPinKeypad(
                        enabled = !isLockedOut && !state.isSaving,
                        onDigitClick = { appendDigit(it) },
                        onBackspaceClick = { deleteDigit() },
                        onClearClick = {
                            if (!isLockedOut && !state.isSaving) {
                                currentInput = ""
                                localError = null
                                onClearError()
                            }
                        }
                    )

                    // Forgot PIN link (available in Verify Unlock & Change PIN step 0)
                    if (state.mode == PinModalMode.VERIFY_UNLOCK ||
                        (state.mode == PinModalMode.CHANGE_PIN && step == 0)
                    ) {
                        Spacer(Modifier.height(8.dp))
                        TextButton(
                            onClick = onOpenForgotPin,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("pin_forgot_button")
                        ) {
                            Text(
                                text = "Quên mã PIN?",
                                style = MaterialTheme.typography.labelLarge,
                                color = EmeraldPrimary
                            )
                        }
                    }

                    // Step back link when confirming step 2
                    if ((state.mode == PinModalMode.SETUP_NEW && step == 1) ||
                        (state.mode == PinModalMode.CHANGE_PIN && step == 2)
                    ) {
                        Spacer(Modifier.height(6.dp))
                        TextButton(
                            onClick = {
                                step -= 1
                                currentInput = ""
                                firstNewPin = ""
                                localError = null
                            },
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(
                                text = "Nhập lại mã PIN mới từ đầu",
                                style = MaterialTheme.typography.labelMedium,
                                color = InkSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumericPinKeypad(
    enabled: Boolean,
    onDigitClick: (Char) -> Unit,
    onBackspaceClick: () -> Unit,
    onClearClick: () -> Unit
) {
    val rows = listOf(
        listOf('1', '2', '3'),
        listOf('4', '5', '6'),
        listOf('7', '8', '9')
    )
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { rowDigits ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowDigits.forEach { digit ->
                    KeypadDigitButton(
                        digit = digit,
                        enabled = enabled,
                        onClick = { onDigitClick(digit) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        // Bottom row: Clear | 0 | Backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                onClick = onClearClick,
                enabled = enabled,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("pin_key_clear"),
                shape = RoundedCornerShape(14.dp),
                color = SurfaceVariantLight,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Xóa hết",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (enabled) InkSecondary else InkSecondary.copy(alpha = 0.4f),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            KeypadDigitButton(
                digit = '0',
                enabled = enabled,
                onClick = { onDigitClick('0') },
                modifier = Modifier.weight(1f)
            )
            Surface(
                onClick = onBackspaceClick,
                enabled = enabled,
                modifier = Modifier
                    .weight(1f)
                    .height(54.dp)
                    .testTag("pin_key_backspace"),
                shape = RoundedCornerShape(14.dp),
                color = SurfaceVariantLight,
                border = BorderStroke(1.dp, BorderHairline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = "Xóa 1 chữ số",
                        tint = if (enabled) InkPrimary else InkSecondary.copy(alpha = 0.4f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KeypadDigitButton(
    digit: Char,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(54.dp)
            .testTag("pin_key_$digit"),
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) SurfaceWhite else SurfaceVariantLight,
        border = BorderStroke(1.dp, if (enabled) BorderHairline else BorderHairline.copy(alpha = 0.5f)),
        shadowElevation = if (enabled) 1.dp else 0.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = JetBrainsMonoFontFamily,
                color = if (enabled) InkPrimary else InkSecondary.copy(alpha = 0.4f),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun ForgotPinReauthContent(
    userEmail: String,
    emailInput: String,
    onEmailInputChange: (String) -> Unit,
    googleReauthLoading: Boolean,
    displayedError: String?,
    onGoogleReauthClick: () -> Unit,
    onVerifyEmailClick: () -> Unit
) {
    val maskedEmail = remember(userEmail) { maskEmailAddress(userEmail) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!displayedError.isNullOrBlank()) {
            Surface(
                color = StatusGapBg,
                border = BorderStroke(1.dp, StatusGapBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = displayedError,
                    style = MaterialTheme.typography.bodySmall,
                    color = StatusGapRed,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }

        // Primary: Real Firebase Google Re-Authentication
        Button(
            onClick = onGoogleReauthClick,
            enabled = !googleReauthLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("pin_reset_google_reauth_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EmeraldPrimary,
                contentColor = Color.White
            )
        ) {
            if (googleReauthLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
                Spacer(Modifier.width(8.dp))
                Text("Đang xác thực Google...")
            } else {
                Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Xác thực lại với Google", style = MaterialTheme.typography.labelLarge)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderHairline)
            Text(
                text = "  hoặc nhập đúng Email  ",
                style = MaterialTheme.typography.labelSmall,
                color = InkSecondary
            )
            HorizontalDivider(modifier = Modifier.weight(1f), color = BorderHairline)
        }

        if (maskedEmail.isNotBlank()) {
            Text(
                text = "Gợi ý tài khoản chủ: $maskedEmail",
                style = MaterialTheme.typography.bodySmall,
                color = InkSecondary
            )
        }

        OutlinedTextField(
            value = emailInput,
            onValueChange = onEmailInputChange,
            label = { Text("Nhập chính xác địa chỉ Email Google") },
            leadingIcon = {
                Icon(Icons.Rounded.Email, contentDescription = null, tint = InkSecondary)
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pin_reset_email_input"),
            shape = RoundedCornerShape(12.dp)
        )

        OutlinedButton(
            onClick = onVerifyEmailClick,
            enabled = emailInput.isNotBlank() && !googleReauthLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("pin_reset_email_verify_button"),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, EmeraldPrimary),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary)
        ) {
            Text("Xác nhận Email để đặt lại PIN", style = MaterialTheme.typography.labelLarge)
        }
    }
}

private fun maskEmailAddress(email: String): String {
    val trimmed = email.trim()
    val atIdx = trimmed.indexOf('@')
    if (atIdx <= 1) return ""
    val local = trimmed.substring(0, atIdx)
    val domain = trimmed.substring(atIdx)
    val first = local.first()
    val last = local.last()
    return "$first****$last$domain"
}

private fun mapKeyToDigit(key: Key): Char? = when (key) {
    Key.Zero, Key.NumPad0 -> '0'
    Key.One, Key.NumPad1 -> '1'
    Key.Two, Key.NumPad2 -> '2'
    Key.Three, Key.NumPad3 -> '3'
    Key.Four, Key.NumPad4 -> '4'
    Key.Five, Key.NumPad5 -> '5'
    Key.Six, Key.NumPad6 -> '6'
    Key.Seven, Key.NumPad7 -> '7'
    Key.Eight, Key.NumPad8 -> '8'
    Key.Nine, Key.NumPad9 -> '9'
    else -> null
}
