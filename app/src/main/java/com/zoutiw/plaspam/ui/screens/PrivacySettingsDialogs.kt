package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

@Composable
internal fun PrivateModeConfirmDialog(
    onConfirmPrivate: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("privacy_private_confirm_dialog"),
        icon = {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = null,
                tint = PlaspamGlassTokens.PrimaryIndigo,
                modifier = Modifier.size(28.dp)
            )
        },
        title = {
            Text(
                text = "Pase kont lan an Prive?",
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Text(
                text = "Lè kont ou pase an Mòd Prive, sèlman abòne ou apwouve yo ki ka wè videyo, pòs, ak konesans ou. Èske ou sèten ou vle aktive Mòd Prive a?",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmPrivate,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PlaspamGlassTokens.PrimaryIndigo,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("privacy_private_confirm_btn")
            ) {
                Text("Wi, Pase an Prive", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("privacy_private_cancel_btn")
            ) {
                Text("Anile", fontWeight = FontWeight.SemiBold)
            }
        }
    )
}

@Composable
internal fun ChangePhoneNumberDialog(
    currentPhoneNumber: String,
    oldPhoneInput: String,
    newPhoneInput: String,
    errorMessage: String?,
    isUpdating: Boolean,
    onOldPhoneChange: (String) -> Unit,
    onNewPhoneChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = PlaspamGlassTokens.PrimaryIndigo,
        unfocusedBorderColor = PlaspamGlassTokens.CoolBorder,
        errorBorderColor = MaterialTheme.colorScheme.error,
        focusedLabelColor = PlaspamGlassTokens.PrimaryIndigo,
        unfocusedContainerColor = PlaspamGlassTokens.SubtleIceSurface,
        focusedContainerColor = PlaspamGlassTokens.PrimaryWhite
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .imePadding(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("change_phone_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 4.dp,
                                    gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContactPhone,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Chanje Nimewo Telefòn",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 17.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (currentPhoneNumber.isNotBlank()) {
                                Text(
                                    text = "Nimewo aktyèl: ${PhoneNumberValidator.maskPhoneHint(currentPhoneNumber)}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = PlaspamGlassTokens.TextSecondary
                                )
                            }
                        }
                    }

                    Text(
                        text = "Antre ansyen nimewo telefòn ou ak nouvo nimewo telefòn ou an pou chanjman an fèt otomatikman.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        ),
                        color = PlaspamGlassTokens.TextSecondary,
                        modifier = Modifier.testTag("change_phone_prompt_text")
                    )

                    OutlinedTextField(
                        value = oldPhoneInput,
                        onValueChange = { raw ->
                            onOldPhoneChange(raw.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' })
                        },
                        label = { Text("Ansyen nimewo telefòn") },
                        placeholder = { Text("Egz: +509 3700 0000") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("change_phone_old_input")
                    )

                    OutlinedTextField(
                        value = newPhoneInput,
                        onValueChange = { raw ->
                            onNewPhoneChange(raw.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' })
                        },
                        label = { Text("Nouvo nimewo telefòn") },
                        placeholder = { Text("Egz: +509 3800 0000") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.ContactPhone,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                onConfirm()
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("change_phone_new_input")
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f))
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("change_phone_error_text"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            enabled = !isUpdating,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("change_phone_cancel_btn")
                        ) {
                            Text("Anile", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                onConfirm()
                            },
                            enabled = !isUpdating && oldPhoneInput.isNotBlank() && newPhoneInput.isNotBlank(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PlaspamGlassTokens.PrimaryIndigo,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("change_phone_confirm_btn")
                        ) {
                            if (isUpdating) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text("Chanje Nimewo a", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
