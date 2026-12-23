package com.example.ui.components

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dialpad
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.VillaStopRepository
import com.example.ui.theme.VillaDropThemeTokens
import kotlinx.coroutines.delay

@Composable
fun QuickEntryBar(
    value: String,
    isTextKeyboard: Boolean,
    onValueChange: (String) -> Unit,
    onToggleKeyboardMode: () -> Unit,
    onSubmit: () -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
) {
    val inputCd = stringResource(R.string.input_content_desc)
    val canSubmit = VillaStopRepository.normalizeEntry(value) != null
    val keyboardController = LocalSoftwareKeyboardController.current
    val extraColors = VillaDropThemeTokens.extraColors

    // Track explicit toggle taps so toggling ABC <-> 123 re-opens the IME with the new layout.
    var keyboardToggleCount by remember { mutableStateOf(0) }

    LaunchedEffect(keyboardToggleCount) {
        if (keyboardToggleCount > 0) {
            delay(40L)
            focusRequester.requestFocus()
            keyboardController?.show()
        }
    }

    LiquidGlassSurface(
        shape = RoundedCornerShape(30.dp),
        shadowElevation = 14.dp,
        borderWidth = 1.35.dp,
        cornerRadiusForSheen = 30.dp,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
        ) {
            // Mode switch pill: defaults to Numbers (123); tap to switch to Words (ABC)
            val modeDesc = stringResource(
                if (isTextKeyboard) {
                    R.string.switch_to_number_keyboard_desc
                } else {
                    R.string.switch_to_text_keyboard_desc
                }
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(54.dp)
                    .width(52.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        if (isTextKeyboard) {
                            MaterialTheme.colorScheme.primary.copy(alpha = if (extraColors.isDark) 0.30f else 0.16f)
                        } else {
                            if (extraColors.isDark) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.58f)
                        }
                    )
                    .border(
                        width = 1.dp,
                        color = if (isTextKeyboard) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        } else {
                            extraColors.glassRimTop.copy(alpha = 0.72f)
                        },
                        shape = RoundedCornerShape(18.dp),
                    )
                    .semantics { contentDescription = modeDesc }
                    .clickable(role = Role.Button) {
                        onToggleKeyboardMode()
                        keyboardToggleCount += 1
                    }
                    .testTag("keyboard_mode_toggle"),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        imageVector = if (isTextKeyboard) {
                            Icons.Rounded.Dialpad
                        } else {
                            Icons.Rounded.Keyboard
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(
                            if (isTextKeyboard) {
                                R.string.keyboard_mode_numbers
                            } else {
                                R.string.keyboard_mode_letters
                            }
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            // Keying by mode forces Samsung/Android IME to reliably flip between Number and Text keypad.
            key(isTextKeyboard) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.input_placeholder),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    trailingIcon = {
                        if (value.isNotEmpty()) {
                            IconButton(
                                onClick = { onValueChange("") },
                                modifier = Modifier.testTag("clear_input_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.clear_input_desc),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    },
                    textStyle = MaterialTheme.typography.headlineSmall.copy(
                        fontSize = if (isTextKeyboard && value.length > 8) 18.sp else 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (isTextKeyboard) {
                            KeyboardType.Text
                        } else {
                            KeyboardType.Number
                        },
                        capitalization = if (isTextKeyboard) {
                            KeyboardCapitalization.Words
                        } else {
                            KeyboardCapitalization.None
                        },
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { onSubmit() },
                    ),
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (extraColors.isDark) {
                            Color.White.copy(alpha = 0.08f)
                        } else {
                            Color.White.copy(alpha = 0.62f)
                        },
                        unfocusedContainerColor = if (extraColors.isDark) {
                            Color.White.copy(alpha = 0.05f)
                        } else {
                            Color.White.copy(alpha = 0.44f)
                        },
                        focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                        unfocusedBorderColor = extraColors.glassRimTop.copy(alpha = 0.65f),
                        cursorColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester)
                        .semantics { contentDescription = inputCd }
                        .testTag("villa_number_input"),
                )
            }

            Button(
                onClick = onSubmit,
                enabled = canSubmit,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                    disabledContainerColor = if (extraColors.isDark) {
                        Color.White.copy(alpha = 0.12f)
                    } else {
                        Color.White.copy(alpha = 0.45f)
                    },
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                ),
                modifier = Modifier
                    .height(54.dp)
                    .testTag("add_villa_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.add_button_desc),
                    modifier = Modifier.size(21.dp),
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = stringResource(R.string.add_button_label),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}
