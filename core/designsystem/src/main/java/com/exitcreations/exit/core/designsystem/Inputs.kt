package com.exitcreations.exit.core.designsystem

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun ExitTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    error: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    dark: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var isFocused by remember { mutableStateOf(false) }
    val roleColors = LocalRoleColors.current

    val labelColor = if (error != null) ExitColors.Danger
    else if (dark) ExitColors.PineTextMuted else ExitColors.Muted

    val underlineColor = if (error != null) ExitColors.Danger
    else if (isFocused) roleColors.accent
    else if (dark) ExitColors.PineBorder else ExitColors.Line

    val textColor = if (dark) ExitColors.White else ExitColors.Night
    val placeholderColor = if (dark) ExitColors.PineTextMuted else ExitColors.Muted

    Column(modifier = modifier.fillMaxWidth()) {
        if (!label.isNullOrEmpty()) {
            Text(
                text = label.uppercase(),
                style = ExitTypography.FieldLabel.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                color = labelColor,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = if (dark) ExitColors.PineTextMuted else ExitColors.Muted,
                        modifier = Modifier
                            .size(20.dp)
                            .padding(end = 6.dp)
                    )
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty() && !placeholder.isNullOrEmpty()) {
                        Text(
                            text = placeholder,
                            style = ExitTypography.Body,
                            color = placeholderColor
                        )
                    }

                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        singleLine = singleLine,
                        textStyle = ExitTypography.BodyMedium.copy(color = textColor, fontSize = 17.sp),
                        cursorBrush = SolidColor(roleColors.accent),
                        visualTransformation = visualTransformation,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                    )
                }

                if (trailingIcon != null) {
                    trailingIcon()
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(ExitDimens.InputUnderlineThickness)
                .background(underlineColor)
        )

        if (!error.isNullOrEmpty()) {
            Text(
                text = error,
                style = ExitTypography.Body.copy(fontWeight = FontWeight.Normal),
                color = ExitColors.Danger,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "PASSWORD",
    placeholder: String? = "Enter password",
    error: String? = null,
    dark: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Password,
        imeAction = ImeAction.Done
    ),
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    var passwordVisible by remember { mutableStateOf(false) }

    ExitTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        label = label,
        placeholder = placeholder,
        error = error,
        dark = dark,
        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        trailingIcon = {
            Icon(
                imageVector = if (passwordVisible) ExitIcons.EyeOff else ExitIcons.Eye,
                contentDescription = "Toggle password visibility",
                tint = if (dark) ExitColors.PineTextMuted else ExitColors.Muted,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { passwordVisible = !passwordVisible }
            )
        }
    )
}

@Composable
fun ExitSelect(
    selectedText: String,
    options: List<String>,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "Select an option",
    dark: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.clickable { expanded = true }) {
            ExitTextField(
                value = selectedText,
                onValueChange = {},
                enabled = false,
                label = label,
                placeholder = placeholder,
                dark = dark,
                trailingIcon = {
                    Icon(
                        imageVector = ExitIcons.ChevronDown,
                        contentDescription = "Expand dropdown",
                        tint = if (dark) ExitColors.PineTextMuted else ExitColors.Muted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(if (dark) ExitColors.Pine else ExitColors.White)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = option,
                            style = ExitTypography.BodyMedium,
                            color = if (dark) ExitColors.White else ExitColors.Night
                        )
                    },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun OtpInput(
    otpValue: String,
    onOtpChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 4,
    dark: Boolean = true,
    isError: Boolean = false
) {
    val focusRequesters = remember { List(length) { FocusRequester() } }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(isError) {
        if (isError) {
            shakeOffset.animateTo(10f, animationSpec = tween(50))
            shakeOffset.animateTo(-10f, animationSpec = tween(50))
            shakeOffset.animateTo(6f, animationSpec = tween(50))
            shakeOffset.animateTo(-6f, animationSpec = tween(50))
            shakeOffset.animateTo(0f, animationSpec = tween(50))
        }
    }

    val boxBg = if (dark) ExitColors.Pine else ExitColors.Soft
    val textColor = if (dark) ExitColors.White else ExitColors.Night
    val borderColor = if (isError) ExitColors.Danger
    else if (dark) ExitColors.PineBorder else ExitColors.Line

    Row(
        modifier = modifier
            .offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until length) {
            val char = otpValue.getOrNull(i)?.toString() ?: ""

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(ExitShapes.CardShape)
                    .background(boxBg)
                    .border(1.dp, borderColor, ExitShapes.CardShape),
                contentAlignment = Alignment.Center
            ) {
                BasicTextField(
                    value = char,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        if (digits.isNotEmpty()) {
                            val newChar = digits.last().toString()
                            val chars = otpValue.toCharArray().toMutableList()
                            while (chars.size < length) chars.add(' ')
                            chars[i] = newChar.first()
                            val newOtp = chars.joinToString("").trimEnd()
                            onOtpChange(newOtp)

                            if (i < length - 1) {
                                focusRequesters[i + 1].requestFocus()
                            }
                        } else if (input.isEmpty()) {
                            val chars = otpValue.toCharArray().toMutableList()
                            if (i < chars.size) {
                                chars[i] = ' '
                                val newOtp = chars.joinToString("").trimEnd()
                                onOtpChange(newOtp)
                            }
                        }
                    },
                    textStyle = ExitTypography.FareDisplay.copy(
                        fontSize = 28.sp,
                        textAlign = TextAlign.Center,
                        color = textColor
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = if (i == length - 1) ImeAction.Done else ImeAction.Next
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequesters[i])
                        .onKeyEvent { keyEvent ->
                            if (keyEvent.key == Key.Backspace && char.isEmpty() && i > 0) {
                                focusRequesters[i - 1].requestFocus()
                                true
                            } else {
                                false
                            }
                        }
                )
            }
        }
    }
}

@Composable
fun ExitToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExitShapes.CardShape)
            .background(ExitColors.White)
            .border(1.dp, ExitColors.Line, ExitShapes.CardShape)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = ExitTypography.CardTitle.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = ExitTypography.MonoSmall,
                color = ExitColors.Muted
            )
        }
        Spacer(modifier = Modifier.width(12.dp))

        val trackColor = if (checked) ExitColors.Acid else Color(0xFFDCE3DF)
        val knobColor = if (checked) ExitColors.Night else ExitColors.White
        val knobAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart

        Box(
            modifier = Modifier
                .size(width = 46.dp, height = 26.dp)
                .clip(CircleShape)
                .background(trackColor)
                .padding(3.dp),
            contentAlignment = knobAlignment
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(knobColor)
            )
        }
    }
}
